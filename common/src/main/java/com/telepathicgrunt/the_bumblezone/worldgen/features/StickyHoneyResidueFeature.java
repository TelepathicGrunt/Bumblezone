package com.telepathicgrunt.the_bumblezone.worldgen.features;

import com.mojang.serialization.Codec;
import com.telepathicgrunt.the_bumblezone.blocks.StickyHoneyResidue;
import com.telepathicgrunt.the_bumblezone.modinit.BzBlocks;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class StickyHoneyResidueFeature extends Feature<NoneFeatureConfiguration> {

    public StickyHoneyResidueFeature(Codec<NoneFeatureConfiguration> configFactory) {
        super(configFactory);
    }

    private static final BlockState ALL_DIRECTION_RESIDUE = BzBlocks.STICKY_HONEY_RESIDUE.get().defaultBlockState()
            .setValue(StickyHoneyResidue.DOWN, true)
            .setValue(StickyHoneyResidue.UP, true)
            .setValue(StickyHoneyResidue.EAST, true)
            .setValue(StickyHoneyResidue.WEST, true)
            .setValue(StickyHoneyResidue.NORTH, true)
            .setValue(StickyHoneyResidue.SOUTH, true);
    /**
     * Place crystal block attached to a block if it is buried underground or underwater
     */
    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {

        ChunkPos currentChunkPos = ChunkPos.containing(context.origin());
        BlockState originalBlockstate = context.level().getBlockState(context.origin());

        if (originalBlockstate.isAir() && !originalBlockstate.is(BzTags.AIR_LIKE)) {
            BlockState honeyResidue = ALL_DIRECTION_RESIDUE;
            if (honeyResidue.canSurvive(context.level(), context.origin())) {
                honeyResidue = honeyResidue.updateShape(context.level(), context.level(), context.origin(), Direction.DOWN, context.origin(), honeyResidue, context.random());

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for(Direction side : Direction.Plane.HORIZONTAL) {
                    mutableBlockPos.set(context.origin()).move(side);
                    if(!(ChunkPos.containing(mutableBlockPos).equals(currentChunkPos))) {
                        honeyResidue = honeyResidue.setValue(StickyHoneyResidue.FACING_TO_PROPERTY_MAP.get(side), false);
                    }
                }

                if(!StickyHoneyResidue.hasAtleastOneAttachment(honeyResidue)) {
                    return false;
                }

                context.level().setBlock(context.origin(), honeyResidue, Block.UPDATE_ALL);
                context.level().scheduleTick(context.origin(), honeyResidue.getBlock(), 0);
                return true;
            }
        }

        return false;
    }
}