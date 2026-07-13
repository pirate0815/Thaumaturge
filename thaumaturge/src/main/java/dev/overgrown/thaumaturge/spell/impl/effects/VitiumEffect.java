package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Vitium (Flux) — Deals magic damage.
 */
public class VitiumEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("vitium");

    @Override
    public ResourceLocation getAspectId() {
        return ID;
    }

    @Override
    public Map<ResourceLocation, Integer> getAspectIntensities() {
        return Map.of(ID, 3);
    }

    @Override
    public double getStabilityBase() {
        return 0.85;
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
        float damage = (float) (6.0 * ctx.potencyMult());

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                living.hurt(ctx.world().damageSources().magic(), damage);
                acted = true;
            }
        }

        return acted;
    }
}
