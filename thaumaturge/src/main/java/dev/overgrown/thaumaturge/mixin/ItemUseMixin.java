package dev.overgrown.thaumaturge.mixin;

import dev.overgrown.thaumaturge.item.focus.FocusItem;
import dev.overgrown.thaumaturge.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemUseMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    public void onUse(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack stack = user.getItemInHand(hand);
        if (stack.getItem() instanceof FocusItem focus && user.isShiftKeyDown()) {
            ResourceLocation modifierId = focus.getModifier(stack);

            // Check if the focus has a modifier and it's not the default one
            if (!modifierId.equals(FocusItem.getDefaultModifier())) {
                String modifierType = modifierId.getPath();
                Item modifierItem = ModItems.getModifierItem(modifierType);

                if (modifierItem != null) {
                    // Create the modifier item stack
                    ItemStack modifierStack = new ItemStack(modifierItem);

                    // Remove the modifier from the focus
                    focus.setModifier(stack, FocusItem.getDefaultModifier());

                    // Give the modifier back to the player
                    if (!user.addItem(modifierStack)) {
                        user.drop(modifierStack, false);
                    }

                    cir.setReturnValue(InteractionResultHolder.sidedSuccess(stack, world.isClientSide()));
                }
            }
        }
    }
}