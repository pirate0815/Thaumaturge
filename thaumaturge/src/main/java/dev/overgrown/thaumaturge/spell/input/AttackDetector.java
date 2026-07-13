package dev.overgrown.thaumaturge.spell.input;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/**
 * Simple visitor used by the gauntlet input mixin to distinguish an ATTACK
 * packet from INTERACT / INTERACT_AT packets.
 *
 * <p>Lives outside the mixin package because Mixin forbids non-{@code @Mixin}
 * classes in the mixin package from being referenced directly at runtime.
 */
public final class AttackDetector implements ServerboundInteractPacket.Handler {

    boolean isAttack = false;

    @Override
    public void onInteraction(InteractionHand hand) {
        // right-click interact — not an attack
    }

    @Override
    public void onInteraction(InteractionHand hand, Vec3 pos) {
        // right-click interact-at — not an attack
    }

    @Override
    public void onAttack() {
        isAttack = true;
    }
}
