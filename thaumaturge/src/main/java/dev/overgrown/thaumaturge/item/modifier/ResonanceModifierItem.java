package dev.overgrown.thaumaturge.item.modifier;

import net.minecraft.world.item.Item;

public abstract class ResonanceModifierItem extends Item {
    public ResonanceModifierItem(Properties settings) {
        super(settings);
    }

    public abstract String getModifierType();
}