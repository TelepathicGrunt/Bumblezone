package com.telepathicgrunt.the_bumblezone.worldgen.features;

import com.mojang.serialization.Codec;
import com.telepathicgrunt.the_bumblezone.blocks.PileOfPollen;
import com.telepathicgrunt.the_bumblezone.mixin.world.WorldGenRegionAccessor;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzFluids;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import com.telepathicgrunt.the_bumblezone.utils.GeneralUtils;
import com.telepathicgrunt.the_bumblezone.utils.OpenSimplex2CachedColumnNoise;
import com.telepathicgrunt.the_bumblezone.utils.UnsafeBulkSectionAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;


public class PollinatedCaves extends Feature<NoneFeatureConfiguration> {
    //https://github.com/Deadrik/TFC2

    protected long seed;
    protected static OpenSimplex2CachedColumnNoise noiseGen;
    protected static OpenSimplex2CachedColumnNoise noiseGen2;
    private static final double IDEAL_OPENSIMPLEX2_PAIR_VERTICAL_SAMPLING_OFFSET = 0.4330127018922193; // sqrt(3)/4, half the distance between two lattice points vertically

    public void setSeed(long seed) {
        if (this.seed != seed || noiseGen == null) {
            noiseGen = new OpenSimplex2CachedColumnNoise(seed);
            noiseGen2 = new OpenSimplex2CachedColumnNoise(seed + 3451);
            this.seed = seed;
        }
    }

