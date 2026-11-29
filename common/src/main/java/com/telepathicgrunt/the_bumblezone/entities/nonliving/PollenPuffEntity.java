package com.telepathicgrunt.the_bumblezone.entities.nonliving;

import com.mojang.authlib.GameProfile;
import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.blocks.PileOfPollen;
import com.telepathicgrunt.the_bumblezone.entities.datamanagers.pollenpuffentityflowers.PollenPuffEntityPollinateManager;
import com.telepathicgrunt.the_bumblezone.entities.mobs.RootminEntity;
import com.telepathicgrunt.the_bumblezone.items.HoneyBeeLeggings;
import com.telepathicgrunt.the_bumblezone.mixin.blocks.FallingBlockEntityAccessor;
import com.telepathicgrunt.the_bumblezone.mixin.blocks.VineBlockAccessor;
import com.telepathicgrunt.the_bumblezone.mixin.entities.BeeEntityInvoker;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzCriterias;
import com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents;
import com.telepathicgrunt.the_bumblezone.modinit.BzEntities;
import com.telepathicgrunt.the_bumblezone.modinit.BzItems;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import com.telepathicgrunt.the_bumblezone.modules.PlayerDataHandler;
import com.telepathicgrunt.the_bumblezone.packets.UpdateFallingBlockPacket;
import com.telepathicgrunt.the_bumblezone.services.PlatformService;
import com.telepathicgrunt.the_bumblezone.utils.GeneralUtils;
import com.telepathicgrunt.the_bumblezone.utils.LevellessWeightedStateProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiFunction;

public class PollenPuffEntity extends ThrowableItemProjectile {
    private boolean consumed = false;

    public PollenPuffEntity(EntityType<? extends PollenPuffEntity> entityType, Level world) {
        super(entityType, world);
    }

    public PollenPuffEntity(Level level, LivingEntity livingEntity, ItemStack itemStack) {
        super(BzEntities.POLLEN_PUFF_ENTITY.get(), livingEntity, level, itemStack);
    }

    public PollenPuffEntity(Level level, double x, double y, double z, ItemStack itemStack) {
        super(BzEntities.POLLEN_PUFF_ENTITY.get(), x, y, z, level, itemStack);
    }

    public void consumed() {
        consumed = true;
    }

    public boolean isConsumed() {
        return consumed;
    }

    @Override
    protected Item getDefaultItem() {
        return BzItems.POLLEN_PUFF.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && (!this.isInWater() || this.random.nextFloat() < 0.06f)) {
            for (int i = 0; i < 10; ++i) {
                PileOfPollen.spawnParticles(this.level(), this.position(), this.random, 0.015D, 0.015D, -0.001D);
            }
        }

        // make pollen puff be able to hit flowers
        BlockHitResult raytraceresult = this.level().clip(new ClipContext(
                this.position(),
                this.position().add(this.getDeltaMovement().multiply(1, 1, 1)),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                this));

