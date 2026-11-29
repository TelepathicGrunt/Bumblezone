package com.telepathicgrunt.the_bumblezone.blocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.telepathicgrunt.the_bumblezone.blocks.blockentities.PotionCandleBlockEntity;
import com.telepathicgrunt.the_bumblezone.configs.BzGeneralConfigs;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzCriterias;
import com.telepathicgrunt.the_bumblezone.modinit.BzSounds;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import com.telepathicgrunt.the_bumblezone.platform.BlockExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SuperCandleWick extends Block implements SimpleWaterloggedBlock, BlockExtension {
    public static final BooleanProperty LIT = AbstractCandleBlock.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape AABB = Block.box(7.0D, 0.0D, 7.0D, 9.0D, 6.0D, 9.0D);
    private static final int NORMAL_LIGHT_LEVEL = 15;
    private static final int SOUL_LIGHT_LEVEL = 14;
    private final boolean isSoul;

    public static final MapCodec<SuperCandleWick> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("is_soul").forGetter(wick -> wick.isSoul),
            SuperCandleWick.propertiesCodec()
    ).apply(instance, SuperCandleWick::new));

    public SuperCandleWick(boolean isSoul, Properties properties) {
        super(properties
                .mapColor(MapColor.COLOR_BLACK)
                .lightLevel((blockState) -> blockState.getValue(LIT) ? (isSoul ? SOUL_LIGHT_LEVEL : NORMAL_LIGHT_LEVEL) : 0)
                .replaceable()
                .noCollision()
                .noLootTable()
                .pushReaction(PushReaction.DESTROY)
                .forceSolidOff());

        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, Boolean.FALSE).setValue(WATERLOGGED, Boolean.FALSE));
        this.isSoul = isSoul;
    }

    @Override
    public MapCodec<? extends SuperCandleWick> codec() {
        return CODEC;
    }

    public boolean isSoul() {
        return isSoul;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
        return levelReader.getBlockState(blockPos.below()).getBlock() instanceof SuperCandle;
    }

    @Override
    public void neighborChanged(BlockState blockstate, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean notify) {
        if (!this.canSurvive(blockstate, level, pos)) {
            // Can't use destroyBlock because it skips air marked blocks like this wick.
            FluidState fluidState = level.getFluidState(pos);
            level.levelEvent(2001, pos, Block.getId(blockstate));

            boolean bl2 = level.setBlock(pos, fluidState.createLegacyBlock(), 3, 512);
            if (bl2) {
                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(null, blockstate));
            }
        }
        else {
            super.neighborChanged(blockstate, level, pos, block, orientation, notify);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel level, BlockPos blockPos, boolean pushed) {
        super.affectNeighborsAfterRemoval(blockState, level, blockPos, false);
        setBelowLit(level, blockPos, false);
    }

    @Override
    public BlockState updateShape(BlockState blockstate,
                                  LevelReader levelReader,
                                  ScheduledTickAccess tickAccess,
                                  BlockPos currentPos,
                                  Direction facing,
                                  BlockPos facingPos,
                                  BlockState facingState,
                                  RandomSource randomSource)
    {
        if (blockstate.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(levelReader));
        }

        return super.updateShape(blockstate, levelReader, tickAccess, currentPos, facing, facingPos, facingState, randomSource);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable LivingEntity livingEntity, BlockGetter world, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.getValue(WATERLOGGED) && fluid.is(FluidTags.WATER);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (!state.getValue(WATERLOGGED) && fluidState.is(FluidTags.WATER)) {
            if (fluidState.isSource()) {
                BlockState blockstate = state.setValue(WATERLOGGED, Boolean.TRUE);
                if (state.getValue(LIT)) {
                    extinguish(null, blockstate, level, pos);
                }
                else {
                    level.setBlock(pos, blockstate, Block.UPDATE_ALL);
                }
            }
            else {
                level.setBlock(pos, fluidState.createLegacyBlock(), Block.UPDATE_ALL);
            }
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            return true;
        }
        else {
            return false;
        }
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!state.getValue(LIT) && entity instanceof Projectile projectile) {
            if (!level.isClientSide() && projectile.isOnFire() && SuperCandle.canBeLit(level, state, pos.below())) {
                boolean litWick = SuperCandleWick.setLit(level, level.getBlockState(pos), pos, true);
                if (litWick && projectile.getOwner() instanceof ServerPlayer serverPlayer) {
                    BlockEntity blockEntity = level.getBlockEntity(pos.below());
                    if (blockEntity instanceof PotionCandleBlockEntity potionCandleBlockEntity &&
                            potionCandleBlockEntity.getMobEffect() != null &&
                            potionCandleBlockEntity.getMobEffect().value().isInstantenous() &&
                            !potionCandleBlockEntity.getMobEffect().value().isBeneficial())
                    {
                        BzCriterias.PROJECTILE_LIGHT_INSTANT_POTION_CANDLE_TRIGGER.get().trigger(serverPlayer);
                    }
                }
            }
        }

        if (state.getValue(LIT) && !level.isClientSide()) {
            boolean isProjectile = entity instanceof Projectile;
            boolean entityInSpace =
                    isProjectile ||
                    Shapes.joinIsNotEmpty(
                            AABB.move(pos.getX(), pos.getY(), pos.getZ()),
                            Shapes.create(entity.getBoundingBox()),
                            BooleanOp.AND);

            if (entityInSpace && (BzGeneralConfigs.superCandlesBurnsMobs || isProjectile)) {
                if (!entity.fireImmune()) {
                    entity.setRemainingFireTicks(entity.getRemainingFireTicks() + 1);
                    if (entity.getRemainingFireTicks() <= 0) {
                        entity.setRemainingFireTicks(1);
                    }

                    entity.hurt(level.damageSources().inFire(), 0.5f);
                }
            }
        }
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
    }

    // passed in position should be the spot directly below the wick
    public static boolean isSoulBelowInRange(LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        mutableBlockPos.set(blockPos);
        ChunkAccess chunkAccess = levelAccessor.getChunk(blockPos);
        for (int i = 0; i < mutableBlockPos.getY() - chunkAccess.getMinY(); i++) {
            BlockState currentState = chunkAccess.getBlockState(mutableBlockPos);
            if (currentState.is(BlockTags.SOUL_FIRE_BASE_BLOCKS)) {
                return true;
            }
            else if (!currentState.is(BzTags.CANDLE_BASES)) {
                return false;
            }
            mutableBlockPos.move(Direction.DOWN);
        }
        return false;
    }

    // passed in position should be the base candle itself
    public static BlockPos getLitWickPositionAbove(LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        mutableBlockPos.set(blockPos);
        ChunkAccess chunkAccess = levelAccessor.getChunk(blockPos);
        for (int i = 0; i < chunkAccess.getMaxY() - mutableBlockPos.getY(); i++) {
            BlockState currentState = chunkAccess.getBlockState(mutableBlockPos);
            if (currentState.is(BzTags.CANDLE_WICKS)) {
                return mutableBlockPos.immutable();
            }
            else if (!currentState.is(BzTags.CANDLE_BASES)) {
                return null;
            }
            mutableBlockPos.move(Direction.UP);
        }
        return null;
    }

    public static boolean setLit(LevelAccessor levelAccessor, BlockState blockState, BlockPos blockPos, boolean lit) {
        if (blockState.getBlock() instanceof SuperCandleWick && !(lit && blockState.getValue(WATERLOGGED))) {
            boolean isBelowSoul = isSoulBelowInRange(levelAccessor, blockPos.below());
            Block wickBlock = (isBelowSoul && lit) ? BzBlocks.SUPER_CANDLE_WICK_SOUL.get() : BzBlocks.SUPER_CANDLE_WICK.get();
            boolean litWick = levelAccessor.setBlock(blockPos, wickBlock.defaultBlockState()
                        .setValue(LIT, lit)
                        .setValue(WATERLOGGED, blockState.getValue(WATERLOGGED)
                    ), 11) && lit;

            if (lit) {
                levelAccessor.playSound(null, blockPos, BzSounds.SUPER_CANDLE_WICK_LIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            setBelowLit(levelAccessor, blockPos, lit);
            return litWick;
        }
        return false;
    }

    public static void setBelowLit(LevelAccessor levelAccessor, BlockPos blockPos, boolean lit) {
        BlockPos belowPos = blockPos.below();
        BlockState candleBase = levelAccessor.getBlockState(belowPos);
        if (candleBase.getBlock() instanceof SuperCandle) {
            levelAccessor.setBlock(belowPos, candleBase.setValue(LIT, lit), 11);
        }
    }

    public static void extinguish(Player player, BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos) {
        setLit(levelAccessor, blockState, blockPos, false);
        if (blockState.getBlock() instanceof SuperCandleWick) {
            levelAccessor.addParticle(ParticleTypes.SMOKE, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.2, (double)blockPos.getZ() + 0.5, 0.0D, 0.1F, 0.0D);
        }

        levelAccessor.playSound(null, blockPos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        levelAccessor.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            addParticlesAndSound(level,
                new Vec3(
                    pos.getX() + 0.5D + ((random.nextDouble() * 0.26D) - 0.13D),
                    pos.getY() + 0.75D + (random.nextDouble() * 0.15D),
                    pos.getZ() + 0.5D + ((random.nextDouble() * 0.26D) - 0.13D)),
                random,
                this.isSoul);

            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (state.is(BzTags.CANDLE_WICKS) && state.getValue(LIT)) {
            if (isSoul) {
                return 3;
            }
            else {
                return 5;
            }
        }
        return 0;
    }

    private static void addParticlesAndSound(Level level, Vec3 offset, RandomSource random, boolean isSoul) {
        float chance = random.nextFloat();
        if (chance < 0.5F) {
            level.addParticle(ParticleTypes.SMOKE, offset.x, offset.y, offset.z, 0.0D, 0.0D, 0.0D);
            if (chance < 0.17F) {
                level.playLocalSound(offset.x, offset.y + 0.5D, offset.z, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
            }
        }

        if (chance < 0.2F) {
            if (isSoul) {
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, offset.x, offset.y - 0.75d, offset.z, 0.0D, 0.0D, 0.0D);
            }
            else {
                level.addParticle(ParticleTypes.SMALL_FLAME, offset.x, offset.y - 0.75d, offset.z, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected boolean isPathfindable(BlockState blockState, PathComputationType pathComputationType) {
        return !(blockState.hasProperty(LIT) && blockState.getValue(LIT));
    }

    @Override
    public PathType bz$getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, Mob mob) {
        if (state.hasProperty(LIT) && state.getValue(LIT)) {
            return PathType.FIRE;
        }
        return null;
    }

    public static void attemptCandleLighting(LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockPos candleBasePos = blockPos;
        BlockPos wickPos = blockPos.above();
        BlockPos belowBasePos = blockPos.below();

        BlockState currentState = levelAccessor.getBlockState(candleBasePos);
        if (currentState.is(BzTags.CANDLE_BASES)) {
            currentState = levelAccessor.getBlockState(wickPos);
        }
        else if (currentState.getBlock() instanceof SuperCandleWick) {
            wickPos = blockPos;
            candleBasePos = blockPos.below();
            belowBasePos = blockPos.below(2);
        }

        if (currentState.getBlock() instanceof SuperCandleWick && !currentState.getValue(LIT) && !currentState.getValue(WATERLOGGED)) {
            boolean isBelowSoul = isSoulBelowInRange(levelAccessor, belowBasePos);
            Block wickBlock = isBelowSoul ? BzBlocks.SUPER_CANDLE_WICK_SOUL.get() : BzBlocks.SUPER_CANDLE_WICK.get();
            levelAccessor.setBlock(wickPos, wickBlock.defaultBlockState().setValue(LIT, true), 11);
            levelAccessor.playSound(null, wickPos, BzSounds.SUPER_CANDLE_WICK_LIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            setBelowLit(levelAccessor, wickPos, true);
        }
    }
}
