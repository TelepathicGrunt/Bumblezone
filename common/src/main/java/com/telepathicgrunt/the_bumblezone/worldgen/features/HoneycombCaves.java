package com.telepathicgrunt.the_bumblezone.worldgen.features;

import com.mojang.serialization.Codec;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzFluids;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import com.telepathicgrunt.the_bumblezone.utils.GeneralUtils;
import com.telepathicgrunt.the_bumblezone.utils.OpenSimplex2CachedColumnNoise;
import com.telepathicgrunt.the_bumblezone.utils.UnsafeBulkSectionAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.List;


public class HoneycombCaves extends Feature<NoneFeatureConfiguration> {
    protected long seed;
    protected static OpenSimplex2CachedColumnNoise noiseGen;
    protected static OpenSimplex2CachedColumnNoise noiseGen2;
    private static final double IDEAL_OPENSIMPLEX2_PAIR_VERTICAL_SAMPLING_OFFSET = 0.4330127018922193; // sqrt(3)/4, half the distance between two lattice points vertically

    public void setSeed(long seed) {
        if (this.seed != seed || noiseGen == null) {
            noiseGen = new OpenSimplex2CachedColumnNoise(seed);
            noiseGen2 = new OpenSimplex2CachedColumnNoise(seed + 1000);
            this.seed = seed;
        }
    }

    private static final int[][] caveMask =
            {
                    {0, 0, 1, 1, 0, 0},
                    {0, 1, 2, 2, 1, 0},
                    {1, 2, 2, 2, 2, 1},
                    {1, 2, 2, 2, 2, 1},
                    {0, 1, 2, 2, 1, 0},
                    {0, 0, 1, 1, 0, 0}
            };

    public HoneycombCaves(Codec<NoneFeatureConfiguration> configFactory) {
        super(configFactory);
    }


    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        setSeed(level.getSeed());
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos().set(context.origin());

        int disallowedBottomRange = Integer.MAX_VALUE;
        int disallowedTopRange = Integer.MIN_VALUE;
        if (level instanceof WorldGenRegion worldGenRegion) {
            Registry<Structure> structureRegistry = worldGenRegion.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            StructureManager structureManager = level.getLevel().structureManager();
            SectionPos sectionPos = SectionPos.of(mutableBlockPos);
            List<StructureStart> structureStarts = GeneralUtils.startsForAllStructure(worldGenRegion, structureManager, sectionPos,
                    struct -> structureRegistry.getOrThrow(structureRegistry.getResourceKey(struct).get()).is(BzTags.NO_CAVES));

            for (StructureStart structureStart : structureStarts) {
                disallowedBottomRange = Math.min(disallowedBottomRange, structureStart.getBoundingBox().minY());
                disallowedTopRange = Math.max(disallowedTopRange, structureStart.getBoundingBox().maxY());
            }
        }

        List<Holder<Block>> moddedCaveEdgeBlocks = BuiltInRegistries.BLOCK.get(BzTags.CAVE_EDGE_BLOCKS_FOR_MODDED_COMPATS).map(holders -> holders.stream().toList()).orElseGet(ArrayList::new);

        int orgX = context.origin().getX();
        int orgY = context.origin().getY();
        int orgZ = context.origin().getZ();

