package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TerraClusterBlock extends AspectClusterBlock {
    public TerraClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.ITEM_SLIME;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Grow plants and grass in nearby areas
        BlockPos.withinManhattan(pos, 5, 3, 5).forEach(blockPos -> {
            BlockState blockState = world.getBlockState(blockPos);

            if (blockState.is(net.minecraft.world.level.block.Blocks.DIRT)) {
                world.setBlockAndUpdate(blockPos, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
            } else if (blockState.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) {
                // Randomly grow tall grass or flowers
                BlockPos abovePos = blockPos.above();
                if (world.getBlockState(abovePos).isAir() && world.random.nextFloat() < 0.4f) {
                    world.setBlockAndUpdate(abovePos,
                            world.random.nextBoolean() ?
                                    net.minecraft.world.level.block.Blocks.GRASS.defaultBlockState() :
                                    net.minecraft.world.level.block.Blocks.DANDELION.defaultBlockState());
                }
            }
        });
    }
}