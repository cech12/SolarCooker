# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [this versioning scheme](https://gist.github.com/cech12/69319028e88c50349a6b044000a6607b).

## [26.4-5.4.0.0] - 2026-12-27
### Changed
- updated to Minecraft 26.4 and 26.4.1 (Fabric 0.169.4+26.4, NeoForge 26.4.0.34-beta, Forge 67.0.8)
- Architectury API 23.0.1 or newer is required if it is installed (needed by REI) (NeoForge)

## [26.3-5.3.1.1] - 2026-12-27
### Changed
- Architectury API 22.0.4 or newer is required if it is installed (needed by REI), older versions crash with NeoForge 26.3 (NeoForge)

### Fixed
- REI integration used a client class on dedicated servers, so the solar cooking recipes could not be loaded there (Fabric/Quilt, NeoForge)
- with cook time factor 0 or reflector time factor 0 nothing was ever finished #57
- with the recipe types `smoking` and `blasting` cooking took twice as long as intended since Minecraft 26.3 #58
- an invalid id in the recipe blocked list crashed the game, now it is ignored #59
- shift-click in the menu used wrong slots (hotbar, reflector slots) #60
- a class for block textures was loaded too early, so textures of other mods could be missing (Fabric/Quilt)
- the collected experience was lost when the cooker was broken or unloaded #61
- renamed cookers lost their name when they were broken and the blocks always survived explosions as item #62
- pipes of other mods could use the lid side and extract the input and the reflectors (NeoForge) #63
- the recipe display of special recipes contained a wrong time #64
- the vanilla recipe type could not be read while the config was not loaded (Forge, NeoForge) #65
- the first item that was inserted into a cooker by pipes of other mods was never finished, and an item that replaced another one took over its progress (NeoForge) #66
- JEI showed no solar cooking recipes on dedicated servers (Fabric/Quilt, NeoForge) (thanks to D3M0NQTR for the report) #51

## [26.3-5.3.1.0] - 2026-10-22
### Changed
- updated to NeoForge 26.3.0.83
- re-added The One Probe support

## [26.3-5.3.0.0] - 2026-10-03
### Changed
- updated to Minecraft 26.3 (Fabric 0.161.0+26.3, NeoForge 26.3.0.39-beta, Forge 66.0.9)
- updated Cloth Config support (26.3.159) (Fabric/Quilt)
- updated ModMenu support (21.0.0) (Fabric/Quilt)
- updated JEI support (31.9.0.56) (NeoForge, Fabric/Quilt)
- updated REI support (26.3.823) (NeoForge, Fabric/Quilt)
- temporary removed The One Probe support until it is ported to 26.3 (NeoForge)

## [26.2-5.2.2.0] - 2026-09-05
### Added
- re-added The One Probe support

### Changed
- updated NeoForge to 26.2.0.75

## [26.2-5.2.1.0] - 2026-06-22
### Added
- added Shining Block of Diamond to "sulfur_cube_archetype/slow_bouncy" item tag to be able to add it to sulfur cubes like glowstone and diamond blocks (all loaders)

## [26.2-5.2.0.0] - 2026-06-21
### Changed
- updated to Minecraft 26.2 (Fabric 0.152.2+26.2, NeoForge 26.2.0.6-beta, Forge 65.0.0)
- updated Cloth Config support (26.2.155) (Fabric/Quilt)
- updated ModMenu support (20.0.0-beta.3) (Fabric/Quilt)
- updated JEI support (30.0.0.1) (NeoForge, Fabric/Quilt)
- updated REI support (26.2.820) (NeoForge, Fabric/Quilt)

## [26.1.2-5.1.0.0] - 2026-06-15
### Changed
- Updated to Minecraft 26.1.2 (Fabric 0.150.0+26.1.2, NeoForge 26.1.2.71, Forge 64.0.9)
- Updated Cloth Config support (26.1.154) (Fabric/Quilt)
- Updated ModMenu support (18.0.0-beta.1) (Fabric/Quilt)
- Updated JEI support (29.6.2.31) (NeoForge, Fabric/Quilt)
- Re-added REI support (26.1.818) (NeoForge, Fabric/Quilt) #41

## [26.1.1-5.0.0.1] - 2026-04-12
### Changed
- small tweaks to the solar reflector texture

## [26.1.1-5.0.0.0] - 2026-04-03
### Changed
- updated to Minecraft 26.1.1 (Fabric 0.145.3+26.1.1, NeoForge 26.1.1.1-beta, Forge 63.0.0)
- updated Cloth Config support (26.1.154) (Fabric/Quilt)
- updated ModMenu support (18.0.0-alpha.8) (Fabric/Quilt)
- updated JEI support (29.3.0.22) (Fabric/Quilt & NeoForge)
- temporary removed REI support until it is ported to 26.1.1 (Fabric/Quilt, NeoForge)
- updated the texture "assets/solarcooker/textures/entity/chest/solar_coooker.png"

