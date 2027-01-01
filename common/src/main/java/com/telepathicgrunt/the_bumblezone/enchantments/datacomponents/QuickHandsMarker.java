package com.telepathicgrunt.the_bumblezone.enchantments.datacomponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

public record QuickHandsMarker(float speedIncreasePerLevel)
{
    public static final Codec<QuickHandsMarker> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("speed_increase_per_level").forGetter(QuickHandsMarker::speedIncreasePerLevel)
    ).apply(instance, QuickHandsMarker::new));
}
