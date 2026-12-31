package com.telepathicgrunt.the_bumblezone.utils;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class CollisionUtils {

    public static @Nullable Entity getFirstEntityCollision(EntityGetter level, Entity source, AABB testArea, Predicate<Entity> canHitEntity) {
        if (testArea.getSize() < 1.0E-7) {
            return null;
        }
        else {
            Predicate<Entity> canCollide = EntitySelector.NO_SPECTATORS.and(canHitEntity);
            List<Entity> collidingEntities = level.getEntities(source, testArea.inflate(1.0E-7), canCollide);
            if (collidingEntities.isEmpty()) {
                return null;
            } else {
                Entity closestEntity = collidingEntities.getFirst();
                for (Entity entity : collidingEntities) {
                    if (source.distanceTo(entity) < source.distanceTo(closestEntity)) {
                        closestEntity = entity;
                    }
                }
                return closestEntity;
            }
        }
    }

    public static @Nullable BlockPos getFirstBlockCollision(CollisionGetter level, Entity source, AABB testArea) {
        ImmutableList.Builder<BlockPos> colliders = ImmutableList.builder();
        CollisionContext collisionContext = CollisionContext.of(source);
        colliders.addAll(new BlockCollisions(level, collisionContext, testArea, false));
        ImmutableList<BlockPos> collidedBlockPositions = colliders.build();
        if (collidedBlockPositions.isEmpty()) {
            return null;
        }
        else {
            BlockPos closestCollidedBlock = collidedBlockPositions.getFirst();
            for (BlockPos blockPos : collidedBlockPositions) {
                if (source.distanceToSqr(blockPos.getCenter()) < source.distanceToSqr(closestCollidedBlock.getCenter())) {
                    closestCollidedBlock = blockPos;
                }
            }
            return closestCollidedBlock;
        }
    }

    private static class BlockCollisions extends AbstractIterator<BlockPos> {
        private final AABB box;
        private final CollisionContext context;
        private final Cursor3D cursor;
        private final BlockPos.MutableBlockPos pos;
        private final VoxelShape entityShape;
        private final CollisionGetter collisionGetter;
        private final boolean onlySuffocatingBlocks;
        private @Nullable BlockGetter cachedBlockGetter;
        private long cachedBlockGetterPos;

        public BlockCollisions(
                CollisionGetter collisionGetter,
                @Nullable Entity source,
                AABB box,
                boolean onlySuffocatingBlocks
        ) {
            this(collisionGetter, source == null ? CollisionContext.empty() : CollisionContext.of(source), box, onlySuffocatingBlocks);
        }

        public BlockCollisions(
                CollisionGetter collisionGetter,
                CollisionContext context,
                AABB box,
                boolean onlySuffocatingBlocks
        ) {
            this.context = context;
            this.pos = new BlockPos.MutableBlockPos();
            this.entityShape = Shapes.create(box);
            this.collisionGetter = collisionGetter;
            this.box = box;
            this.onlySuffocatingBlocks = onlySuffocatingBlocks;
            int x0 = Mth.floor(box.minX - 1.0E-7) - 1;
            int x1 = Mth.floor(box.maxX + 1.0E-7) + 1;
            int y0 = Mth.floor(box.minY - 1.0E-7) - 1;
            int y1 = Mth.floor(box.maxY + 1.0E-7) + 1;
            int z0 = Mth.floor(box.minZ - 1.0E-7) - 1;
            int z1 = Mth.floor(box.maxZ + 1.0E-7) + 1;
            this.cursor = new Cursor3D(x0, y0, z0, x1, y1, z1);
        }

        private @Nullable BlockGetter getChunk(int x, int z) {
            int chunkX = SectionPos.blockToSectionCoord(x);
            int chunkZ = SectionPos.blockToSectionCoord(z);
            long chunkPos = ChunkPos.pack(chunkX, chunkZ);
            if (this.cachedBlockGetter != null && this.cachedBlockGetterPos == chunkPos) {
                return this.cachedBlockGetter;
            } else {
                BlockGetter result = this.collisionGetter.getChunkForCollisions(chunkX, chunkZ);
                this.cachedBlockGetter = result;
                this.cachedBlockGetterPos = chunkPos;
                return result;
            }
        }

        @Override
        protected BlockPos computeNext() {
            while (this.cursor.advance()) {
                int x = this.cursor.nextX();
                int y = this.cursor.nextY();
                int z = this.cursor.nextZ();
                int cursorFaceType = this.cursor.getNextType();
                if (cursorFaceType != 3) {
                    BlockGetter chunk = this.getChunk(x, z);
                    if (chunk != null) {
                        this.pos.set(x, y, z);
                        BlockState blockState = chunk.getBlockState(this.pos);
                        if ((!this.onlySuffocatingBlocks || blockState.isSuffocating(chunk, this.pos))
                                && (cursorFaceType != 1 || blockState.hasLargeCollisionShape())
                                && (cursorFaceType != 2 || blockState.is(Blocks.MOVING_PISTON))) {
                            VoxelShape blockShape = this.context.getCollisionShape(blockState, this.collisionGetter, this.pos);
                            if (blockShape == Shapes.block()) {
                                if (this.box.intersects(x, y, z, x + 1.0, y + 1.0, z + 1.0)) {
                                    return this.pos.immutable();
                                }
                            }
                            else {
                                VoxelShape shape = blockShape.move(this.pos);
                                if (!shape.isEmpty() && Shapes.joinIsNotEmpty(shape, this.entityShape, BooleanOp.AND)) {
                                    return this.pos.immutable();
                                }
                            }
                        }
                    }
                }
            }

            return (BlockPos) this.endOfData();
        }
    }

}
