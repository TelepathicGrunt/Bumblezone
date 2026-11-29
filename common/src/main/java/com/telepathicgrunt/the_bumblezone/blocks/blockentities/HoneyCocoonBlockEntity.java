package com.telepathicgrunt.the_bumblezone.blocks.blockentities;

import com.telepathicgrunt.the_bumblezone.blocks.HoneyCocoon;
import com.telepathicgrunt.the_bumblezone.configs.BzModCompatibilityConfigs;
import com.telepathicgrunt.the_bumblezone.menus.StrictChestMenu;
import com.telepathicgrunt.the_bumblezone.modcompat.ModChecker;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlockEntities;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzFluids;
import com.telepathicgrunt.the_bumblezone.modinit.BzMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.stream.IntStream;

public class HoneyCocoonBlockEntity extends BzRandomizableContainerBlockEntity {
    private NonNullList<ItemStack> itemStacks = NonNullList.withSize(18, ItemStack.EMPTY);
    private UUID blockEntityUuid = null;

    protected HoneyCocoonBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public HoneyCocoonBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(BzBlockEntities.HONEY_COCOON.get(), blockPos, blockState);
    }

    @Override
    public int getContainerSize() {
        return itemStacks.size();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.the_bumblezone.honey_cocoon");
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, HoneyCocoonBlockEntity honeyCocoonBlockEntity) {
        if (level instanceof ServerLevel serverLevel) {
            boolean lootrActive = ModChecker.lootrPresent && BzModCompatibilityConfigs.allowLootrCompat;
            if (honeyCocoonBlockEntity.getLootTable() != null && blockState.getValue(HoneyCocoon.IS_LOOT_CONTAINER) != lootrActive) {
                serverLevel.setBlock(blockPos, blockState.setValue(HoneyCocoon.IS_LOOT_CONTAINER, lootrActive), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        if (isLootWithLootrOn()) {
            return NonNullList.create();
        }
        return this.itemStacks;
    }

    @Override
    protected void setItems(@NotNull NonNullList<ItemStack> itemStacks) {
        if (isLootWithLootrOn()) {
            return;
        }

        this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < this.itemStacks.size(); i++) {
            if (i < itemStacks.size()) {
                this.itemStacks.set(0, itemStacks.get(i));
            }
        }
    }

    @Override
    public ItemStack getItem(int slotIndex) {
        if (isLootWithLootrOn()) {
            return ItemStack.EMPTY;
        }

        return super.getItem(slotIndex);
    }

    @Override
    public ItemStack removeItem(int slotIndex, int removeAmount) {
        if (isLootWithLootrOn()) {
            return ItemStack.EMPTY;
        }

        return super.removeItem(slotIndex, removeAmount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slotIndex) {
        if (isLootWithLootrOn()) {
            return ItemStack.EMPTY;
        }

        return super.removeItemNoUpdate(slotIndex);
    }

    @Override
    public void setItem(int slotIndex, ItemStack itemStack) {
        if (isLootWithLootrOn()) {
            return;
        }

        super.setItem(slotIndex, itemStack);
    }

    private boolean isLootWithLootrOn() {
        if (this.getLootTable() == null || !ModChecker.lootrPresent || !BzModCompatibilityConfigs.allowLootrCompat) {
            return false;
        }

        BlockState state = this.getBlockState();
        return state.is(BzBlocks.HONEY_COCOON.get()) && state.getValue(HoneyCocoon.IS_LOOT_CONTAINER);
    }

    @Override
    protected AbstractContainerMenu createMenu(int slot, @NotNull Inventory inventory) {
        return new StrictChestMenu(BzMenuTypes.STRICT_9x2.get(), slot, inventory, this, this.getContainerSize() / 9);
    }

    @Override
    public int[] getSlotsForFace(@NotNull Direction direction) {
        return IntStream.range(0, this.getContainerSize()).toArray();
    }

    @Override
    public Direction getInputDirection() {
        return Direction.UP;
    }

    @Override
    public boolean canPlaceItemThroughFace(int i, @NotNull ItemStack stack, Direction direction) {
        if (isLootWithLootrOn()) {
            return false;
        }
        return super.canPlaceItemThroughFace(i, stack, direction);
    }

    @Override
    public boolean canTakeItemThroughFace(int i, @NotNull ItemStack stack, @NotNull Direction direction) {
        if (isLootWithLootrOn()) {
            return false;
        }
        return super.canTakeItemThroughFace(i, stack, direction);
    }

    @Override
    public boolean triggerEvent(int i, int i1) {
        if (i == 1) {
            return true;
        }
        else {
            return super.triggerEvent(i, i1);
        }
    }

    public boolean isUnpackedLoottable() {
        return this.lootTable == null;
    }

    @Override
    public void unpackLootTable(Player player) {
        if (ModChecker.lootrPresent && BzModCompatibilityConfigs.allowLootrCompat) {
            return;
        }

        super.unpackLootTable(player);

        if (this.level != null) {
            BlockState blockState = this.level.getBlockState(this.worldPosition);
            if (blockState.is(BzBlocks.HONEY_COCOON.get()) && blockState.getValue(HoneyCocoon.WATERLOGGED)) {
                this.level.scheduleTick(this.worldPosition, BzFluids.SUGAR_WATER_FLUID.get(), BzFluids.SUGAR_WATER_FLUID.get().getTickDelay(this.level));
                this.level.scheduleTick(this.worldPosition, blockState.getBlock(), HoneyCocoon.waterDropDelay);
            }
        }
    }

    public UUID getBlockEntityUuid () {
        if (this.blockEntityUuid == null) {
            this.blockEntityUuid = UUID.randomUUID();
        }

        return this.blockEntityUuid;
    }

    public ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }

    public long getLootSeed() {
        return this.lootTableSeed;
    }

    // Stop hardcoded container inventory item dropping behavior
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {}

    @Override
    public void loadAdditional(ValueInput valueInput) {
        super.loadAdditional(valueInput);

        this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(valueInput)) {
            ContainerHelper.loadAllItems(valueInput, this.itemStacks);
        }

        this.blockEntityUuid = valueInput.read("blockEntityUuid", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {
        super.saveAdditional(valueOutput);
        if (!this.trySaveLootTable(valueOutput)) {
            ContainerHelper.saveAllItems(valueOutput, this.itemStacks);
        }
        valueOutput.store("blockEntityUuid", UUIDUtil.CODEC, this.getBlockEntityUuid());
    }
}
