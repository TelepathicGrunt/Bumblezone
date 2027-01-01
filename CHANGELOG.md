### **(V.7.20.0 Changes) (26.1.2 Minecraft)**

#### Items:
Added Sticky Grabber item! Craft it or find it in Bumblezone loot.
 Right click to throw it and let it attach to blocks or entities! 
 Right click again to pull other entities towards you (including items) or to pull yourself towards the attached block.
 Cannot attach to blocks or entities in water. Mob pull strength is impacted by player size and attached entity size.
 To detach quickly, switch to another item in hand or crouch.
 Also adds entry to vanilla's stats screen for how many times you pulled.
 Has the following tags for better control over behavior:
 `the_bumblezone:sticky_grabby/cannot_attach_to` block tag
 `the_bumblezone:sticky_grabby/cannot_attach_to` entity type tag
 `the_bumblezone:sticky_grabby/maintain_full_pull_strength` entity type tag

(unfinished, needs textures)

#### Enchantments:
Added Curative armor treasure enchantment that will make Poison, Nausea, and Paralyzed effect wear off faster. 
 Higher level makes the effects wear off faster. Rarely spawns on armor in Bumblezone's loot tables.
 Shows up in Crystalline Flower but not Enchantment Tables. 
 The effects it wears down is controlled by `the_bumblezone:enchantments/curative_cures` mob effect tag.

Hive Lifeline now shows up very rarely on Bumblezone armor in Bumblezone structure's loot tables.

The above two enchantments showing up in Bumblezone loot tables is controlled by these enchantment tags:
 `the_bumblezone:structures/on_random_armor_loot`
 `the_bumblezone:structures/on_random_armor_loot_rare`

Added Quick Hands and Tug Of War enchantments that only apply to the new Sticky Grabby item.
 The enchantments change how fast/far the item can be thrown and how strong it's pull behavior is.

#### Blocks:
Crystalline Flower now has `the_bumblezone:crystalline_flower/weakly_allowed_enchantments` enchantment tag for making enchantments
 show up but not at max enchantment level. Specifically added for Curative enchantment because it is not in `minecraft:on_random_loot` tag nor in `minecraft:in_enchanting_table` tag 
 and I didn't want Curative to show up at level 5 in flower (shows up as level 1 now).