package dev.overgrown.thaumaturge.item.gauntlet;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.level.Level;

/**
 * Basic Casting Gauntlet: 1 focus slot, combo R-L-L.
 * Supports dyeable color (leather-like appearance).
 */
public class BasicCastingGauntletItem extends ResonanceGauntletItem implements DyeableLeatherItem {

    public BasicCastingGauntletItem(Properties settings) {
        super(settings);
    }

    @Override
    public int getFocusSlots() {
        return 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world,
                              List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);
        if (world != null) {
            ArmorTrim.getTrim(world.registryAccess(), stack)
                    .ifPresent(trim -> ArmorTrim.appendUpgradeHoverText(stack, world.registryAccess(), tooltip));
        }
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundTag nbt = stack.getTagElement("display");
        return (nbt != null && nbt.contains("color", Tag.TAG_ANY_NUMERIC))
                ? nbt.getInt("color")
                : 0xA06540;
    }
}