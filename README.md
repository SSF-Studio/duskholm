# Duskholm

Duskholm adds a new dimension to Minecraft: a twilight realm of floating islands above a low sea of mist, with its own biomes, blocks, creatures, ruins, a fortress and a boss.

Install it on both the client and the server. It needs no other mod besides the loader (Fabric API on Fabric).

## Versions

| Minecraft | Loaders | Source |
| --- | --- | --- |
| 26.4 | Fabric, NeoForge | [26.4](https://github.com/SSF-Studio/duskholm/tree/26.4) |
| 26.3 | Fabric, NeoForge | [26.3](https://github.com/SSF-Studio/duskholm/tree/26.3) |
| 26.1.2 | Fabric, NeoForge | [26.1.2](https://github.com/SSF-Studio/duskholm/tree/26.1.2) |
| 1.21.11 | Fabric, NeoForge | [1.21.11](https://github.com/SSF-Studio/duskholm/tree/1.21.11) |
| 1.21.1 | Fabric, NeoForge | [main](https://github.com/SSF-Studio/duskholm/tree/main) |
| 1.20.1 | Fabric, Forge | [1.20.1](https://github.com/SSF-Studio/duskholm/tree/1.20.1) |
| 1.18.2 | Fabric, Forge | [1.18.2](https://github.com/SSF-Studio/duskholm/tree/1.18.2) |
| 1.16.5 | Fabric, Forge | [1.16.5](https://github.com/SSF-Studio/duskholm/tree/1.16.5) |

## Features

- A new dimension, Duskholm, reached through the Star Altar, a ritual under the night sky.
- Four biomes: Gloaming Grove, Crystal Plain, Spectral Swamp and the Veiled Hollows below the mist, with Mist Geysers that lift you back to the islands.
- Duskwood trees, glow blooms, dusk stone and soil, crystal blocks.
- Duskite ore, ingots, a full set of tools and armor, and the Sovereign upgrade.
- Creatures: Glimmerhen, the rideable Gloomhorn, the Dusk Ray, the Prism Beetle, the Marsh Wisp, the Lamp Snail, and the hostile Shade and Mire Lurker, each with its own model and ability.
- Biome plants, giant trees and mushrooms, crystal spires, and the Lantern Shrine, Crystal Observatory, Stilt Hut, Watchtower, Ruined Library, Sunken Graveyard and Wanderer Camp structures, the Veiled Crypt and the Weaver's Lair, each with its own loot, Star Seal and advancement.
- Small ruins with loot, the nest of the Mire Matriarch and a fortress guarded by the Dusk Sovereign boss.
- Sky events: Star showers that leave Star Fragments and eclipses that call more creatures. The Telescope of the Crystal Observatory announces them and trades fragments for star maps.
- Full Duskwood and Ghostwood building sets and the Star Lantern.
- Advancements, a JSON config and the `/duskholm` command.

## Getting in

1. Craft Dusk Shards: amethyst shard, glowstone dust and lapis lazuli, shapeless. You need 4 for the altar and 4 more for each trip.
2. Craft the Star Altar: a Dusk Shard in each corner, an amethyst block on each side and a lapis block in the middle.
3. Craft Constellation Pillars: an amethyst block above two blocks of quartz, in a single column, gives 4.
4. In the Overworld, under the open sky, place the altar and put one pillar 3 blocks away to the north, south, east and west, at the same height.
5. Use a Dusk Shard on each pillar to charge it.
6. At night, stand on the altar for two seconds.

The pillars lose their charge after each trip from the Overworld. You arrive next to an altar in Duskholm that works at any time: stand on it to go back. The destination is checked for solid floor, free air and no fluids.

## Riding and upgrades

- Use glow blooms on a Gloomhorn until it shows hearts, then put a saddle on it. Hold jump to charge a leap.
- Smithing table: a Sovereign Core, a duskite armor piece and a duskite ingot give the Sovereign piece, keeping its enchantments. With all four there is no fall damage and you see in the dark.
- Stand on a Mist Geyser for a second to rise to an island; sneak to stay. You can also craft one: dusk stone around a glow bloom (top) and a Dusk Shard (middle).

## Configuration

The file `config/duskholm.json` is created on first start. Missing keys are added without touching your changes. Run `/duskholm reload` to apply edits.

| Key | Default | Meaning |
| --- | --- | --- |
| portalTransitionTicks | 40 | Ticks to stand on the altar before travelling |
| portalLookupRadius | 16 | Radius to look for an existing altar at the destination (never smaller than portalSearchRadius) |
| portalSearchRadius | 32 | Radius to search for a safe landing |
| shadeDamage | 4.0 | Shade attack damage |
| gloomhornDamage | 4.0 | Gloomhorn attack damage |
| bossHealth | 300.0 | Dusk Sovereign health |
| bossDamage | 10.0 | Dusk Sovereign attack damage |
| bossShadeCap | 4 | Maximum Shades the boss keeps alive |
| bossSummonIntervalTicks | 200 | Ticks between boss summons |
| mireLurkerDamage | 4.0 | Mire Lurker attack damage |
| matriarchHealth | 120.0 | Mire Matriarch health |
| matriarchDamage | 7.0 | Mire Matriarch attack damage |
| relicCooldownSeconds | 45 | Wait between uses of a relic |
| watcherFeatherSeconds | 12 | Slow falling from the Watcher's Feather |
| graveBellSeconds | 10 | How long the Grave Bell reveals monsters |
| graveBellRange | 24.0 | Reach of the Grave Bell, in blocks |
| veilLanternSeconds | 30 | How long the Veil Lantern gives night vision |
| custodianHealth | 160.0 | Health of the Crypt Custodian |
| custodianDamage | 8.0 | Melee damage of the Crypt Custodian |
| cryptPlateDamage | 4.0 | Damage of a Crypt Plate |
| peddlerMaxUses | 8 | Uses of each Dusk Peddler trade |
| peddlerHealth | 24.0 | Health of the Dusk Peddler |
| skewerNightVisionSeconds | 30 | Night vision from a Starroot Skewer |
| weaverHealth | 240.0 | Health of the Mist Weaver |
| weaverDamage | 9.0 | Melee damage of the Mist Weaver |
| silkHookRange | 24.0 | Reach of the Silk Hook, in blocks (4 to 48) |
| silkHookCooldownTicks | 40 | Wait between uses of the Silk Hook, in ticks |
| cocoonHatchChance | 0.2 | Chance for a broken Silk Cocoon to hatch (0 to 1) |
| skyEventMinMinutes | 15.0 | Shortest wait between sky events, in minutes with someone in Duskholm |
| skyEventMaxMinutes | 30.0 | Longest wait between sky events |
| starfallWeight | 3 | How likely the next event is a star shower (0 turns it off) |
| eclipseWeight | 1 | How likely the next event is an eclipse (0 turns it off) |
| starfallSeconds | 75 | Length of a star shower |
| starfallIntervalTicks | 60 | Ticks between stars landing near each player |
| eclipseSeconds | 180 | Length of an eclipse |
| eclipseSpawnIntervalTicks | 100 | Ticks between creatures called by an eclipse, per player |
| eclipseCreatureCap | 8 | An eclipse calls no more creatures with this many monsters near the player |
| starMapCost | 3 | Star Fragments for a star map |
| starMapRadius | 32 | How far the Telescope looks for a structure |

## Commands

- `/duskholm reload` reloads the config (permission level 2).
- `/duskholm status` shows how many times the boss was defeated in the world.

## Building

```
./gradlew build
cd forge && ./gradlew build
```

The first command builds Fabric and the second builds Forge. Requires a Java 17 toolchain. The Forge build has its own Gradle 8.8 wrapper, which must run on JDK 17 or 21. Jars are produced in `fabric/build/libs` and `forge/build/libs`.

## License

MIT
