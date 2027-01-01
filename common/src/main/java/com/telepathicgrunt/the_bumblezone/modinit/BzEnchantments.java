package com.telepathicgrunt.the_bumblezone.modinit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.CombCutterMarker;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.QuickHandsMarker;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.TugOfWarMarker;
import com.telepathicgrunt.the_bumblezone.enchantments.effects.CurativeEntityEffect;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.HiveLifelineMarker;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.ParalyzeMarker;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.PoisonMarker;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;

public class BzEnchantments {
    public static final Identifier COMB_CUTTER = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "comb_cutter");
    public static final Identifier POTENT_POISON = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "potent_poison");
    public static final Identifier NEUROTOXINS = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "neurotoxins");
    public static final Identifier HIVE_LIFELINE = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "hive_lifeline");
    public static final Identifier CURATIVE = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "curative");

    public static final ResourcefulRegistry<DataComponentType<?>> ENCHANTMENT_EFFECT_COMPONENT_TYPE = ResourcefulRegistries.create(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, Bumblezone.MODID);

    public static final RegistryEntry<DataComponentType<ParalyzeMarker>> PARALYZE_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("paralyze", () -> buildPersistentComponent(ParalyzeMarker.CODEC));
    public static final RegistryEntry<DataComponentType<PoisonMarker>> POISON_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("poison", () -> buildPersistentComponent(PoisonMarker.CODEC));
    public static final RegistryEntry<DataComponentType<CombCutterMarker>> COMB_CUTTER_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("comb_cutter", () -> buildPersistentComponent(CombCutterMarker.CODEC));
    public static final RegistryEntry<DataComponentType<HiveLifelineMarker>> HIVE_LIFELINE_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("hive_lifeline", () -> buildPersistentComponent(HiveLifelineMarker.CODEC));
    public static final RegistryEntry<DataComponentType<QuickHandsMarker>> QUICK_HANDS_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("quick_hands", () -> buildPersistentComponent(QuickHandsMarker.CODEC));
    public static final RegistryEntry<DataComponentType<TugOfWarMarker>> TUG_OF_WAR_MARKER = ENCHANTMENT_EFFECT_COMPONENT_TYPE.register("tug_of_war", () -> buildPersistentComponent(TugOfWarMarker.CODEC));

    public static final ResourcefulRegistry<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECT_TYPE = ResourcefulRegistries.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, Bumblezone.MODID);

    public static final RegistryEntry<MapCodec<CurativeEntityEffect>> CURATIVE_MARKER = ENCHANTMENT_ENTITY_EFFECT_TYPE.register("curative", () -> CurativeEntityEffect.CODEC);

    private static <T> DataComponentType<T> buildPersistentComponent(Codec<T> directCodec) {
        return DataComponentType.<T>builder().persistent(directCodec).cacheEncoding().build();
    }
}
