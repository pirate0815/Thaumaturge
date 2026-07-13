package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PerditioClusterBlock extends AspectClusterBlock {
    public PerditioClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.SMOKE;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Damage nearby tools and armor, and cause random block decay
        world.getEntities(null, new AABB(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))).forEach(entity -> {
            if (entity.distanceToSqr(Vec3.atCenterOf(pos)) <= 36.0) { // 6 block radius
                if (entity instanceof net.minecraft.world.entity.LivingEntity livingEntity) {
                    livingEntity.getArmorSlots().forEach(stack -> {
                        if (!stack.isDamaged() && world.random.nextFloat() < 0.3f) {
                            stack.setDamageValue(1);
                        } else if (stack.isDamaged() && world.random.nextFloat() < 0.5f) {
                            stack.setDamageValue(stack.getDamageValue() + 1);
                        }
                    });

                    if (world.random.nextFloat() < 0.4f) {
                        livingEntity.getMainHandItem().hurtAndBreak(1, livingEntity, e -> {});
                    }
                }
            }
        });

        // Randomly damage blocks
        BlockPos.withinManhattan(pos, 4, 4, 4).forEach(blockPos -> {
            if (world.random.nextFloat() < 0.1f &&
                    !world.getBlockState(blockPos).isAir() &&
                    world.getBlockState(blockPos).getDestroySpeed(world, blockPos) >= 0) {
                world.destroyBlock(blockPos, true);
            }
        });
    }
}