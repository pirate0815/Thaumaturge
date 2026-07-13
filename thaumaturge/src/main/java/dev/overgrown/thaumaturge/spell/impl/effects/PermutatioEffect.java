package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Permutatio (Exchange) — Swap the caster and the target positions.
 */
public class PermutatioEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("permutatio");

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
        LivingEntity target = ctx.primaryLivingTarget();
        if (target == null) return false;

        ServerPlayer caster = ctx.caster();
        Vec3 casterPos = caster.position();
        Vec3 targetPos = target.position();
        float casterYaw = caster.getYRot();
        float casterPitch = caster.getXRot();
        float targetYaw = target.getYRot();
        float targetPitch = target.getXRot();

        // Swap positions
        caster.teleportToWithTicket(targetPos.x, targetPos.y, targetPos.z);
        caster.setYRot(targetYaw);
        caster.setXRot(targetPitch);
        target.teleportToWithTicket(casterPos.x, casterPos.y, casterPos.z);
        target.setYRot(casterYaw);
        target.setXRot(casterPitch);

        return true;
    }
}
