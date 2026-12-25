# AGENTS.md

Instructions for AI coding agents working on this repository.

## About the mod

Solar Cooker adds a solar cooker that cooks without fuel while the sun shines on it, reflectors that make it faster, and
the shining block of diamond that replaces the sun. Special recipes have the type `solarcooker:solarcooking`. Config
options: use vanilla recipes (default true), type of these recipes (default `smelting`), cook time factor (default 4,
range 0 - 100), time factor with two reflectors (default 0.5, range 0 - 1) and a list of blocked vanilla recipes. On
Fabric both factors are stored as percent.
The complete feature catalog, the matching tests and the known issues are in [TESTING.md](TESTING.md).

## Project structure

- `common/` - all game logic, resources and data (recipes, tags, lang, textures).
  `common/src/gametest/` contains all game tests (vanilla API only).
- `fabric/`, `forge/`, `neoforge/` - loader specific code only: registration, config implementation, loader mixins.
  `<loader>/src/gametest/` is a thin adapter that registers the common tests. Never put test logic there.
- `buildSrc/` - shared Gradle logic (`multiloader-common.gradle`, `multiloader-loader.gradle`, incl. the gametest
  source set wiring).
- `scripts/` - harmless log lines of the server start test (`server-starttest.allowlist`). The script is shared and
  lives in cech12/MinecraftModActions; it reads the dependencies from the mod metadata and tests with the build and
  the minimum versions (weekly also with the newest versions, `server-starttest-newest.yml`; scheduled runs only
  happen on the default branch `26.x`, on older version branches start it manually).
- Integrations: Cloth Config (required) and ModMenu (optional) on Fabric only, JEI and REI on Fabric and NeoForge, The One Probe on NeoForge.

## Build and test

```bash
./gradlew build                              # all loaders, release jars in <loader>/build/libs
./gradlew runGameTestServer                  # game tests of all loaders
./gradlew :fabric:runGameTestServer          # game tests of one loader (also :forge:, :neoforge:)
curl -fsSL https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh \
    | bash -s -- <fabric|forge|neoforge> [--versions <build|minimum|newest>] [--with-integrations]   # needs Docker, curl, Python 3.11+
```

The game test task fails if a test fails or no test was found. CI (`.github/workflows/cicd-workflow.yml`) runs build
and game tests in one job, then the server start test, for every loader on every pull request.

## Conventions

- All versions live in `gradle.properties`. Every new field must also be added to the `expandProps` map in
  `buildSrc/src/main/groovy/multiloader-common.gradle`.
- One branch per Minecraft version, the default branch is `26.x`.
- `CHANGELOG.md` follows Keep a Changelog, version scheme `<MC version>-<mod version>` (e.g. `26.2-5.2.2.0`).
  Bugfix entries look like "... (thanks to X for the report) #N".
- Every new feature or bugfix gets a game test (bugfixes as regression test that names the issue), and the feature
  table in `TESTING.md` is updated. Check that the new test fails when the feature is broken.
- Each test needs a test instance json in `common/src/gametest/resources/data/solarcooker/test_instance/`.

## Do not

- Push directly to version branches (`26.x`, `1.21.1`, ...) or `main`. Use a feature branch and a pull request.
- Create tags or releases, touch the publish jobs of the CI or any secrets. Do not change
  `mod_version`: changes get a CHANGELOG entry under `## [Unreleased]`, the maintainer sets the version with the release.
- Change mod behavior in a test-only PR. If a test reveals a bug that is not fixed in the same pull request, mark it
  with `KnownIssues` and open an issue.

## Mod specific notes

- The server ticks with `SolarCookerBlockEntity#tick`, the client with `lidAnimateTick`. The lid logic runs on the server
  and is sent as block event.
- `cookTimeTotal` is only calculated when the input changes and when an item starts to cook. Changed config values and
  added or removed reflectors do not change the time of an item that already cooks.
- The menu slots are: input 0, output 1, reflectors 2 and 3, main inventory 4 - 30, hotbar 31 - 39.
- The tests detect the loader by its classes (`Platforms`), independent of the tested `getPlatformName()`.
- `blockstates/reflector.json` is a leftover without block, its models do not exist.