        UnsafeBulkSectionAccess bulkSectionAccess = new UnsafeBulkSectionAccess(context.level());
        OpenSimplex2CachedColumnNoise.ColumnGenerator columnGenerator1 = noiseGen.columnGenerator();
        OpenSimplex2CachedColumnNoise.ColumnGenerator columnGenerator2 = noiseGen2.columnGenerator();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                columnGenerator1.setXZ((orgX + x) * 0.019D, (orgZ + z) * 0.019D);
                columnGenerator2.setXZ((orgX + x) * 0.019D, (orgZ + z) * 0.019D);
                for (int y = 15; y < 241; y++) {
                    if (y > disallowedBottomRange && y < disallowedTopRange) {
                        continue;
                    }

                    mutableBlockPos.set(orgX, orgY, orgZ).move(x, y, z);
                    if (bulkSectionAccess.getSection(mutableBlockPos).hasOnlyAir()) {
                        y += 16;
                        continue;
                    }

                    double noise1 = columnGenerator1.getForY(mutableBlockPos.getY() * 0.038D);

                    if (Math.abs(noise1) >= 0.039D) {
                        y = ySkipping(y, Math.abs(noise1));
                        continue;
                    }

                    double noise2 = columnGenerator2.getForY((mutableBlockPos.getY() * 0.038D) + IDEAL_OPENSIMPLEX2_PAIR_VERTICAL_SAMPLING_OFFSET);

                    double finalNoise = noise1 * noise1 + noise2 * noise2;

                    if (finalNoise < 0.002f) {
                        hexagon(level, bulkSectionAccess, context.chunkGenerator(), mutableBlockPos, context.random(), noise1, moddedCaveEdgeBlocks);
                    }
                    else y = ySkipping(y, finalNoise);
                }
            }
        }
        return true;
    }

    /// Noise generators giving a value very far from our threshold means there a large area where the noise value will remain too far.
    /// This attempts to skip those area in hopes we land into a spot that is much closer to our threshold where we can then be checking every block.
    /// Noise generators can be expensive to run so this is a neat small optimization. Values were chosen based on visual testing.
    private int ySkipping(int y, double noise1) {
        if (noise1 >= 0.85) {
            y += 8;
        }
        else if (noise1 >= 0.75) {
            y += 7;
        }
        else if (noise1 >= 0.65) {
            y += 6;
        }
        else if (noise1 >= 0.55) {
            y += 5;
        }
        else if (noise1 >= 0.45) {
            y += 4;
        }
        else if (noise1 >= 0.35) {
            y += 3;
        }
        else if (noise1 >= 0.28) {
            y += 2;
        }
        else if (noise1 >= 0.22) {
            y += 1;
        }
        return y;
    }

    private static void hexagon(
            WorldGenLevel level,
            UnsafeBulkSectionAccess bulkSectionAccess,
            ChunkGenerator generator,
            BlockPos position,
            RandomSource random,
            double noise,
            List<Holder<Block>> moddedCaveEdgeBlocks)
    {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockState blockState;
        BlockPos.MutableBlockPos tempMutable = new BlockPos.MutableBlockPos();

        int xMaskSize = 6;
        int zMaskSize = 6;
        int xMaskSizeHalf = 3;
        int zMaskSizeHalf = 3;
        for (int x = 0; x < xMaskSize; x++) {
            for (int z = 0; z < zMaskSize; z++) {
                int posResult = caveMask[z][x];
                if (posResult != 0) {
                    mutableBlockPos.set(position).move(x - xMaskSizeHalf, 0, z - zMaskSizeHalf);
                    blockState = bulkSectionAccess.getBlockState(mutableBlockPos);
                    carveAtBlock(level, bulkSectionAccess, generator, random, mutableBlockPos, tempMutable, blockState, posResult, moddedCaveEdgeBlocks, noise);

                    mutableBlockPos.set(position).move(0, x - xMaskSizeHalf, z - zMaskSizeHalf);
                    blockState = bulkSectionAccess.getBlockState(mutableBlockPos);
                    carveAtBlock(level, bulkSectionAccess, generator, random, mutableBlockPos, tempMutable, blockState, posResult, moddedCaveEdgeBlocks, noise);

                    mutableBlockPos.set(position).move(z - zMaskSizeHalf, x - xMaskSizeHalf, 0);
                    blockState = bulkSectionAccess.getBlockState(mutableBlockPos);
                    carveAtBlock(level, bulkSectionAccess, generator, random, mutableBlockPos, tempMutable, blockState, posResult, moddedCaveEdgeBlocks, noise);
                }
            }
        }
    }

    private static void carveAtBlock(
            WorldGenLevel level,
            UnsafeBulkSectionAccess bulkSectionAccess,
            ChunkGenerator generator,
            RandomSource random,
            BlockPos blockPos,
            BlockPos.MutableBlockPos mutable,
            BlockState blockState,
            int posResult,
            List<Holder<Block>> moddedCaveEdgeBlocks,
            double noise)
    {
        if (blockState.canOcclude() && !blockState.canBeReplaced() && !blockState.is(BzTags.FORCE_CAVE_TO_NOT_CARVE)) {
            boolean isBelowSealevel = blockPos.getY() < generator.getSeaLevel();
            boolean isNextToAir = shouldCloseOff(bulkSectionAccess, blockPos, mutable);
            if (!isBelowSealevel && isNextToAir) return;

            if (posResult == 2) {
                if (blockPos.getY() < generator.getSeaLevel()) {
                    bulkSectionAccess.setBlockState(blockPos, BzFluids.SUGAR_WATER_BLOCK.get().defaultBlockState(), false);

                    if (blockState.hasBlockEntity()) {
                        level.getChunk(blockPos).removeBlockEntity(blockPos);
                    }
                }
                else {
                    bulkSectionAccess.setBlockState(blockPos, Blocks.CAVE_AIR.defaultBlockState(), false);

                    if (blockState.hasBlockEntity()) {
                        level.getChunk(blockPos).removeBlockEntity(blockPos);
                    }

                    BlockPos abovePos = blockPos.above();
                    BlockState aboveState = bulkSectionAccess.getBlockState(abovePos);
                    if (!aboveState.isAir() && !aboveState.isCollisionShapeFullBlock(level, abovePos)) {
                        bulkSectionAccess.setBlockState(abovePos, Blocks.CAVE_AIR.defaultBlockState(), false);

                        if (aboveState.getBlock() instanceof DoublePlantBlock && aboveState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                            bulkSectionAccess.setBlockState(abovePos.above(), Blocks.CAVE_AIR.defaultBlockState(), false);
                        }
                    }
                }
            }
            else if (posResult == 1) {
                if (moddedCaveEdgeBlocks.isEmpty()) {
                    if (random.nextInt(3) == 0) {
                        bulkSectionAccess.setBlockState(blockPos, Blocks.HONEYCOMB_BLOCK.defaultBlockState(), false);
                    }
                    else {
                        bulkSectionAccess.setBlockState(blockPos, BzBlocks.FILLED_POROUS_HONEYCOMB.get().defaultBlockState(), false);
                    }
                }
                else {
                    if (random.nextInt(20) != 0 && noise < 0d) {
                        if (random.nextInt(3) == 0) {
                            bulkSectionAccess.setBlockState(blockPos, Blocks.HONEYCOMB_BLOCK.defaultBlockState(), false);
                        } else {
                            bulkSectionAccess.setBlockState(blockPos, BzBlocks.FILLED_POROUS_HONEYCOMB.get().defaultBlockState(), false);
                        }
                    }
                    else {
                        bulkSectionAccess.setBlockState(blockPos, moddedCaveEdgeBlocks.get(random.nextInt(moddedCaveEdgeBlocks.size())).value().defaultBlockState(), false);
                    }
                }

                if (blockState.hasBlockEntity()) {
                    level.getChunk(blockPos).removeBlockEntity(blockPos);
                }
            }
        }
    }

    private static boolean shouldCloseOff(UnsafeBulkSectionAccess bulkSectionAccess,
                                          BlockPos position,
                                          BlockPos.MutableBlockPos mutableBlockPos)
    {
        BlockState blockState;
        for (Direction direction : Direction.values()) {
            mutableBlockPos.set(position).move(direction);
            blockState = bulkSectionAccess.getBlockState(mutableBlockPos);

            if (blockState.is(Blocks.AIR) || blockState.is(BzBlocks.HONEY_WEB.get())) {
                return true;
            }
        }
        return false;
    }
}