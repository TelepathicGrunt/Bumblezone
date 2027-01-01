package com.telepathicgrunt.the_bumblezone.enchantments.datacomponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

public record TugOfWarMarker(float mobPullStrengthIncreasePerLevel, float playerPullStrengthIncreasePerLevel)
{
    public static final Codec<TugOfWarMarker> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("mob_pull_strength_increase_per_level").forGetter(TugOfWarMarker::mobPullStrengthIncreasePerLevel),
            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("player_pull_strength_increase_per_level").forGetter(TugOfWarMarker::playerPullStrengthIncreasePerLevel)
    ).apply(instance, TugOfWarMarker::new));
}
