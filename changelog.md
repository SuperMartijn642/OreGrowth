### Ore Growth 1.3.0
- Added compatibility for ores from Silent's Gems
- Crystals of vanilla ores that drop xp now have a small chance to drop xp
- Ore growth recipes can now include an xp drop, shown in JEI and REI
- Fixed Mekanism's tin, osmium, uranium and lead ores not growing crystals
- Fixed config option `allowPistonToBypassToolRequirement` not doing anything
- Fixed crystals not dropping anything when mined with paxels or other multi-tools
- Fixed deepslate uranium ore from Bigger Reactors not growing crystals
- Fixed recipes showing up multiple times in JEI and REI
- Fixed crystals on Spelunkery's gold ores not dropping anything before they are fully grown
- Fixed crystals in the world sometimes getting the texture of the ore shown in JEI or REI
- Fixed porkslag from Pigsteel not growing crystals

### Ore Growth 1.2.1
- Updated mod icon

### Ore Growth 1.2.0
- When mining a block, you will now also mine any attached crystals
- Added a random offset to crystals to give some natural variation
- Added an option to make crystals drop resources when broken by a piston
- Improved compatibility with block mining options from other mods like Create or Industrial Foregoing
- Fixed completely grown crystals showing incorrectly in Jade/Hwyla/The One Probe

### Ore Growth 1.1.7
- Fixed harvest compatibility with some modded tools like paxels from Mekanism

### Ore Growth 1.1.6
- Fully grown crystals now use a separate block
- Improved harvest tool and harvest tier compatibility with other mods

### Ore Growth 1.1.5
- Added compatibility for Applied Energistics 2 growth accelerators
- Fixed ore growth recipes sometimes being null when loading single player worlds, leading to no ore clusters

### Ore Growth 1.1.4
- Fixed packet error when an ore growth recipe loot table condition could not be formatted

### Ore Growth 1.1.3
- Fixed breaking particles for crystals showing the wrong texture

### Ore Growth 1.1.2
- Fixed recipe result stack being leaked leading to weird drops

### Ore Growth 1.1.1b
- Fixed crystals showing iron ore texture when a base block's model uses Fabric Rendering API

### Ore Growth 1.1.1a
- Fixed required tool check being inverted for player when giving drops

### Ore Growth 1.1.1
- Fixed crystals not checking the used tool when giving drops

### Ore Growth 1.1.0
- Ore growth recipes have been revamped:
  - A single recipe may now have multiple 'base' blocks
  - Recipes can now specify drops for specific growth ranges
  - Items can now have a specific chance of dropping rather than always dropping
  - Drops can now pull from a loot table
- All default recipes, including mod integration ones, have been updated
- Added integration with Roughly Enough Items to display ore growth recipes
- Added compatibility for Applied Energistics 2 growth accelerators
- Added recipes for ores from Modern Industrialization

### Ore Growth 1.0.11
- Comparators will now give a redstone signal depending on how much a crystal has grown

### Ore Growth 1.0.10
- Initial release of Ore Growth for Minecraft 1.20.3 & 1.20.4