        if (raytraceresult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockpos = raytraceresult.getBlockPos();
            BlockState blockstate = this.level().getBlockState(blockpos);
            if (blockstate.is(BzTags.FLOWERS_ALLOWED_BY_POLLEN_PUFF) && !blockstate.is(BzTags.FLOWERS_FORCED_DISALLOWED_FROM_POLLEN_PUFF)) {
                this.onHit(raytraceresult);
            }
            else if (blockstate.getFluidState().is(FluidTags.WATER)) {
                this.onHit(raytraceresult);
            }
        }
    }

    @Override
    protected void onHit(HitResult rayTraceResult) {
        super.onHit(rayTraceResult);

        if (!this.level().isClientSide()) {
            this.remove(RemovalReason.DISCARDED);
        }
        else {
            for (int i = 0; i < 150; ++i) {
                PileOfPollen.spawnParticles(this.level(), this.position(), this.random, 0.04D, 0.04D, -0.001D);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        if (this.level().isClientSide() || consumed) return; // do not run this code if a block already was set.

        super.onHitEntity(entityRayTraceResult);
        Entity entity = entityRayTraceResult.getEntity();

        // pollinates the bee
        if (entity instanceof Bee && entity.is(BzTags.POLLEN_PUFF_CAN_POLLINATE)) {
            ((BeeEntityInvoker)entity).bumblezone$callSetHasNectar(true);
            ((Bee)entity).resetTicksWithoutNectarSinceExitingHive();

            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
                BzCriterias.POLLEN_PUFF_POLLINATED_BEE_TRIGGER.get().trigger(serverPlayer);
            }
        }
        else if (entity instanceof Panda panda) {
            panda.sneeze(true);

            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
                BzCriterias.POLLEN_PUFF_PANDA_TRIGGER.get().trigger(serverPlayer);
            }
        }
        else if (entity instanceof LargeFireball fireball && fireball.getOwner() instanceof Player) {
            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
                BzCriterias.POLLEN_PUFF_FIREBALL_TRIGGER.get().trigger(serverPlayer);
            }
        }
        else if (entity instanceof FallingBlockEntity fallingBlockEntity && fallingBlockEntity.getBlockState().is(BzBlocks.PILE_OF_POLLEN.get())) {
            BlockState fallingState = fallingBlockEntity.getBlockState();
            int newLayer = Math.min(8, fallingState.getValue(PileOfPollen.LAYERS) + 1);
            ((FallingBlockEntityAccessor)fallingBlockEntity).bumblezone$setBlockState(fallingState.setValue(PileOfPollen.LAYERS, newLayer));

            UpdateFallingBlockPacket.sendToClient(fallingBlockEntity, fallingBlockEntity.getId(), (short)newLayer);
        }

        if (entity instanceof LivingEntity && this.getOwner() instanceof ServerPlayer serverPlayer) {
            PlayerDataHandler.onPollenHit(serverPlayer);
        }

        if (entity instanceof RootminEntity rootminEntity) {
            BlockState blockstate = rootminEntity.getFlowerBlock();
            if (blockstate != null && blockstate.is(BzTags.FLOWERS_ALLOWED_BY_POLLEN_PUFF) && !blockstate.is(BzTags.FLOWERS_FORCED_DISALLOWED_FROM_POLLEN_PUFF)) {
                spawnPlants(rootminEntity.blockPosition(), (r, b) -> blockstate);
            }
        }
        else {
            LevellessWeightedStateProvider possiblePlants = PollenPuffEntityPollinateManager.POLLEN_PUFF_ENTITY_POLLINATE_MANAGER.getPossiblePlants(entity);
            if (possiblePlants != null && GeneralUtils.isPermissionAllowedAtSpot(this.level(), this.getOwner(), BlockPos.containing(entityRayTraceResult.getLocation()), true)) {
                boolean spawnedBlock = spawnPlants(entity.blockPosition(), possiblePlants::getState);

                if (this.getOwner() instanceof ServerPlayer serverPlayer && spawnedBlock && entity.getType() == EntityType.MOOSHROOM) {
                    BzCriterias.POLLEN_PUFF_MOOSHROOM_TRIGGER.get().trigger(serverPlayer);
                }
            }
        }

        if (entity instanceof LivingEntity livingEntity) {
            ItemStack beeLeggings = HoneyBeeLeggings.getEntityBeeLegging(livingEntity);
            var pollinationData = beeLeggings.get(BzDataComponents.HONEY_BEE_LEGGINGS_DATA.get());
            if (pollinationData != null && !entity.isShiftKeyDown()) {
                HoneyBeeLeggings.setPollinated(beeLeggings);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.level().isClientSide() || consumed || !GeneralUtils.isPermissionAllowedAtSpot(this.level(), this.getOwner(), blockHitResult.getBlockPos(), true)) return; // do not run this code if a block already was set.

        BlockState blockstate = this.level().getBlockState(blockHitResult.getBlockPos());
        blockstate.onProjectileHit(this.level(), blockstate, blockHitResult, this);

        if (blockstate.is(BzTags.FLOWERS_ALLOWED_BY_POLLEN_PUFF) && !blockstate.is(BzTags.FLOWERS_FORCED_DISALLOWED_FROM_POLLEN_PUFF)) {
            spawnPlants(blockHitResult.getBlockPos(), (r, b) -> blockstate);
        }
        else if (blockstate.is(Blocks.HONEY_BLOCK) ||
                blockstate.is(Blocks.SOUL_SAND) ||
                blockstate.isFaceSturdy(this.level(), blockHitResult.getBlockPos(), blockHitResult.getDirection()))
        {
            BlockState pileOfPollen = BzBlocks.PILE_OF_POLLEN.get().defaultBlockState();
            BlockPos impactSide = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
            BlockState sideState = this.level().getBlockState(impactSide);
            BlockState belowSideState = this.level().getBlockState(impactSide.below());
            boolean belowSideStateHasCollision = !belowSideState.getCollisionShape(this.level(), impactSide.below()).isEmpty();

            if (sideState.is(pileOfPollen.getBlock())) {
                PileOfPollen.stackPollen(sideState, this.level(), impactSide, pileOfPollen);
                consumed = true;
            }
            else if ((!belowSideStateHasCollision && (sideState.isAir() || sideState.is(BlockTags.FIRE))) || (belowSideStateHasCollision && pileOfPollen.canSurvive(this.level(), impactSide) && sideState.canBeReplaced())) {
                this.level().setBlock(impactSide, pileOfPollen, Block.UPDATE_ALL);
                consumed = true;
            }
        }
    }

    private boolean spawnPlants(BlockPos pos, BiFunction<RandomSource, BlockPos, BlockState> blockStateGetter) {
        boolean spawnedPlant = false;
        int flowerAttempts = 2 + this.random.nextInt(3);
        for (int i = 0; i < flowerAttempts; i++) {
            boolean isTallPlant = false;
            BlockPos newPos = pos.offset(
                    this.random.nextInt(5) - 2,
                    this.random.nextInt(3) - 1,
                    this.random.nextInt(5) - 2);

            BlockState blockstate = blockStateGetter.apply(random, newPos);

            if (blockstate == null || blockstate.is(Blocks.AIR)) {
                return false;
            }

            GameProfile gameProfile = null;
            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
                gameProfile = serverPlayer.getGameProfile();
            }
            ServerPlayer fakePlayer = PlatformService.INSTANCE.getFakePlayer((ServerLevel) this.level(), gameProfile);
            if (blockstate.getBlock() instanceof DoublePlantBlock) {
                isTallPlant = true;
                try {
                    BlockPlaceContext blockPlaceContext = new BlockPlaceContext(
                            fakePlayer,
                            InteractionHand.MAIN_HAND,
                            ItemStack.EMPTY,
                            new BlockHitResult(Vec3.atCenterOf(newPos.above()), Direction.UP, newPos, false)
                    );
                    blockstate = blockstate.getBlock().getStateForPlacement(blockPlaceContext);
                }
                catch (Exception e) {
                    Bumblezone.LOGGER.error("Pollen Puff: Unable to call getStateForPlacement for the following block: {} - Will use original default blockstate instead.", blockstate);
                }
            }
            else if (blockstate.getBlock() instanceof VineBlock vineBlock) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BooleanProperty faceProperty = VineBlock.getPropertyForFace(direction);
                    boolean flag = ((VineBlockAccessor)vineBlock).bumblezone$callCanSupportAtFace(level(), newPos, direction);
                    blockstate = blockstate.setValue(faceProperty, flag);
                }
            }
            else {
                try {
                    BlockPlaceContext blockPlaceContext = new BlockPlaceContext(
                            fakePlayer,
                            InteractionHand.MAIN_HAND,
                            ItemStack.EMPTY,
                            new BlockHitResult(Vec3.atCenterOf(newPos.above()), Direction.UP, newPos, false)
                    );
                    blockstate = blockstate.getBlock().getStateForPlacement(blockPlaceContext);
                }
                catch (Exception e) {
                    Bumblezone.LOGGER.error("Pollen Puff: Unable to call getStateForPlacement for the following block: {} - Will use original default blockstate instead.", blockstate);
                }
            }

            if (blockstate == null || blockstate.is(Blocks.AIR)) {
                return false;
            }

            boolean isFlowerAmount = false;
            if (blockstate.hasProperty(BlockStateProperties.FLOWER_AMOUNT)) {
                BlockState targetBlock = this.level().getBlockState(newPos);
                if (targetBlock.is(blockstate.getBlock()) && targetBlock.getValue(BlockStateProperties.FLOWER_AMOUNT) < 4) {
                    blockstate = blockstate.setValue(BlockStateProperties.FLOWER_AMOUNT, targetBlock.getValue(BlockStateProperties.FLOWER_AMOUNT) + 1);
                    isFlowerAmount = true;
                }
            }

            boolean isWaterBased = blockstate.getFluidState().is(FluidTags.WATER);
            if ((isWaterBased ? this.level().getBlockState(newPos).is(Blocks.WATER) : (isFlowerAmount || this.level().isEmptyBlock(newPos)) && blockstate.canSurvive(this.level(), newPos))) {
                if (blockstate.is(Blocks.MOSS_CARPET)) {
                    BlockState belowState = this.level().getBlockState(newPos.below());
                    if (BuiltInRegistries.BLOCK.getKey(belowState.getBlock()).getPath().contains("carpet") || belowState.is(BlockTags.UNSTABLE_BOTTOM_CENTER) || !belowState.isFaceSturdy(this.level(), newPos.below(), Direction.DOWN, SupportType.FULL)) {
                        continue;
                    }
                }

                if (blockstate.is(Blocks.BAMBOO_SAPLING)) {
                    BlockState belowState = this.level().getBlockState(newPos.below());
                    if (belowState.is(Blocks.BAMBOO_SAPLING) || belowState.is(Blocks.BAMBOO)) {
                        continue;
                    }
                }

                this.level().setBlock(newPos, blockstate, Block.UPDATE_ALL);
                blockstate.getBlock().setPlacedBy(this.level(), newPos, blockstate, fakePlayer, ItemStack.EMPTY);

                if (this.getOwner() instanceof ServerPlayer serverPlayer && blockstate.is(BlockTags.FLOWERS)) {
                    PlayerDataHandler.onFlowerSpawned(serverPlayer);
                    if (isTallPlant) {
                        BzCriterias.POLLEN_PUFF_POLLINATED_TALL_FLOWER_TRIGGER.get().trigger(serverPlayer);
                    }
                }
                spawnedPlant = true;
            }
        }
        return spawnedPlant;
    }
}