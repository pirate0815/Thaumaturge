package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class IgnisClusterBlock extends AspectClusterBlock {
    public IgnisClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.FLAME;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Set nearby blocks and entities on fire
        BlockPos.withinManhattan(pos, 3, 3, 3).forEach(blockPos -> {
            if (world.getBlockState(blockPos).isAir() && world.random.nextFloat() < 0.7f) {
                world.setBlockAndUpdate(blockPos, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
            }
        });

        world.getEntities(null, new AABB(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))).forEach(entity -> {
            if (entity.distanceToSqr(Vec3.atCenterOf(pos)) <= 16.0) { // 4 block radius
                entity.setSecondsOnFire(5); // Set on fire for 5 seconds
            }
        });
    }
}