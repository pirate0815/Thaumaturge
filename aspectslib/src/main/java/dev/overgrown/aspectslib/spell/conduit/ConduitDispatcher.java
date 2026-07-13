package dev.overgrown.aspectslib.spell.conduit;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.spell.Spell;
import dev.overgrown.aspectslib.spell.SpellContext;
import dev.overgrown.aspectslib.spell.SpellRegistry;
import dev.overgrown.aspectslib.spell.modifier.SpellModifier;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ConduitDispatcher {

    private ConduitDispatcher() {}

    public static boolean dispatch(LivingEntity caster, ItemStack conduitStack) {
        if (!(caster.level() instanceof ServerLevel serverWorld)) {
            AspectsLib.LOGGER.warn("ConduitDispatcher.dispatch called on client side — ignored.");
            return false;
        }
        return dispatchInternal(caster, conduitStack, serverWorld);
    }

    public static boolean dispatch(LivingEntity caster, ItemStack conduitStack,
                                   ServerLevel serverWorld) {
        return dispatchInternal(caster, conduitStack, serverWorld);
    }

    private static boolean dispatchInternal(LivingEntity caster,
                                            ItemStack conduitStack,
                                            ServerLevel world) {
        if (!ConduitRegistry.isValidConduit(conduitStack)) {
            AspectsLib.LOGGER.debug("Dispatch rejected: {} is not a valid conduit.",
                    conduitStack.getItem().getDescriptionId());
            return false;
        }

        var spellIdStr = conduitStack.getOrCreateTag().getString("SpellId");
        var spellId    = spellIdStr.isBlank() ? null
                : net.minecraft.resources.ResourceLocation.tryParse(spellIdStr);

        if (conduitStack.getItem() instanceof IConduit ic) {
            spellId = ic.getStoredSpellId(conduitStack);
        }

        if (spellId == null) {
            AspectsLib.LOGGER.debug("Dispatch rejected: conduit has no stored spell id.");
            return false;
        }

        Spell spell = SpellRegistry.get(spellId).orElse(null);
        if (spell == null) {
            AspectsLib.LOGGER.warn("Dispatch rejected: spell {} is not registered.", spellId);
            return false;
        }

        if (conduitStack.getItem() instanceof IConduit ic && !ic.canCast(conduitStack, caster)) {
            AspectsLib.LOGGER.debug("Dispatch rejected: IConduit#canCast returned false.");
            return false;
        }

        List<SpellModifier> modifiers = resolveModifiers(conduitStack);

        Vec3 castOrigin = caster.getEyePosition();
        SpellContext ctx = buildContext(world, caster, castOrigin, conduitStack, modifiers, spell);

        boolean succeeded = spell.cast(ctx);

        if (conduitStack.getItem() instanceof IConduit ic) {
            ic.onSpellCast(conduitStack, ctx);
        }

        return succeeded;
    }

    private static List<SpellModifier> resolveModifiers(ItemStack stack) {
        if (stack.getItem() instanceof IConduit ic) {
            return ic.getStoredModifiers(stack);
        }
        return Collections.emptyList();
    }

    private static SpellContext buildContext(ServerLevel world,
                                             LivingEntity caster,
                                             Vec3 castOrigin,
                                             ItemStack conduitStack,
                                             List<SpellModifier> modifiers,
                                             Spell spell) {
        double range = spell.getBaseMetadata().getRange();
        Vec3 lookDir = caster.getViewVector(1.0f);
        Vec3 rayEnd  = castOrigin.add(lookDir.scale(range));

        AABB sweepBox = caster.getBoundingBox()
                .expandTowards(lookDir.scale(range))
                .inflate(1.0);

        Entity primaryTarget = null;
        double closestSq     = range * range + 1;

        for (Entity candidate : world.getEntities(caster, sweepBox,
                e -> e instanceof LivingEntity && e.isAlive())) {
            AABB expandedBox = candidate.getBoundingBox().inflate(0.3);
            var hitResult   = expandedBox.clip(castOrigin, rayEnd);
            if (hitResult.isPresent()) {
                double dSq = castOrigin.distanceToSqr(hitResult.get());
                if (dSq < closestSq) {
                    closestSq     = dSq;
                    primaryTarget = candidate;
                }
            }
        }

        // Pass the spell to the builder constructor
        SpellContext.Builder builder = new SpellContext.Builder(world, caster, spell)
                .conduit(conduitStack)
                .castOrigin(castOrigin)
                .modifiers(modifiers);

        if (primaryTarget != null) {
            builder.addEntityTarget(primaryTarget);
        }

        return builder.build();
    }
}