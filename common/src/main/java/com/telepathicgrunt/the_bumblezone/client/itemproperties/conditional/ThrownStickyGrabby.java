package com.telepathicgrunt.the_bumblezone.client.itemproperties.conditional;

import com.mojang.serialization.MapCodec;
import com.telepathicgrunt.the_bumblezone.items.HoneyBeeLeggings;
import com.telepathicgrunt.the_bumblezone.items.datacomponents.StickyGrabbyData;
import com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record ThrownStickyGrabby() implements ConditionalItemModelProperty {
    public static final MapCodec<ThrownStickyGrabby> MAP_CODEC = MapCodec.unit(new ThrownStickyGrabby());

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        StickyGrabbyData stickyGrabbyData = itemStack.get(BzDataComponents.STICKY_GRABBY_DATA.get());
        return stickyGrabbyData != null && stickyGrabbyData.thrown();
    }

    @Override
    public MapCodec<ThrownStickyGrabby> type() {
        return MAP_CODEC;
    }
}

