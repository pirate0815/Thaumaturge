package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Aer (Air) — Deals wind charge damage and knocks the target back.
 */
public class AerEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("aer");

    @Override
    public ResourceLocation getAspectId() {
        return ID;
    }

    @Override
    public Map<ResourceLocation, Integer> getAspectIntensities() {
        return Map.of(ID, 4);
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
        float damage = (float) (3.0 * ctx.potencyMult());
        double knockback = 1.5 * ctx.potencyMult();

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                living.hurt(ctx.world().damageSources().magic(), damage);

                // Knockback away from caster
                Vec3 direction = target.position().subtract(ctx.caster().position()).normalize();
                living.push(
                        direction.x * knockback,
                        0.4 * ctx.potencyMult(),
                        direction.z * knockback
                );
                living.hurtMarked = true;
                acted = true;
            }
        }

        return acted;
    }
}
