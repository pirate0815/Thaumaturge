package dev.overgrown.thaumaturge.block.aspect_clusters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class OrdoClusterBlock extends AspectClusterBlock {
    public OrdoClusterBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected SimpleParticleType getParticleType() {
        return ParticleTypes.ENCHANT;
    }

    @Override
    protected void triggerBreakEffect(Level world, BlockPos pos, BlockState state, Player player) {
        // Repair nearby tools and armor
        world.getEntities(null, new AABB(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))).forEach(entity -> {
            if (entity.distanceToSqr(Vec3.atCenterOf(pos)) <= 36.0) { // 6 block radius
                if (entity instanceof net.minecraft.world.entity.LivingEntity livingEntity) {
                    livingEntity.getArmorSlots().forEach(stack -> {
                        if (stack.isDamaged() && world.random.nextFloat() < 0.5f) {
                            stack.setDamageValue(stack.getDamageValue() - 1);
                        }
                    });

                    if (livingEntity.getMainHandItem().isDamaged() && world.random.nextFloat() < 0.5f) {
                        livingEntity.getMainHandItem().setDamageValue(livingEntity.getMainHandItem().getDamageValue() - 1);
                    }
                }
            }
        });
    }
}