### Removed
- removed the texture "assets/solarcooker/textures/entity/chest/solar_coooker_reflector.png"

## [1.21.11-4.10.0.0] - 2026-02-01
### Changed
- updated to Minecraft 1.21.11 (Fabric 0.141.2+1.21.11, NeoForge 21.11.37-beta, Forge 61.0.8)
- updated Cloth Config support (21.11.153) (Fabric/Quilt)
- updated ModMenu support (17.0.0-beta.2) (Fabric/Quilt)
- updated JEI support (27.4.0.15) (Fabric/Quilt & NeoForge)
- updated REI support (21.11.814) (Fabric/Quilt & NeoForge)

## [1.21.10-4.9.1.0] - 2025-12-04
### Added
- re-added REI support (21.9.812) (Fabric/Quilt & NeoForge)

## [1.21.10-4.9.0.0] - 2025-11-06
### Changed
- updated to Minecraft 1.21.10 (Fabric 0.138.0+1.21.10, NeoForge 21.10.48-beta, Forge 60.0.17)
- updated Cloth Config support (20.0.149) (Fabric/Quilt)
- updated ModMenu support (16.0.0-rc.1) (Fabric/Quilt)
- updated JEI support (26.1.0.16) (NeoForge)
- re-added JEI support (26.1.0.16) (Fabric)

## [1.21.9-4.8.0.0] - 2025-10-14
### Changed
- updated to Minecraft 1.21.9 (Fabric 0.134.0+1.21.9, NeoForge 21.9.15-beta, Forge 59.0.5)
- updated Cloth Config support (20.0.148) (Fabric/Quilt)
- updated ModMenu support (16.0.0-rc.1) (Fabric/Quilt)
- updated JEI support (25.0.1.4) (NeoForge)
- temporary removed REI support until it is ported to 1.21.9/10 (Fabric/Quilt & NeoForge)

## [1.21.7-4.7.0.0] - 2025-10-09
- updated to Minecraft 1.21.7 (Fabric 0.129.0+1.21.7, NeoForge 21.7.21-beta, Forge 57.0.3)
- updated Cloth Config support (19.0.147) (Fabric/Quilt)
- updated ModMenu support (15.0.0) (Fabric/Quilt)
- updated REI support (20.0.811) (Fabric/Quilt & NeoForge)
- re-added JEI support (23.1.0.8) (NeoForge)

## [1.21.6-4.6.1.0] - 2025-10-09
- re-added REI support (20.0.811) (Fabric/Quilt & NeoForge)

## [1.21.6-4.6.0.0] - 2025-06-21
### Changed
- updated to Minecraft 1.21.6 (Fabric 0.127.1+1.21.6, NeoForge 21.6.6-beta, Forge 56.0.3)
- updated Cloth Config support (19.0.147) (Fabric/Quilt)
- updated ModMenu support (15.0.0-beta.2) (Fabric/Quilt)
- temporary removed REI support until it is ported to 1.21.6 (Fabric/Quilt/NeoForge)

## [1.21.5-4.5.0.0] - 2025-05-27
### Changed
- updated to Minecraft 1.21.5 (Fabric 0.120.0+1.21.5, NeoForge 21.5.47-beta, Forge 55.0.21)
- updated Cloth Config support (18.0.145) (Fabric/Quilt)
- updated ModMenu support (14.0.0-rc.2) (Fabric/Quilt)
- updated REI support (19.0.806) (Fabric/Quilt & NeoForge)

## [1.21.4-4.4.0.0] - 2025-05-27
### Changed
- updated to Minecraft 1.21.4 (Fabric 0.116.0+1.21.4, NeoForge 21.4.88-beta, Forge 54.0.26)
- updated Cloth Config support (17.0.144) (Fabric/Quilt)
- updated ModMenu support (13.0.1) (Fabric/Quilt)
- updated REI support (18.0.804) (Fabric/Quilt & NeoForge)

## [1.21.3-4.3.0.2] - 2025-05-27
### Fixed
- solar cooker lid did not close after last recipe

## [1.21.3-4.3.0.1] - 2024-02-22
### Fixed
- solar cooker lid was moving when a recipe was finished although a next recipe is available
- solar cooker opening sound was played after world loading after an active recipe was finished although a next recipe is available
- item names were not displayed correctly

## [1.21.3-4.3.0.0] - 2024-02-19
### Changed
- Updated to Minecraft 1.21.3 (Fabric 0.107.0+1.21.3, NeoForge 21.3.56, Forge 53.0.47)
- Updated Cloth Config support (16.0.141) (Fabric/Quilt)
- Updated ModMenu support (12.0.0) (Fabric/Quilt)
- updated REI support (17.0.789) (Fabric/Quilt & NeoForge)
- temporary removed JEI support until it is ported to 1.21.3 (Forge & NeoForge)
- temporary removed The One Probe support until it is ported to 1.21.3 (NeoForge)

