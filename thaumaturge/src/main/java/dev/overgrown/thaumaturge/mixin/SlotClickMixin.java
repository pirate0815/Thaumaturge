package dev.overgrown.thaumaturge.mixin;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.item.focus.FocusItem;
import dev.overgrown.thaumaturge.item.gauntlet.ResonanceGauntletItem;
import dev.overgrown.thaumaturge.item.modifier.ResonanceModifierItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class SlotClickMixin {
    @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
    private void handleSlotClick(int slotIndex, int button, ClickType actionType, Player player, CallbackInfo ci) {
        if (slotIndex < 0 || actionType != ClickType.PICKUP) return;

        AbstractContainerMenu handler = (AbstractContainerMenu) (Object) this;
        Slot slot = handler.getSlot(slotIndex);
        ItemStack cursorStack = handler.getCarried();
        ItemStack slotStack = slot.getItem();

        // Handle modifier application
        if (cursorStack.getItem() instanceof ResonanceModifierItem modifierItem &&
                slotStack.getItem() instanceof FocusItem focusItem) {

            // Convert string to Identifier
            ResourceLocation modifierId = Thaumaturge.identifier(modifierItem.getModifierType());

            focusItem.setModifier(slotStack, modifierId);
            cursorStack.shrink(1);
            ci.cancel();
            return; // Important to return after handling
        }

        // Handle focus insertion into gauntlet - BOTH DIRECTIONS
        ResonanceGauntletItem gauntletItem = null;
        ItemStack gauntletStack = null;
        ItemStack focusStack = null;

        if (cursorStack.getItem() instanceof ResonanceGauntletItem) {
            gauntletItem = (ResonanceGauntletItem) cursorStack.getItem();
            gauntletStack = cursorStack;
            focusStack = slotStack;
        } else if (slotStack.getItem() instanceof ResonanceGauntletItem) {
            gauntletItem = (ResonanceGauntletItem) slotStack.getItem();
            gauntletStack = slotStack;
            focusStack = cursorStack;
        }

        // Check if we have valid stacks to work with
        if (gauntletItem != null && focusStack.getItem() instanceof FocusItem) {
            if (gauntletItem.addFocus(gauntletStack, focusStack)) {
                if (cursorStack.getItem() instanceof FocusItem) {
                    cursorStack.shrink(1);
                } else {
                    slot.setByPlayer(ItemStack.EMPTY);
                }
                ci.cancel();
            }
        }
    }
}