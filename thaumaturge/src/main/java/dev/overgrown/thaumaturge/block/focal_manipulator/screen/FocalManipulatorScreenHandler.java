package dev.overgrown.thaumaturge.block.focal_manipulator.screen;

import dev.overgrown.aspectslib.aspects.api.AspectsAPI;
import dev.overgrown.aspectslib.registry.ModItems;
import dev.overgrown.thaumaturge.item.focus.FocusItem;
import dev.overgrown.thaumaturge.registry.ModScreens;
import dev.overgrown.thaumaturge.spell.focal.FocalComponentRegistry;
import dev.overgrown.thaumaturge.spell.focal.SpellNode;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class FocalManipulatorScreenHandler extends AbstractContainerMenu {
    private final Container inventory;

    // Position of the inventory texture within the GUI (relative to GUI top-left)
    public static final int INVENTORY_TEX_X = -65;
    public static final int INVENTORY_TEX_Y = -5;

    private static final int SLOT_SIZE = 18;

    // Client constructor
    public FocalManipulatorScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(1));
    }

    // Server constructor
    public FocalManipulatorScreenHandler(int syncId, Inventory playerInventory, Container inventory) {
        super(ModScreens.FOCAL_MANIPULATOR, syncId);
        checkContainerSize(inventory, 1);
        this.inventory = inventory;
        inventory.startOpen(playerInventory.player);

        // Focus slot (bottom left)
        this.addSlot(new Slot(inventory, 0, 31, 190) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof FocusItem;
            }
        });

        int xStart = -56;

        // Player main inventory (3 rows x 3 cols vertical layout matching texture)
        for (int row = 0; row < 9; ++row) {
            for (int col = 0; col < 3; ++col) {
                this.addSlot(new Slot(playerInventory,
                        col + row * 3 + 9,
                        xStart + col * SLOT_SIZE,
                        62 + row * SLOT_SIZE));
            }
        }
        // Player hotbar (3x3 block above main inventory)
        for (int col = 0; col < 3; ++col) {
            for (int row = 0; row < 3; ++row) {
                this.addSlot(new Slot(playerInventory, col * 3 + row,
                        xStart + col * SLOT_SIZE,
                        5 + row * SLOT_SIZE));
            }
        }
    }

    /** Craft handling (called from C2S packet on server) */
    public void handleCraftRequest(ServerPlayer player, SpellNode tree, String spellName) {
        ItemStack focusStack = inventory.getItem(0);
        if (focusStack.isEmpty() || !(focusStack.getItem() instanceof FocusItem focus)) {
            player.displayClientMessage(Component.translatable("focal.thaumaturge.no_focus"), false);
            return;
        }

        if (tree == null || tree.getChildren().isEmpty()) {
            player.displayClientMessage(Component.translatable("focal.thaumaturge.empty_spell"), false);
            return;
        }

        // Validate complexity against focus tier limit
        String tier = focus.getTier();
        int complexity = tree.computeComplexity();
        int limit = FocalComponentRegistry.getComplexityLimit(tier);
        if (complexity > limit) {
            player.displayClientMessage(Component.translatable("focal.thaumaturge.too_complex",
                    complexity, limit), false);
            return;
        }

        // Check that the player has the required Aspect Shards
        List<ResourceLocation> requiredEffects = tree.collectEffects();
        for (ResourceLocation effectId : requiredEffects) {
            String aspectName = effectId.getPath();
            Item shardItem = ModItems.getAspectShard(aspectName);
            if (shardItem == null) continue; // No shard exists for this aspect
            if (!playerHasItem(player, shardItem)) {
                player.displayClientMessage(Component.translatable("focal.thaumaturge.missing_shard", aspectName), false);
                return;
            }
        }

        // Consume the required Aspect Shards
        for (ResourceLocation effectId : requiredEffects) {
            String aspectName = effectId.getPath();
            Item shardItem = ModItems.getAspectShard(aspectName);
            if (shardItem == null) continue;
            removeOneItem(player, shardItem);
        }

        // Write spell data to the focus item's NBT
        CompoundTag focusNbt = focusStack.getOrCreateTag();
        focusNbt.put("SpellTree", tree.toNbt());
        focusNbt.putString("SpellName", spellName.isEmpty() ? "Unnamed Spell" : spellName);
        focusNbt.putInt("SpellComplexity", complexity);

        // Populate AspectData so the tooltip system and getAspect() work
        for (ResourceLocation effectId : requiredEffects) {
            AspectsAPI.addAspect(focusStack, effectId, 1);
        }

        // Update the stack's custom name to the spell name
        if (!spellName.isEmpty()) {
            focusStack.setHoverName(Component.literal(spellName));
        }

        inventory.setChanged();
        player.displayClientMessage(Component.translatable("focal.thaumaturge.crafted", spellName), false);
    }

    private static boolean playerHasItem(ServerPlayer player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == item && !stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void removeOneItem(ServerPlayer player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == item && !stack.isEmpty()) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
                return;
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        ItemStack originalStack = ItemStack.EMPTY;
        Slot sourceSlot = this.slots.get(slot);
        if (sourceSlot.hasItem()) {
            ItemStack stackInSlot = sourceSlot.getItem();
            originalStack = stackInSlot.copy();

            if (slot == 0) {
                if (!this.moveItemStackTo(stackInSlot, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (stackInSlot.getItem() instanceof FocusItem) {
                    if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (slot < 28) {
                        if (!this.moveItemStackTo(stackInSlot, 28, 37, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (slot < 37) {
                        if (!this.moveItemStackTo(stackInSlot, 1, 28, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            if (stackInSlot.isEmpty()) {
                sourceSlot.setByPlayer(ItemStack.EMPTY);
            } else {
                sourceSlot.setChanged();
            }
            if (stackInSlot.getCount() == originalStack.getCount()) {
                return ItemStack.EMPTY;
            }
            sourceSlot.onTake(player, stackInSlot);
        }
        return originalStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    public Container getInventory() {
        return inventory;
    }
}