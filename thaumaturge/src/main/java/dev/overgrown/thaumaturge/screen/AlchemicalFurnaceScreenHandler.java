package dev.overgrown.thaumaturge.screen;

import dev.overgrown.aspectslib.aspects.api.AspectsAPI;
import dev.overgrown.thaumaturge.block.alchemical_furnace.AlchemicalFurnaceBlockEntity;
import dev.overgrown.thaumaturge.registry.ModItems;
import dev.overgrown.thaumaturge.registry.ModScreens;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AlchemicalFurnaceScreenHandler extends AbstractContainerMenu {

    private static class FuelSlot extends Slot {
        public FuelSlot(Container inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }
        @Override
        public boolean mayPlace(ItemStack stack) {
            Integer fuel = FuelRegistry.INSTANCE.get(stack.getItem());
            return fuel != null && super.mayPlace(stack);
        }
    }

    private static class OutputSlot extends Slot {

        public OutputSlot(Container inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    private static class InputSLot extends Slot {

        public InputSLot(Container inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            boolean hasAspects = !AspectsAPI.getItemAspectData(stack.getItem()).isEmpty() || stack.getItem().equals(ModItems.ALCHEMICAL_SLUDGE_BOTTLE);
            return hasAspects && super.mayPlace(stack);
        }
    }

    private final Container inventory;
    private final ContainerData propertyDelegate;
    private final Slot inputSlot;
    private final Slot fuelSlot;


    // Server Constructor
    public AlchemicalFurnaceScreenHandler (int syncId, Inventory playerInventory, Container inventory, ContainerData delegate) {
        super(ModScreens.ALCHEMICAL_FURNACE_SCREEN_HANDLER, syncId);
        checkContainerSize(inventory, 3);
        this.inventory = inventory;
        this.propertyDelegate = delegate;

        inventory.startOpen(playerInventory.player);
        this.addDataSlots(propertyDelegate);

        // XY Cords are those for the container gui image

        // Add Furnace Slots (Index 0-2)
        this.inputSlot = new InputSLot(this.inventory, AlchemicalFurnaceBlockEntity.INPUT_SLOT, 62, 17);
        this.addSlot(inputSlot);
        this.fuelSlot = new FuelSlot(this.inventory, AlchemicalFurnaceBlockEntity.FUEL_SLOT, 62, 53);
        this.addSlot(fuelSlot);
        this.addSlot(new OutputSlot(this.inventory, AlchemicalFurnaceBlockEntity.OUTPUT_SLOT, 98, 53));

        // Inventory (Index 3-26)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        // Hotbar (Index 27-36)
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    // Client Constructor
    public AlchemicalFurnaceScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(3), new SimpleContainerData(5));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot sourceSlot = this.slots.get(slot);
        if (sourceSlot.hasItem()) {
            ItemStack oldStack = sourceSlot.getItem();
            ItemStack oldStackCopy = oldStack.copy();

            // Case: Shifting items back to player inventory
            if (sourceSlot.container == this.inventory) {
                // Try to insert the stack into the player inventory
                if(!this.moveItemStackTo(oldStack, 3, 39, true)) {
                    return ItemStack.EMPTY; // All Items Inserted, direct return
                }
                sourceSlot.onQuickCraft(oldStack, oldStackCopy);
            }
            // Case: Shifting Items into the furnace inventory
            else {
                if (this.inputSlot.mayPlace(oldStack)) {
                    this.inputSlot.safeInsert(oldStack);
                }
                if(this.fuelSlot.mayPlace(oldStack)) {
                    this.fuelSlot.safeInsert(oldStack);
                }

            }

            if (oldStack.isEmpty()) {
                sourceSlot.setByPlayer(ItemStack.EMPTY);
            } else {
                sourceSlot.setChanged();
            }
        }

        return newStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    public int getFuelBurnTime() {
        return propertyDelegate.get(0);
    }

    public int getItemBurnTime() {
        return propertyDelegate.get(1);
    }

    public int getItemMaxBurnTime() {
        return propertyDelegate.get(2);
    }

    public int getTotalAspectLevel() {
        return propertyDelegate.get(3);
    }

    public int getFuelMaxBurnTime() {
        return propertyDelegate.get(4);
    }
}