## [1.21.1-4.2.0.0] - 2024-10-27
### Changed
- updated to Minecraft 1.21.1 (Fabric 0.105.0+1.21.1, Neoforge 21.1.62, Forge 52.0.21)
- updated Cloth Config support (15.0.140) (Fabric/Quilt)
- updated ModMenu support (11.0.2) (Fabric/Quilt)
- updated JEI support (19.19.0.219) (Forge & NeoForge)
- updated REI support (16.0.788) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.21_neo-12.0.3) (NeoForge)

### Fixed
- fixed JEI loading errors since 19.19.0.219 (all loaders)
- fixed recipes and advancements by using the new common tags in Forge

## [1.21-4.1.1.0] - 2024-08-30
### Changed
- number config options are now text fields instead of sliders (Fabric)

## [1.21-4.1.0.0] - 2024-07-14
### Changed
- updated NeoForge to 21.0.94-beta
- the `config` directory is used for the default configuration (NeoForge)

### Fixed
- crashed on startup with NeoForge (caused by a breaking change in 21.0.82-beta) (thanks to unspunreality for the report) #26

## [1.21-4.0.0.1] - 2024-07-08
### Fixed
- removed unknown recipe warning from log (all loaders) 

## [1.21-4.0.0.0] - 2024-07-07
### Changed
- updated to Minecraft 1.21 (Fabric 0.100.3+1.21, Neoforge 21.0.42-beta, Forge 51.0.18)
- updated Cloth Config support (15.0.127) (Fabric/Quilt)
- updated ModMenu support (11.0.1) (Fabric/Quilt)
- updated JEI support (19.0.0.11) (all loaders)
- updated REI support (16.0.729) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.21_neo-12.0.0) (NeoForge)
- reflectors can now be placed in the Solar Cooker GUI and are rendered as additional lids
- default reflector speed factor was raised to 0.5 (former value was 0.25) (configurable)
- default recipe type of the Solar Cooker was changed to "smelting" (former value was "smoking") (configurable)

### Removed
- reflector blocks were removed (they will disappear when you update your world from an older version) 

## [1.20.6-3.2.0.0] - 2024-06-30
### Changed
- updated to Minecraft 1.20.6 (Fabric 0.98.0+1.20.6, NeoForge 20.6.119, Forge 50.1.9)
- updated Cloth Config support (14.0.126) (Fabric/Quilt)
- updated ModMenu support (10.0.0) (Fabric/Quilt)
- updated JEI support (18.0.0.65) (Forge & NeoForge)
- updated REI support (15.0.728) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.20.5_neo-11.1.1) (NeoForge)

### Removed
- removed REI support for Forge

## [1.20.4-3.1.2.1] - 2024-06-04
### Fixed
- fixed version checking at mod loader startup for Roughly Enough Items (all loaders)

## [1.20.4-3.1.2.0] - 2024-06-04
### Added
- added Roughly Enough Items (REI) support (version 14.1.727) (all loaders)

## [1.20.4-3.1.1.0] - 2024-05-11
### Added
- registering ItemHandlers to be more compatible with other mods (NeoForge)

### Fixed
- Shining Block of Diamond recipe advancement triggered with first inventory change (Fabric/Quilt)

## [1.20.4-3.1.0.0] - 2024-04-27
### Added
- add Fabric (>=0.96.11+1.20.4) support (Fabric, Quilt)

## [1.20.4-3.0.0.0] - 2024-04-08
### Changed
- updated to Minecraft 1.20.4 (Forge 49.0.38, Neoforge 20.4.225)
- updated JEI support to 1.20.4-17.3.0.49 (Forge & Neoforge)
- updated The One Probe support to 1.20.4_neo-11.0.2-3 (Neoforge)
- rename config option "recipeBlacklist" to "recipeBlockedList"

## [1.20.2-2.2.0.0] - 2023-10-26
### Changed
- update and move back to Forge 1.20.2-48.0.23 (from NeoForge) until it is stable
- Temporary deactivation of The One Probe support until it is ported to 1.20.2
- deactivate game tests, because they are not working yet

## [1.20.1-2.1.0.0] - 2023-08-09
### Changed
- Changed Forge to NeoForge 1.20.1-47.1.54 (compatible with Forge 47.1.0)
- Updated compat with JEI to 1.20.1-15.2.0.23
- Updated compat with The One Probe to 1.20.1-10.0.1

