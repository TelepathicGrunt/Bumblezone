package com.telepathicgrunt.the_bumblezone.items.datacomponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;
import java.util.UUID;

public record StickyGrabbyData(Optional<UUID> spawnedHand, boolean thrown) {
    public static final Codec<StickyGrabbyData> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            UUIDUtil.CODEC.optionalFieldOf("spawnedHand").forGetter(StickyGrabbyData::spawnedHand),
            Codec.BOOL.fieldOf("thrown").forGetter(StickyGrabbyData::thrown)
    ).apply(instance, StickyGrabbyData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StickyGrabbyData> DIRECT_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(UUIDUtil.CODEC.optionalFieldOf("spawnedHand").codec()), StickyGrabbyData::spawnedHand,
            ByteBufCodecs.BOOL, StickyGrabbyData::thrown,
            StickyGrabbyData::new);

    public StickyGrabbyData() {
        this(Optional.empty(), false);
    }

    public StickyGrabbyData(UUID spawnedHand) {
        this(Optional.ofNullable(spawnedHand), spawnedHand != null);
    }
}
