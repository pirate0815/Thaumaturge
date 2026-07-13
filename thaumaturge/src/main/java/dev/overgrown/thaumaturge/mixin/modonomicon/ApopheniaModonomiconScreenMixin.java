package dev.overgrown.thaumaturge.mixin.modonomicon;

import dev.overgrown.thaumaturge.item.apophenia.ApopheniaItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ApopheniaModonomiconScreenMixin {

    @Inject(method = "onClose", at = @At("HEAD"))
    private void onScreenClose(CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        Minecraft client = Minecraft.getInstance();

        // Check if this screen is a Modonomicon book screen
        if (self.getClass().getName().startsWith("com.klikli_dev.modonomicon.client.gui.book")) {
            // Update any Apophenia items that might be open
            if (client.player != null) {
                for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack stack = client.player.getItemInHand(hand);
                    if (stack.getItem() instanceof ApopheniaItem) {
                        ApopheniaItem.onBookClosed(stack);
                    }
                }
            }
        }
    }
}