## [1.20.1-2.0.0.0] - 2023-06-19
### Changed
- Update mod to Forge 1.20.1-47.0.1 #21
- Update compat with JEI to 1.20.1-15.0.0.17 #21
- Update compat with The One Probe to 1.20.0-9.0.0 #21

## [1.19.4-1.4.0.0] - 2023-04-04
### Changed
- Update mod to Forge 1.19.4-45.0.40
- Update compat with The One Probe to 1.19.4-8.0.0
- Update compat with JEI to 1.19.4-13.0.0.1

## [1.19.3-1.3.2.1] - 2023-01-18
### Fixed
- fix startup issue with mod "REI Plugin Compatibilities (REIPC)" version 10.0.45 (thanks to subsonicer for the report)

## [1.19.3-1.3.2.0] - 2023-01-17
### Added
- re-add JEI support

## [1.19.3-1.3.1.0] - 2023-01-02
### Added
- Added pt_br language support (thanks to FITFC) #19

## [1.19.3-1.3.0.0] - 2022-12-30
### Changed
- Update mod to Forge 1.19.3-44.0.41
- Changed shining block of diamond recipe to use the diamond storage block tag of forge
- Update compat with The One Probe to 1.19.3-7.0.0
- Temporary deactivation of JEI support until it is ported to 1.19.3

## [1.19-1.2.1.0] - 2022-09-20
### Added
- The One Probe support - Show cooking time of Solar Cooker

## [1.19-1.2.0.0] - 2022-07-18
### Changed
- Update mod to Forge 1.19-41.0.96

## [1.18.2-1.1.1.1] - 2022-06-13
### Added
- Chinese (zh_cn) language support #7 (thanks to rentommy)

## [1.18.2-1.1.1.0] - 2022-04-30
### Changed
- Update mod to Forge 1.18.2-40.0.7

### Fixed
- Fix compatibility with JEI 1.18.2-9.7.0.192 and later (startup crash)

## [1.18.2-1.1.0.0] - 2022-03-03
### Changed
- Update mod to Forge 1.18.2-40.0.2 (fix Log4J security issue)

## [1.18-1.0.2.0] - 2021-12-10
### Changed
- Update mod to Forge 1.18-38.0.17 (fix Log4J security issue)

### Fixed
- Hitbox change allowed player to fall throw #13 (thanks to JadeCrystalCat for the report)

## [1.18-1.0.1.2] - 2021-12-05
### Added
- jei compatibility readded

### Changed
- update to Forge 1.18-38.0.14

## [1.18-1.0.1.1] - 2021-12-04
### Changed
- port to Forge 1.18-38.0.6
- jei compatibility temporary deactivated

## [1.17.1-1.0.1.1] - 2021-08-24
### Added
- jei compatibility readded

## [1.17.1-1.0.1.0] - 2021-08-12
### Changed
- updated to Forge 1.17.1-37.0.32

### Fixed
- Startup issue since Forge 1.17.1-37.0.31
- Solar Cooker, Reflector, Shining Block of Diamond had no effective tool

## [1.17.1-1.0.0.2] - 2021-08-03 
### Added
- Russian and Ukrainian translation (thanks to vstannumdum aka DMHYT)

### Changed
- port to 1.17.1
- jei compatibility temporary deactivated
- automatic tests temporary deactivated

## [1.16.5-1.0.0.1] - 2021-07-20
### Changed
- Multiple Reflectors can now be placed into one block to face in multiple directions.
- Attention: All Reflector blocks are facing to north after updating from an older mod version (sorry for that :/)
- Update mod to Forge 1.16.5-36.1.0
- Use assemble method instead of getResultItem in tile entity (see Forge 1.16.5-36.1.51)
- changed versioning to fit [Forge Recommended Versioning](https://mcforge.readthedocs.io/en/latest/conventions/versioning/)
- add some automated tests

## [0.4.0_1.16] - 2021-02-01
### Changed
- Add a Shining Block of Diamond.
- Can be placed above a Solar Cooker to use it independently of the sun.
- Add the tag "solarcooker:solar_cooker_shining" to add other blocks with this functionality.
- The Solar Cooker can now be configured to use vanilla campfire_cooking recipes.

## [0.3.0_1.16] - 2021-01-21
### Changed
- Reflector block added which speed up the cooking time in an adjacent Solar Cooker
- Solar Cooker has now a opening & closing mechanism
- Solar Cooker recipe advancement triggers now for all wooden chests

## [0.2.0_1.16] - 2021-01-18
### Changed
- Render item inside the Solar Cooker
- Solar Cooker drops after breaking it (effective tool: axe)
- Crafting recipe is now more compatible with other mods (uses also colored glass panes & trapped chests)
- Added Solar Cooker as JEI catalyst to better find the recipes
- Change logo

## [0.1.0_1.16] - 2021-01-16
### Changed
* Adds a Solar Cooker which needs sunlight instead of fuel.
