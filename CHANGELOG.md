### **(V.7.19.11 Changes) (26.1.2 Minecraft)**

#### Items:
Adjusted Bumblezone armor a tiny bit to avoid z-fighting

#### Mod Compat:
(NeoForge): Curios Head slot now shows up automatically with Bumblezone on.

(NeoForge): Fixed Flower Headwear not rendering when in Curios Head slot.


### **(V.7.19.10 Changes) (26.1.2 Minecraft)**

#### Biomes:
Fixed Floral Meadows missing Carvable Wax roads

#### Items:
Added new models and textures so Bumblezone armors appear correctly on baby mobs

#### Worldgen:
Switched to using OpenSimplex2 instead of OpenSimplex2F for various worldgen stuff in Bumblezone for a tiny bit more speed.

Caves adjusted to carve more and thus be more likely to be interconnected rather than broken up. Also uses OpenSimplex2CachedColumnNoise for much faster noise generation.

OpenSimplex2CachedColumnNoise and OpenSimplex2 were made by K.jpg so special thanks to them!

Pollinated Caves now place Sugar Water under dimension sea level

#### Mod Compat:
(Fabric): Fixed crash with Twilight Forest Chain Block item projectile

Fixed memory leak with worldgen compat with Productive Bees