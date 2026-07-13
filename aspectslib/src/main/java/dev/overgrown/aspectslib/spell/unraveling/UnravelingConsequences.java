package dev.overgrown.aspectslib.spell.unraveling;

import dev.overgrown.aspectslib.AspectsLib;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Applies game-world consequences when an entity's Unraveling stage advances.
 *
 * <p>Default consequences are registered here; consuming mods can add their own
 * via {@link #addListener}.  Listeners receive the entity and the current stage
 * every {@link UnravelingTracker} tick interval while the entity is above
 * {@link UnravelingStage#NONE}.
 *
 * <h3>Default effects</h3>
 * <table border="1">
 *   <tr><th>Stage</th><th>Default effect (every 5 seconds while active)</th></tr>
 *   <tr><td>ASPECT_BLEED</td><td>Mining Fatigue I</td></tr>
 *   <tr><td>RESONANCE_FRACTURE</td><td>Nausea + Weakness I</td></tr>
 *   <tr><td>ASPECT_SCREAM</td><td>Blindness + Weakness II + Nausea</td></tr>
 *   <tr><td>UNRAVELING</td><td>Wither I + Slowness III + Weakness III</td></tr>
 *   <tr><td>OPENING</td><td>Wither II + persistent effects; spawn warning</td></tr>
 * </table>
 */
public final class UnravelingConsequences {

    private static final List<BiConsumer<LivingEntity, UnravelingStage>> LISTENERS = new ArrayList<>();

    static {
        // Register default effects
        addListener(UnravelingConsequences::defaultEffects);
    }

    private UnravelingConsequences() {}

    /**
     * Fires all registered consequence listeners for the given entity/stage.
     * Called by {@link UnravelingTracker} once per tick interval.
     */
    public static void apply(LivingEntity entity, UnravelingStage stage, float stress) {
        for (BiConsumer<LivingEntity, UnravelingStage> listener : LISTENERS) {
            try {
                listener.accept(entity, stage);
            } catch (Exception e) {
                AspectsLib.LOGGER.error("UnravelingConsequences listener threw: {}", e.getMessage());
            }
        }
    }

    /**
     * Registers a custom consequence listener.
     * The consumer is invoked once per 20-tick interval for every entity whose
     * stage is above NONE.
     */
    public static void addListener(BiConsumer<LivingEntity, UnravelingStage> listener) {
        LISTENERS.add(listener);
    }

    /** Returns an unmodifiable view of all registered listeners. */
    public static List<BiConsumer<LivingEntity, UnravelingStage>> getListeners() {
        return Collections.unmodifiableList(LISTENERS);
    }

    private static void defaultEffects(LivingEntity entity, UnravelingStage stage) {
        // Effects are applied as short-duration status effects so they expire naturally if the stage retreats.
        final int SHORT = 100; // 5 seconds
        switch (stage) {
            case ASPECT_BLEED -> {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.DIG_SLOWDOWN, SHORT, 0, true, false, true));
            }
            case RESONANCE_FRACTURE -> {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.CONFUSION, SHORT, 0, true, false, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, SHORT, 0, true, false, true));
            }
            case ASPECT_SCREAM -> {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.BLINDNESS, SHORT, 0, true, false, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, SHORT, 1, true, false, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.CONFUSION, SHORT, 0, true, false, true));
            }
            case UNRAVELING -> {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WITHER, SHORT, 0, true, true, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, SHORT, 2, true, false, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, SHORT, 2, true, false, true));
            }
            case OPENING -> {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WITHER, SHORT, 1, true, true, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, SHORT, 4, true, false, true));
                entity.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, SHORT, 4, true, false, true));
                // Structural consequence: mark dead zone at location
                if (!entity.level().isClientSide()) {
                    var serverWorld = (net.minecraft.server.level.ServerLevel) entity.level();
                    var chunkPos = entity.chunkPosition();
                    dev.overgrown.aspectslib.aether.AetherManager
                            .markAsDeadZone(serverWorld, chunkPos,
                                    new dev.overgrown.aspectslib.aether.DeadZoneData(
                                            false, serverWorld.getGameTime()));
                    AspectsLib.LOGGER.warn(
                            "OPENING-stage Unraveling at {} caused a Dead Zone at chunk {}",
                            entity.getName().getString(), chunkPos);
                }
            }
            default -> { /* NONE — no effect */ }
        }
    }
}