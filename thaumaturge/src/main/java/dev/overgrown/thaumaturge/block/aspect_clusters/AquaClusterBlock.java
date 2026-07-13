package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AquaClusterBlock extends AspectClusterBlock {
    public AquaClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.DRIPPING_WATER;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Extinguish fires and create water in nearby areas
        BlockPos.withinManhattan(pos, 4, 4, 4).forEach(blockPos -> {
            if (world.getBlockState(blockPos).is(net.minecraft.world.level.block.Blocks.FIRE)) {
                world.removeBlock(blockPos, false);
            } else if (world.getBlockState(blockPos).isAir() && world.random.nextFloat() < 0.3f) {
                world.setBlockAndUpdate(blockPos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
            }
        });

        // Extinguish entities
        world.getEntities(null, new AABB(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))).forEach(entity -> {
            if (entity.distanceToSqr(Vec3.atCenterOf(pos)) <= 25.0 && entity.isOnFire()) {
                entity.clearFire();
            }
        });
    }
}