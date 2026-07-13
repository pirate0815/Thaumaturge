package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Mortuus (Curse) — Deals magic damage and applies harmful status effects on hit entities.
 */
public class MortuusEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("mortuus");

    @Override
    public ResourceLocation getAspectId() {
        return ID;
    }

    @Override
    public Map<ResourceLocation, Integer> getAspectIntensities() {
        return Map.of(ID, 6);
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
        int duration = (int) (200 * ctx.potencyMult()); // 10 seconds

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                living.hurt(ctx.world().damageSources().magic(), damage);
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, 1));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0));
                living.addEffect(new MobEffectInstance(MobEffects.HUNGER, duration, 1));
                acted = true;
            }
        }

        return acted;
    }
}
