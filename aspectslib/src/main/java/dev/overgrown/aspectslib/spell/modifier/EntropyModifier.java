package dev.overgrown.aspectslib.spell.modifier;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.SpellContext;
import dev.overgrown.aspectslib.spell.SpellMetadata;
import java.util.List;
import java.util.Random;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Entropy modifier: Introduces randomness. It may increase potency at the
 * cost of stability, or add a random secondary effect (like a small explosion,
 * poison, or knockback).  The exact behavior is chosen randomly per cast.
 */
public final class EntropyModifier implements SpellModifier {

    private static final Random RANDOM = new Random();

    @Override
    public ResourceLocation getId() {
        return AspectsLib.identifier("entropy");
    }

    @Override
    public SpellMetadata modifyMetadata(SpellMetadata metadata, SpellContext ctx) {
        // Either increase potency but reduce stability, or leave as‑is.
        if (RANDOM.nextBoolean()) {
            double potency = metadata.getPotency();
            metadata.set(SpellMetadata.POTENCY, potency * 1.5);
            double stability = metadata.getStability();
            metadata.set(SpellMetadata.STABILITY, stability * 0.7);
        }
        return metadata;
    }

    @Override
    public void onPreExecute(SpellContext ctx) {
        // Choose a random “extra” effect and store it in context.
        int effect = RANDOM.nextInt(5);
        ctx.putData("entropy_effect", effect);
    }

    @Override
    public void onPostExecute(SpellContext ctx, boolean success) {
        if (!success) return;
        int effect = ctx.getData("entropy_effect", 0);

        ServerLevel world = (ServerLevel) ctx.getWorld();
        Vec3 origin = ctx.getCastOrigin();
        List<LivingEntity> targets = ctx.getEntityTargets().stream()
                .filter(e -> e instanceof LivingEntity)
                .map(e -> (LivingEntity) e)
                .toList();

        switch (effect) {
            case 0: // small explosion
                world.explode(null, origin.x, origin.y, origin.z, 1.5f, false, Level.ExplosionInteraction.NONE);
                break;
            case 1: // poison cloud
                targets.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0)));
                break;
            case 2: // lightning strike (visual only)
                world.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z, 10, 1, 1, 1, 0.1);
                break;
            case 3: // knockback
                targets.forEach(e -> {
                    Vec3 knock = e.position().subtract(origin).normalize().scale(1.5);
                    e.push(knock.x, 0.2, knock.z);
                });
                break;
            case 4: // blindness
                targets.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0)));
                break;
        }
    }
}