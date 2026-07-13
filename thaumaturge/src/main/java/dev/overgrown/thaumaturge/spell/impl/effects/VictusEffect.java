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
 * Victus (Heal) — Heals the target, damaging undead targets instead.
 */
public class VictusEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("victus");

    @Override
    public ResourceLocation getAspectId() {
        return ID;
    }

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
        float amount = (float) (6.0 * ctx.potencyMult());

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                if (living.isInvertedHealAndHarm()) {
                    // Undead take damage from healing magic
                    living.hurt(ctx.world().damageSources().magic(), amount);
                } else {
                    living.heal(amount);
                }
                acted = true;
            }
        }

        return acted;
    }
}
