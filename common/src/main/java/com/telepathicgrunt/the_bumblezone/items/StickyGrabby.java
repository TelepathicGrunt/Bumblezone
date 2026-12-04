package com.telepathicgrunt.the_bumblezone.items;

import com.telepathicgrunt.the_bumblezone.entities.nonliving.StickyGrabbyEntity;
import com.telepathicgrunt.the_bumblezone.items.datacomponents.StickyGrabbyData;
import com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents;
import com.telepathicgrunt.the_bumblezone.modinit.BzSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

public class StickyGrabby extends Item {
    public StickyGrabby(Properties properties) {
        super(properties
                .stacksTo(1)
                .component(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData())
        );
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(itemStack, level, owner, slot);

        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND) {
            // Item is no longer in hand, remove hand in world
            StickyGrabbyData stickyGrabbyData = itemStack.get(BzDataComponents.STICKY_GRABBY_DATA.get());
            if (stickyGrabbyData != null && stickyGrabbyData.spawnedHand().isPresent()) {
                Entity uncheckedStickyGrabbyEntity = level.getEntity(stickyGrabbyData.spawnedHand().get());
                if (uncheckedStickyGrabbyEntity instanceof StickyGrabbyEntity) {
                    uncheckedStickyGrabbyEntity.discard();
                }
            }
            itemStack.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
            return;
        }

        // Make sure hand exists in world
        StickyGrabbyData stickyGrabbyData = itemStack.get(BzDataComponents.STICKY_GRABBY_DATA.get());
        if (stickyGrabbyData != null && stickyGrabbyData.spawnedHand().isPresent()) {
            Entity uncheckedStickyGrabbyEntity = level.getEntity(stickyGrabbyData.spawnedHand().get());
            if (!(uncheckedStickyGrabbyEntity instanceof StickyGrabbyEntity)) {
                itemStack.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
            }
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        super.use(level, player, hand);

        ItemStack itemStack = player.getItemInHand(hand);
        if (!(itemStack.getItem() instanceof StickyGrabby)) {
            return InteractionResult.FAIL;
        }

        StickyGrabbyData stickyGrabbyData = itemStack.get(BzDataComponents.STICKY_GRABBY_DATA.get());

        boolean pulled = false;
        if (stickyGrabbyData != null && stickyGrabbyData.spawnedHand().isPresent()) {
            Entity uncheckedStickyGrabbyEntity = level.getEntity(stickyGrabbyData.spawnedHand().get());
            if (uncheckedStickyGrabbyEntity instanceof StickyGrabbyEntity stickyGrabbyEntity) {
                stickyGrabbyEntity.pull();
                pulled = true;
                itemStack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
            }
            else {
                itemStack.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
            }
        }

        if (!pulled) {
            if (!level.isClientSide() && stickyGrabbyData != null && !stickyGrabbyData.thrown()) {
                // TODO; Sticky grabby throw sound
                level.playSound(null, player.getX(), player.getY(), player.getZ(), BzSounds.DIRT_PELLET_THROW.get(), SoundSource.PLAYERS, 0.5F, 0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F));
                // TODO: Enchantment to increase throw speed
                // TODO: enchantment to increase pull power
                StickyGrabbyEntity stickyGrabbyEntity = new StickyGrabbyEntity(level, player, 1, 1, 1);
                level.addFreshEntity(stickyGrabbyEntity);

                itemStack.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData(stickyGrabbyEntity.getUUID()));
                player.awardStat(Stats.ITEM_USED.get(this));
                itemStack.causeUseVibration(player, GameEvent.ITEM_INTERACT_START);
            }
        }

        return InteractionResult.SUCCESS;
    }
}