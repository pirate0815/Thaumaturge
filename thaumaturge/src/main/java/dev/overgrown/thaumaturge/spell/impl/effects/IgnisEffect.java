package dev.overgrown.thaumaturge.spell.impl.effects;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.cost.SpellDuration;
import dev.overgrown.aspectslib.spell.cost.SpellRange;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ignis (Fire) — Deals fire damage, sets targets on fire, can ignite blocks.
 */
public class IgnisEffect implements GauntletSpellEffect {

    private static final ResourceLocation ID = AspectsLib.identifier("ignis");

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
        int fireTicks = (int) (100 * ctx.potencyMult()); // 5 seconds

        for (Entity target : ctx.entityTargets()) {
            if (target instanceof LivingEntity living) {
                living.hurt(ctx.world().damageSources().onFire(), damage);
                living.setSecondsOnFire(fireTicks / 20);
                acted = true;
            }
        }

        // Ignite the block the caster is aiming at if no entity targets hit
        if (!acted && ctx.hasBlockTargets()) {
            for (BlockPos target : ctx.blockTargets()) {
                BlockPos above = target.above();
                ServerLevel world = ctx.world();
                if (world.isEmptyBlock(above) && BaseFireBlock.canBePlacedAt(world, above, ctx.caster().getDirection())) {
                    BlockState fireState = BaseFireBlock.getState(world, above);
                    world.setBlockAndUpdate(above, fireState);
                    acted = true;
                    break;
                }
            }
        }

        return acted;
    }
}
