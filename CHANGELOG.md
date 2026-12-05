### **(V.7.20.3 Changes) (1.21.1 Minecraft)**

#### Mod Compat:
(Fabric): Fixed crash with Twilight Forest Chain Block item projectile


### **(V.7.20.2 Changes) (1.21.1 Minecraft)**

#### Loot:
Fixed various Bumblezone structure loot so that they only apply `minecraft:on_random_loot` tagged enchantments onto armor piece instead of any enchantment


### **(V.7.20.1 Changes) (1.21.1 Minecraft)**

#### Misc:
(Fabric): Fixed crash at startup. Idk why it started happening, suspect Fabric Mixin update changed to be more strict about targeting missing classes?
 Requires v1.10.0 or newer Midnightlib now

#### Entities:
Cosmic Crystals Entity respawning after an instant-kill attack now tries to reposition itself better right away (The boss of White Sempiternal Sanctums)

#### Mod Compat:
Make Cosmic Crystal Entity immune to Apotheosis's Execute Affix entirely.
 A new damage type tag `the_bumblezone:cosmic_crystal_direct_die_call_immune` was added for people to add more modded damage type to if the mod calls `die` on the boss directly.

#### Configs:
(Fabric): Fixed missing translation for variantBeeAfterWorldgenSpawnRate config


### **(V.7.20.0 Changes) (1.21.1 Minecraft)**

#### Dimension:
Fixed the dedicated Bumblezone bee spawning from spawning bes outside world top/bottom and causing bees to teleport out.

#### Items:
A new optional resourcepack is added to this mod to apply 26.1.2 Bumblezone's spawn egg textures.
 You can enable it in-game in resourcepack screen (move it to top of Selected column) or extract it from the mod jar to your resourcepacks folder.