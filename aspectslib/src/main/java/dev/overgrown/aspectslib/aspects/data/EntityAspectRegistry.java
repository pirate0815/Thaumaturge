package dev.overgrown.aspectslib.aspects.data;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

public class EntityAspectRegistry {
    private static final Map<ResourceLocation, AspectData> ID_TO_ASPECT = new HashMap<>();

    public static void register(ResourceLocation entityId, AspectData data) {
        ID_TO_ASPECT.put(entityId, data);
    }

    public static AspectData get(ResourceLocation entityId) {
        return ID_TO_ASPECT.getOrDefault(entityId, AspectData.DEFAULT);
    }

    public static void clear() {
        ID_TO_ASPECT.clear();
    }
}