    public PollinatedCaves(Codec<NoneFeatureConfiguration> configFactory) {
        super(configFactory);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        setSeed(level.getSeed());
        BlockPos.MutableBlockPos mutableBlockPos = context.origin().mutable();

        int disallowedBottomRange = Integer.MAX_VALUE;
        int disallowedTopRange = Integer.MIN_VALUE;
        if (context.level() instanceof WorldGenRegion worldGenRegion) {
            Registry<Structure> structureRegistry = worldGenRegion.registryAccess().registry(Registries.STRUCTURE).get();
            StructureManager structureManager = ((WorldGenRegionAccessor)worldGenRegion).bumblezone$getStructureManager();
            ChunkPos chunkPos = new ChunkPos(mutableBlockPos);
            List<StructureStart> structureStarts = structureManager.startsForStructure(chunkPos,
                    struct -> structureRegistry.getHolderOrThrow(structureRegistry.getResourceKey(struct).get()).is(BzTags.NO_CAVES));

            for (StructureStart structureStart : structureStarts) {
                disallowedBottomRange = Math.min(disallowedBottomRange, structureStart.getBoundingBox().minY());
                disallowedTopRange = Math.max(disallowedTopRange, structureStart.getBoundingBox().maxY());
            }
        }

        double noise1;
        double noise2;
        double finalNoise;

        int orgX = context.origin().getX();
        int orgY = context.origin().getY();
        int orgZ = context.origin().getZ();

        UnsafeBulkSectionAccess bulkSectionAccess = new UnsafeBulkSectionAccess(context.level());
        OpenSimplex2CachedColumnNoise.ColumnGenerator columnGenerator1 = noiseGen.columnGenerator();
        OpenSimplex2CachedColumnNoise.ColumnGenerator columnGenerator2 = noiseGen2.columnGenerator();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                columnGenerator1.setXZ((orgX + x) * 0.01D, (orgZ + z) * 0.01D);
                columnGenerator2.setXZ((orgX + x) * 0.01D, (orgZ + z) * 0.01D);
                for (int y = 15; y < context.chunkGenerator().getGenDepth() - 14; y++) {
                    if (y > disallowedBottomRange && y < disallowedTopRange) {
                        continue;
                    }

                    mutableBlockPos.set(orgX, orgY, orgZ).move(x, y, z);
                    if (bulkSectionAccess.getSection(mutableBlockPos).hasOnlyAir()) {
                        y += 16;
                        continue;
                    }

                    noise1 = Math.abs(columnGenerator1.getForY(mutableBlockPos.getY() * 0.0325D));

                    if (noise1 >= 0.1D) {
                        if (noise1 >= 0.6) {
                            y += 6;
                        }
                        else if (noise1 >= 0.55) {
                            y += 4;
                        }
                        else if (noise1 >= 0.45) {
                            y += 2;
                        }
                        continue;
                    }

                    noise2 = columnGenerator2.getForY((mutableBlockPos.getY() * 0.0325D) + IDEAL_OPENSIMPLEX2_PAIR_VERTICAL_SAMPLING_OFFSET);

                    double heightPressure = Math.max((30f - y) / 90f, 0);
                    finalNoise = (noise1 * noise1) + (noise2 * noise2) + heightPressure;

                    if (finalNoise < 0.05f) {
                        carve(level, context.chunkGenerator(), bulkSectionAccess, mutableBlockPos, finalNoise, noise1);
                    }
                    else if (finalNoise >= 0.6) {
                        y += 6;
                    }
                    else if (finalNoise >= 0.55) {
                        y += 4;
                    }
                    else if (finalNoise >= 0.5) {
                        y += 2;
                    }
                }
            }
        }
        return true;
    }

    private static void carve(WorldGenLevel level, ChunkGenerator generator, UnsafeBulkSectionAccess bulkSectionAccess, BlockPos.MutableBlockPos position, double finalNoise, double noise) {
        BlockState currentState = bulkSectionAccess.getBlockState(position);
        if (!currentState.isAir() &&
            currentState.getFluidState().isEmpty() &&
            !currentState.is(BzBlocks.PILE_OF_POLLEN.get()) &&
            !currentState.is(BzTags.FORCE_CAVE_TO_NOT_CARVE))
        {
            // varies the surface of the cave surface
            if (finalNoise > 0.0105f) {
                if ((noise * 3) % 2 < 0.35D) {
                    bulkSectionAccess.setBlockState(position, BzBlocks.FILLED_POROUS_HONEYCOMB.get().defaultBlockState(), false);
                    if (currentState.hasBlockEntity()) {
                        level.getChunk(position).removeBlockEntity(position);
                    }
                }
                return;
            }

            if (position.getY() < generator.getSeaLevel()) {
                bulkSectionAccess.setBlockState(position, BzFluids.SUGAR_WATER_BLOCK.get().defaultBlockState(), false);

                if (currentState.hasBlockEntity()) {
                    level.getChunk(position).removeBlockEntity(position);
                }
                return;
            }

            // cannot carve next to fluids
            BlockPos.MutableBlockPos sidePos = new BlockPos.MutableBlockPos();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                sidePos.set(position).move(direction);
                if (!bulkSectionAccess.getBlockState(sidePos).getFluidState().isEmpty()) {
                    return;
                }
            }

            // places cave air or pollen pile
            position.move(Direction.DOWN);
            BlockState belowState = bulkSectionAccess.getBlockState(position);
            position.move(Direction.UP);

            if (currentState.hasBlockEntity()) {
                level.getChunk(position).removeBlockEntity(position);
            }
            if (!belowState.isAir() && belowState.getFluidState().isEmpty() && belowState.blocksMotion()) {
                bulkSectionAccess.setBlockState(position, BzBlocks.PILE_OF_POLLEN.get().defaultBlockState().setValue(PileOfPollen.LAYERS, (int)Math.max(Math.min((noise + 1D) * 3D, 8), 1)), false);
                level.scheduleTick(position, BzBlocks.PILE_OF_POLLEN.get(), 0);

                int carveHeight = 2;
                for (int i = 0; i < carveHeight; i++) {
                    position.move(Direction.UP);

                    // cannot carve next to fluids
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        sidePos.set(position).move(direction);
                        if (!bulkSectionAccess.getBlockState(sidePos).getFluidState().isEmpty()) {
                            return;
                        }
                    }

                    BlockState stateToReplace = bulkSectionAccess.getBlockState(position);
                    if (stateToReplace.hasBlockEntity()) {
                        level.getChunk(position).removeBlockEntity(position);
                    }

                    bulkSectionAccess.setBlockState(position, Blocks.CAVE_AIR.defaultBlockState(), false);
                }
                position.move(Direction.DOWN, carveHeight);
            }
            else {
                bulkSectionAccess.setBlockState(position, Blocks.CAVE_AIR.defaultBlockState(), false);
            }
        }
    }
}