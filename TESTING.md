# Testing

Solar Cooker has two automated test levels. Both run in CI for every loader (Fabric, Forge, NeoForge) on every pull
request and on pushes to version branches and release tags, and turn the build red on failure. Pushes to branches
with a `/` in their name (e.g. `feature/...`) do not start the CI themselves (the branch filter `*` does not match
`/`), only their pull request does. Pushes and pull requests that only change Markdown files (`**/*.md`) do not start
the CI.

| Level | What it checks | Where it runs |
|---|---|---|
| **GameTests** | Every feature of the mod (see table below) in a real game test server | Gradle (`runGameTestServer`), development environment |
| **Server start test** | The built release jar starts cleanly on a real dedicated server, with and without the optional integrations, with the build and the minimum versions of loader and dependencies (and weekly with the newest versions) | Docker image [itzg/minecraft-server](https://github.com/itzg/docker-minecraft-server) |

In CI (`.github/workflows/cicd-workflow.yml`) the game tests run in the build job right after `./gradlew build`, so
they reuse the Minecraft setup and the compiled classes of the build. The server start test runs after the build (it
needs the release jars), and publishing on a tag only starts when build, game tests and server start test succeeded.
Once a week (`.github/workflows/server-starttest-newest.yml`, also startable manually) the server start test runs with
the newest loader and dependency versions. It does not block releases, but shows when a new loader or dependency
release breaks the mod. GitHub runs scheduled workflows only on the default branch (`26.x`), so the older version
branches (`26.1`, `1.21`, `1.20`, ...) never get the weekly run; start it manually (`workflow_dispatch`) on such a
branch if needed. GitHub deactivates scheduled workflows of public repositories after 60 days without activity in the
repository, and mails about failed scheduled runs only go to the user who last changed the cron line. If the weekly
run is deactivated, enable it again in the Actions tab of the repository.

The CI depends on external services: the shared workflows and the server start script are used from `@main` of
[cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions), the server start test needs Docker Hub
(image `itzg/minecraft-server`) and the Modrinth API (to resolve the dependency versions). If one of them is not
available, the server start test fails and a release on a tag is not published until the run is repeated.

## Running the tests locally

GameTests (Java 25 toolchain is provisioned by Gradle):

```bash
./gradlew runGameTestServer              # all loaders
./gradlew :fabric:runGameTestServer      # one loader
./gradlew :forge:runGameTestServer
./gradlew :neoforge:runGameTestServer
```

The task fails if a test fails or if no test was found. A JUnit report is written to
`<loader>/build/gametest-report.xml`, logs are in `<loader>/runs/gametest/logs/`.

Server start test (needs bash, Docker, curl and Python 3.11+; on Windows use WSL or Git Bash with Docker Desktop). The script is
shared by all mods and lives in [cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions)
(`scripts/server-starttest.sh`):

```bash
./gradlew build
S=https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh
curl -fsSL $S | bash -s -- fabric                        # mod + required mods, build versions
curl -fsSL $S | bash -s -- fabric --with-integrations    # + optional integrations
curl -fsSL $S | bash -s -- fabric --versions minimum     # oldest allowed versions (also: newest)
curl -fsSL $S | bash -s -- forge
curl -fsSL $S | bash -s -- neoforge
```

The server runs with the Minecraft version of `gradle.properties`. `--versions` chooses the loader and dependency
versions, always within the version ranges of the mod metadata (lower and upper bounds): `build` (default) uses the
versions of `gradle.properties`, `minimum` the oldest versions the mod allows (skipped if they equal the build
versions), `newest` the newest versions. The dependencies are read from the metadata of the jar (`fabric.mod.json`,
`mods.toml`, `neoforge.mods.toml`): required dependencies are always installed, optional ones (on Fabric
`recommends`/`suggests`, e.g. ModMenu) only with `--with-integrations`. Mod ids with another name on Modrinth are mapped
centrally in `scripts/server-starttest-mods.txt` of MinecraftModActions. The test fails if the server does not log
"Done" within 10 minutes, stops again right after the start, writes a crash report, logs exceptions, mixin errors or
errors mentioning the mod id, or if the mod or one of its dependencies is not in the mod list of the loader. Known
harmless log lines can be excluded in `scripts/server-starttest.allowlist` (one regex per line, in addition to the
built-in ones of the script). Logs and a summary are written to `.server-starttest/<loader>-<versions>-<mode>/`.
`--with-integrations` is skipped (exit 0) for loaders without optional dependencies (currently Forge).
To reproduce a failure with another loader version, set `STARTTEST_LOADER_VERSION`.

## How the GameTests are organized

```
common/src/gametest/java/.../gametest/          test logic, only vanilla API (shared by all loaders)
  SolarCookerGameTests                          central list of all test classes
  tests/*Tests                                  the tests, grouped by feature
  Cookers                                       places, fills and runs solar cookers tick by tick
  ItemTransfer                                  moves items like pipes of other mods (item API of the loader)
  TestUtils, Resources                          helpers (players, creative tabs, tags; reading of client resources)
  Config, ConfigEnvironment                     change the config for a part of a test or for a whole batch
  KnownIssues                                   marks tests that are known to fail on some loaders ("deactivated")
common/src/gametest/resources/data/solarcooker/
  test_instance/**.json                         one json per test (structure, environment, max ticks)
  test_environment/*.json                       config values used by the tests
  structure/platform.nbt                        5x4x5 test area with a stone floor
<loader>/src/gametest/                          thin adapter: registers the test functions, changes the config
```

Since Minecraft 1.21.5 test functions are a registry and test instances are data pack entries. The adapters only
register the functions; everything else is plain data. On Fabric and Forge the gametest source set is a separate test
mod (`solarcooker_gametest`), on NeoForge it is part of the main mod. It is never part of the release jars.

Every test runs with the default config (environment `default`), independently of a local config file. Tests that only
need other values within one tick use `Config.with("OPTION", value, () -> ...)`, tests that wait for later ticks need
their own environment.

`Cookers.tick` runs a cooker immediately without waiting for the server. Most tests use a shining block of diamond above
the cooker, because the light engine needs some ticks after blocks have changed. The sun itself is checked by the
`sunlight/*` tests. `sunlight/night` runs in the test environment `night`. The test data pack contains two fast recipes
(`gametest/fast`, `gametest/replaces_vanilla`).

### Writing a new test

1. Add a method `public static void myTest(GameTestHelper helper)` to the matching class in `tests/` and register it
   in its `register` method: `tests.add("group/my_test", Class::myTest);`. Call `helper.succeed()` (or use
   `helper.succeedWhen(...)` for tests that need ticks).
2. Add `common/src/gametest/resources/data/solarcooker/test_instance/group/my_test.json` (copy an existing one).
   The meta test `meta/every_test_function_has_an_instance` fails if you forget it or if its `function` names another test.
3. Tests that need other config values use `Config.with` or, if they wait for later ticks, another `environment`
   (`test_environment/*.json`). Tests of one environment run together, different environments never run at the same time.
4. Run `./gradlew runGameTestServer` and make sure the test fails if the feature is broken.
5. Add the test to the feature table below.

Pitfalls: the test area is only 4 blocks high and closed by a barrier ceiling, `GameTestHelper#relativePos` returns
wrong positions for tests without rotation (vanilla bug), and `placeAt` uses the item in the hand of the player.

If a test reveals a bug that cannot be fixed in the same change, wrap the assertion in
`KnownIssues.run(helper, "KI-<n>: <description>", Set.of(Platforms.FORGE), () -> ...)`, add it to "Known issues" and
open an issue. On the listed loaders the test passes (with a warning in the log) while the bug exists and fails as soon
as it is fixed, so the marker is not forgotten. Every failed assertion inside the lambda counts as "the bug is still
there", so only put the assertion of the bug itself into the lambda. Setup and plausibility checks belong before it.

## Features and tests

All test names are relative to `solarcooker:`. Every test runs on Fabric, Forge and NeoForge. Tests marked with KI-n
are affected by a known issue (see below).

### Sunlight

| Feature | Test(s) |
|---|---|
| The placed cooker works in the sun | `sunlight/cooks_in_the_world` |
| Transparent blocks above are allowed, solid blocks not | `sunlight/glass_roof`, `sunlight/stone_roof` |
| It does not work in the rain and at night | `sunlight/rain`, `sunlight/night` |
| Shining block of diamond 2 - 6 blocks above the cooker replaces the sun | `sunlight/shining_block_distance`, `sunlight/blocks_below_the_shining_block`, `sunlight/shining_blocks_of_data_packs` |
| Without sun the progress decreases | `sunlight/progress_decreases_without_sun` |

### Cooking

| Feature | Test(s) |
|---|---|
| Cooking time, result slot, input without recipe, changed input | `cooking/default_cooking_time`, `cooking/result_slot`, `cooking/input_without_recipe`, `cooking/changed_input_restarts` |
| The progress is saved | `cooking/progress_is_saved` |
| Cook time factor | `cooking/cook_time_factor`, `cooking/cook_time_factor_reduced_while_cooking`, `cooking/cook_time_factor_zero` (KI-2) |
| Reflectors | `cooking/reflectors`, `cooking/reflectors_of_data_packs`, `cooking/reflector_factor_zero` (KI-2) |
| Type of the vanilla recipes | `cooking/vanilla_recipe_type`, `cooking/time_of_fast_vanilla_recipes` (KI-3) |
| Vanilla recipes can be disabled completely or one by one | `cooking/vanilla_recipes_can_be_disabled`, `cooking/recipes_can_be_blocked`, `cooking/invalid_blocked_recipe` (KI-4) |
| Special recipes have their own time and priority over vanilla recipes | `cooking/data_pack_recipes` |
| Recipe type and serializer, conversion of vanilla recipes for JEI and REI | `recipe_type/serializer`, `recipe_type/vanilla_recipes_are_converted`, `recipe_type/shown_cooking_time` (KI-11) |

### Menu and lid

| Feature | Test(s) |
|---|---|
| Menu, slots, data for the arrow | `menu/opens`, `menu/slots`, `menu/shows_the_progress`, `menu/closes_when_the_player_is_away` |
| Shift-click | `menu/shift_click_input`, `menu/shift_click_output`, `menu/shift_click_with_full_inventory`, `menu/shift_click_between_inventory_and_hotbar` (KI-5), `menu/shift_click_reflector` (KI-5), `menu/shift_click_uses_the_whole_hotbar` (KI-5) |
| Experience and unlocked recipes when taking the result | `menu/result_gives_experience_and_unlocks_the_recipe` |
| The lid is open while a player uses the cooker or something is cooking | `menu/lid_opens`, `menu/lid_closes_if_the_player_disappears`, `menu/lid_closes_for_another_menu`, `menu/lid_opens_while_cooking` |

### Blocks

| Feature | Test(s) |
|---|---|
| Registration, hardness, color, light, tool, shape | `block/is_registered`, `block/solar_cooker_properties`, `block/shining_block_properties` |
| The front faces the player, rotation in structures | `block/faces_the_player`, `block/rotate_and_mirror` |
| Drops of block and content | `block/drops_itself`, `block/drops_content`, `block/drops_can_be_destroyed_by_explosions` (KI-9) |
| Collected experience | `block/drops_experience` (KI-6), `block/experience_is_saved` (KI-7) |
| Renamed cookers | `block/named_cooker`, `block/named_cooker_drops_with_name` (KI-8) |
| Comparator signal, container methods | `block/comparator_signal`, `block/clear_content` |
| Hoppers insert from the sides, extract the result below, nothing through the lid | `automation/hoppers_run_the_cooker`, `automation/hopper_above_does_not_insert` |
| Pipes of other mods | `automation/pipes_can_run_the_cooker` (KI-13), `automation/pipes_respect_the_lid` (KI-10), `automation/pipes_only_extract_the_result` (KI-10) |

### Items, config and resources

| Feature | Test(s) |
|---|---|
| Crafting recipes | `item/reflector_is_crafted`, `item/solar_cooker_is_crafted`, `item/shining_block_can_be_converted_back`, `item/recipes_are_unlocked` |
| Creative tab, tooltips | `item/creative_tab`, `item/tooltips` |
| Names in every shipped language, models and textures of every block state | `item/names_are_translated`, `item/models_and_textures_exist` |
| Sulfur cubes accept the shining block | `item/shining_block_in_sulfur_cubes` |
| Config defaults, also while the config is not loaded (Forge, NeoForge), and ranges | `config/default_values`, `config/default_values_while_not_loaded`, `config/recipe_type_while_not_loaded` (KI-12), `config/values_are_limited` |
| The config screen tooltips (Fabric) show the real defaults and ranges | `config/tooltips_show_defaults_and_ranges` |

On Forge and NeoForge the config system corrects values outside the range when it loads the file. The adapters apply the
same correction, so there the tests check the range of the config definition, not the loading of a file.

### Test setup

| Feature | Test(s) |
|---|---|
| Every test function has a test instance that runs exactly this function | `meta/every_test_function_has_an_instance` |
| Platform name, loaded mods, environment, missing services | `meta/platform_name_matches_the_loader`, `meta/platform_helper`, `meta/missing_service_fails` |
| The release jar starts on a dedicated server, with and without optional integrations | server start test |

## Known issues

These bugs were found by the tests and are not fixed yet. Their tests are marked with `KnownIssues`.

| Id | Loader | Bug | Cause |
|---|---|---|---|
| KI-1 | NeoForge | The platform name is "Forge" | `NeoForgePlatformHelper#getPlatformName` |
| KI-2 | all | With cook time factor 0 or reflector time factor 0 (both documented minimum values) nothing is ever finished | `tick` compares `cookTime == cookTimeTotal` after increasing the time, `>=` would work |
| KI-3 | all | With the recipe types `smoking` and `blasting` the cooker needs eight times as long as smoker and blast furnace instead of four times | Since Minecraft 26.3 these recipes contain the time of the normal furnace, the block halves it. The mod does not |
| KI-4 | all | An invalid id in the recipe blocked list (e.g. with a space or an upper case letter) crashes the game as soon as a cooker looks for a recipe | `IConfigHelper#isRecipeAllowed` uses `Identifier.parse`, which throws an exception |
| KI-5 | all | Shift-click: items of the main inventory do not go to the hotbar, reflectors of the main inventory not into the reflector slots, other items may be moved to the reflector slots, the last two hotbar slots are never used | `SolarCookerContainer#quickMoveStack` ignores that the two reflector slots moved the player slots by two |
| KI-6 | all | The collected experience is lost when the cooker is broken | Vanilla furnaces call `getRecipesToAwardAndPopExperience` in `preRemoveSideEffects`, the cooker does not |
| KI-7 | all | The collected experience is lost when the world or chunk is unloaded | `usedRecipes` is not saved in `saveAdditional` |
| KI-8 | all | Renamed cookers lose their name when they are broken | The loot table uses old keys that Minecraft 26.3 ignores (vanilla: `modifier`/`type`, `copy_components`) |
| KI-9 | all | Solar cooker and shining block always survive explosions as item | Same files: old key `conditions` (vanilla: `condition`/`type`) |
| KI-10 | NeoForge | Pipes of other mods can use the closed lid side and extract the input and the reflectors | `VanillaContainerWrapper` is registered, NeoForge uses `WorldlyContainerWrapper` for containers with sides |
| KI-11 | all | The recipe display of special recipes shows a wrong time (3000 ticks are shown as 12000) | `SolarCookingRecipe#display` multiplies with the cook time factor, which does not apply to special recipes |
| KI-12 | Forge, NeoForge | Reading the vanilla recipe type crashes while the config is not loaded, all other options have a fallback | `getRecipeType` does not handle the `IllegalStateException` |
| KI-13 | NeoForge | If a pipe inserts the first item, it is never finished | NeoForge calls `setItem(slot, stack, insideTransaction)`, which does not run the `setItem` of the cooker. So `cookTimeTotal` stays 0 |

## Code coverage

Every `runGameTestServer` run measures the coverage of the mod classes with JaCoCo and prints it. The html report is in
`<loader>/build/reports/jacoco/gametest/html/index.html`. State of 26.3-5.3.1.0:

| Loader | Lines | Instructions | Branches |
|---|---|---|---|
| Fabric | 94.2% | 94.4% | 77.4% |
| Forge | 94.2% | 94.4% | 77.9% |
| NeoForge | 94.1% | 94.4% | 78.0% |

Not measured: the client and integration classes (`client`, `compat`, `jei`, `rei`) and mixins. The rest are mainly
implicit constructors, the production environment and branches that only exist on the client (`animateTick`, lid sounds).

## Not tested automatically

| Feature | Why | Manual check |
|---|---|---|
| Rendering of cooker, lid, reflectors and the item on the cooker, smoke and sounds | Client rendering | Start `runClient`, place a cooker in the sun, add reflectors and an item |
| Screen of the cooker | Client GUI (menu and data are tested) | Open the cooker, look at sun and arrow |
| Shown recipes in JEI and REI (Fabric, NeoForge) | Client GUI of another mod (the conversion of the recipes is tested) | Look up the uses of raw iron, click on the progress arrow |
| The One Probe (NeoForge) | Needs the other mod | Look at a working cooker |
| Config screen via ModMenu (Fabric) | Client GUI | Mods > Solar Cooker > config, change values, reopen |
| Creating and loading the config file | The tests change the config at runtime | Start a server, change the cook time factor in the file, restart, check it |
