package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Motus (Motion) — Applies velocity to objects or entities.
 */
public class MotusEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("motus");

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
        double strength = 2.0 * ctx.potencyMult();

        Vec3 pushDir = ctx.caster().getViewVector(1.0f).normalize();

        for (Entity target : ctx.entityTargets()) {
            // If self-cast, launch the caster in their look direction
            if (target == ctx.caster()) {
                target.push(
                        pushDir.x * strength,
                        Math.max(0.4, pushDir.y * strength),
                        pushDir.z * strength
                );
            } else {
                // Push target away from caster
                Vec3 away = target.position().subtract(ctx.caster().position()).normalize();
                target.push(
                        away.x * strength,
                        0.3 * ctx.potencyMult(),
                        away.z * strength
                );
            }
            target.hurtMarked = true;
            acted = true;
        }

        return acted;
    }
}
