package dev.overgrown.aspectslib.resonance;

import net.minecraft.resources.ResourceLocation;

public record Resonance(ResourceLocation aspect1, ResourceLocation aspect2, Type type, double factor) {
    public enum Type {
        AMPLIFYING,
        OPPOSING
    }

    public boolean matches(ResourceLocation a1, ResourceLocation a2) {
        return (aspect1.equals(a1) && aspect2.equals(a2)) ||
                (aspect1.equals(a2) && aspect2.equals(a1));
    }
}