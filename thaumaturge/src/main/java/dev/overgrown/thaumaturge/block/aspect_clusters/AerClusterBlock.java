package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AerClusterBlock extends AspectClusterBlock {
    public AerClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.CLOUD;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Launch entities upward
        world.getEntities(null, new AABB(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))).forEach(entity -> {
            if (entity.distanceToSqr(Vec3.atCenterOf(pos)) <= 25.0) { // 5 block radius
                entity.push(0, 1.5, 0); // Launch upward
            }
        });
    }
}