### **(V.7.20.0 Changes) (26.1.2 Minecraft)**

// TODO: Advancement for Curative and Sticky grabby

#### Items:
Added Sticky Grabber item! (unfinished, needs textures, enchantments, and bugfixes)

#### Enchantments:
Added Curative armor treasure enchantment that will make Poison, Nausea, and Paralyzed effect wear off faster. 
 Higher level makes the effects wear off faster. Rarely spawns on armor in Bumblezone's loot tables.
 Shows up in Crystalline Flower but not Enchantment Tables. 
 The effects it wears down is controlled by `the_bumblezone:enchantments/curative_cures` mob effect tag.

Hive Lifeline now shows up very rarely on Bumblezone armor in Bumblezone structure's loot tables.

The above two enchantments showing up in Bumblezone loot tables is controlled by these enchantment tags:
 `the_bumblezone:structures/on_random_armor_loot`
 `the_bumblezone:structures/on_random_armor_loot_rare`

#### Blocks:
Crystalline Flower now has `the_bumblezone:crystalline_flower/weakly_allowed_enchantments` enchantment tag for making enchantments
 show up but not at max enchantment level. Specifically added for Curative enchantment because it is not in `minecraft:on_random_loot` tag nor in `minecraft:in_enchanting_table` tag 
 and I didn't want Curative to show up at level 5 in flower (shows up as level 1 now).