package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

/**
 * Gelum (Frost) — Deals projectile damage, applies Slowness, freezes Water into Frosted Ice.
 */
public class GelumEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("gelum");

    @Override
    public ResourceLocation getAspectId() { return ID; }

    @Override
    public Map<ResourceLocation, Integer> getAspectIntensities() {
        return Map.of(ID, 5);
    }

    @Override
    public SpellRange getDefaultRange() {
        return SpellRange.FAR;
    }

    @Override
    public SpellDuration getDefaultDuration() {
        return SpellDuration.INSTANT;
    }

    @Override
    public boolean apply(GauntletCastContext ctx) {
        boolean acted = false;
        float damage = (float) (4.0 * ctx.potencyMult());
        int slowDuration = (int) (100 * ctx.potencyMult()); // 5 seconds
        int slowAmplifier = (int) Math.min(2, ctx.potencyMult());

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                living.hurt(ctx.world().damageSources().magic(), damage);
                living.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, slowDuration, slowAmplifier));
                acted = true;

                // Freeze nearby water blocks around the target
                BlockPos center = target.blockPosition();
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockPos pos = center.offset(dx, -1, dz);
                        if (ctx.world().getBlockState(pos).is(Blocks.WATER)) {
                            ctx.world().setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
                        }
                    }
                }
            }
        }

        // Freeze water blocks at aimed location if no entity targets
        if (!acted && ctx.hasBlockTargets()) {
            for (BlockPos target : ctx.blockTargets()) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockPos pos = target.offset(dx, 0, dz);
                        if (ctx.world().getBlockState(pos).is(Blocks.WATER)) {
                            ctx.world().setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
                            acted = true;
                        }
                    }
                }
            }
        }

        return acted;
    }
}
