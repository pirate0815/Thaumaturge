package dev.overgrown.thaumaturge.item.apophenia;

import dev.overgrown.thaumaturge.integration.modonomicon.ModonomiconIntegration;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ApopheniaItem extends Item {
    private static final String OPEN_KEY = "Open";
    private static final ResourceLocation THAUMATURGE_BOOK_ID = new ResourceLocation("thaumaturge", "apophenia");

    // Track if we're waiting for GUI to close
    private static boolean waitingForGuiClose = false;
    private static ItemStack lastOpenedStack = null;

    public ApopheniaItem() {
        super(new FabricItemSettings().stacksTo(1));

        // Register client tick event to check for GUI close
        if (ModonomiconIntegration.isModonomiconLoaded()) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                onClientTick(client);
            });
        }
    }

    private void onClientTick(Minecraft client) {
        if (waitingForGuiClose && lastOpenedStack != null) {
            // Check if the Modonomicon GUI is no longer open
            if (client.screen == null) {
                // GUI was closed, update the item state
                setBookOpenState(lastOpenedStack, false);
                waitingForGuiClose = false;
                lastOpenedStack = null;
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (world.isClientSide()) {
            // Try to open Modonomicon book first
            if (ModonomiconIntegration.isModonomiconLoaded()) {
                if (ModonomiconIntegration.openBook(THAUMATURGE_BOOK_ID)) {
                    ModonomiconIntegration.setBookOpenState(stack, true);
                    user.getCooldowns().addCooldown(this, 5);

                    // Start tracking for GUI close
                    waitingForGuiClose = true;
                    lastOpenedStack = stack;

                    return InteractionResultHolder.success(stack);
                }
            }

            // Fallback to original behavior if Modonomicon is not installed or failed to open
            toggleState(stack);
            user.getCooldowns().addCooldown(this, 5);
        }

        return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
    }

    private void toggleState(ItemStack stack) {
        CompoundTag nbt = stack.getOrCreateTag();
        boolean isOpen = nbt.getBoolean(OPEN_KEY);
        nbt.putBoolean(OPEN_KEY, !isOpen);
    }

    private void setBookOpenState(ItemStack stack, boolean open) {
        if (ModonomiconIntegration.isModonomiconLoaded()) {
            ModonomiconIntegration.setBookOpenState(stack, open);
        } else {
            CompoundTag nbt = stack.getOrCreateTag();
            nbt.putBoolean(OPEN_KEY, open);
        }
    }

    public static boolean isOpen(ItemStack stack) {
        // Check Modonomicon open state first
        if (ModonomiconIntegration.isModonomiconLoaded() && ModonomiconIntegration.isBookOpen(stack)) {
            return true;
        }

        // Fallback to original NBT check
        if (!stack.hasTag()) return false;
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.getBoolean(OPEN_KEY);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);

        if (ModonomiconIntegration.isModonomiconLoaded()) {
            tooltip.add(Component.translatable("item.thaumaturge.apophenia.tooltip.modonomicon"));
        } else {
            if (isOpen(stack)) {
                tooltip.add(Component.translatable("item.thaumaturge.apophenia.tooltip.open"));
            } else {
                tooltip.add(Component.translatable("item.thaumaturge.apophenia.tooltip.closed"));
            }
        }
    }

    // Method to handle when the book is closed (called from screen close event if needed)
    public static void onBookClosed(ItemStack stack) {
        if (ModonomiconIntegration.isModonomiconLoaded()) {
            ModonomiconIntegration.setBookOpenState(stack, false);
        } else {
            // Reset to closed state for original behavior
            CompoundTag nbt = stack.getOrCreateTag();
            nbt.putBoolean(OPEN_KEY, false);
        }
    }
}