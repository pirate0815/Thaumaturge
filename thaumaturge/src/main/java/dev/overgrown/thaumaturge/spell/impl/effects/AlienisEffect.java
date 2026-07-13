package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Alienis (Rift) — Teleportation. Teleports the target to where the caster is looking,
 * or teleports the caster forward if self-cast.
 */
public class AlienisEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("alienis");

    @Override
    public ResourceLocation getAspectId() {
        return ID;
    }

    @Override
    public Map<ResourceLocation, Integer> getAspectIntensities() {
        return Map.of(ID, 6);
    }

    @Override
    public double getStabilityBase() {
        return 0.80;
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
        ServerPlayer caster = ctx.caster();
        Vec3 look = caster.getViewVector(1.0f);
        double maxDist = 16.0 * ctx.potencyMult();

        // For self-cast (lesser focus), teleport the caster forward
        if (ctx.focusTier().equals("lesser")) {
            Vec3 dest = findSafeTeleportDest(ctx, ctx.castOrigin(), look, maxDist);
            if (dest != null) {
                caster.teleportToWithTicket(dest.x, dest.y, dest.z);
                return true;
            }
            return false;
        }

        // For targeted cast, teleport the primary target to where the caster is looking
        LivingEntity target = ctx.primaryLivingTarget();
        if (target != null) {
            Vec3 dest = findSafeTeleportDest(ctx, ctx.castOrigin(), look, maxDist);
            if (dest != null) {
                target.teleportToWithTicket(dest.x, dest.y, dest.z);
                return true;
            }
        }

        return false;
    }

    private Vec3 findSafeTeleportDest(GauntletCastContext ctx, Vec3 origin, Vec3 direction, double maxDist) {
        // Walk forward along the look vector until we hit a block or reach max distance
        for (int i = (int) maxDist; i >= 1; i--) {
            Vec3 candidate = origin.add(direction.scale(i));
            BlockPos pos = BlockPos.containing(candidate);
            BlockPos above = pos.above();
            if (ctx.world().isEmptyBlock(pos) && ctx.world().isEmptyBlock(above)) {
                return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            }
        }
        return null;
    }
}
