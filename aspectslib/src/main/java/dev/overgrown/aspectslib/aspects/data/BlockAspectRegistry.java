package dev.overgrown.aspectslib.aspects.data;

import java.util.*;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

public class BlockAspectRegistry {

    private static final HashMap<ResourceLocation, AspectData> idToAspect = new HashMap<>();

    public static AspectData register(ResourceLocation id, AspectData aspect) {
        if(idToAspect.containsKey(id)) {
            AspectData existing = idToAspect.get(id);
            existing.addAspect(aspect);
            return aspect;
        }
        idToAspect.put(id, aspect);
        return aspect;
    }

    public static void update(ResourceLocation id, AspectData aspect) {
        if(idToAspect.containsKey(id)) {
            AspectData old = idToAspect.get(id);
            idToAspect.remove(id);
        }
        register(id, aspect);
    }

    protected static void remove(ResourceLocation id) {
        idToAspect.remove(id);
    }

    public static int size() {
        return idToAspect.size();
    }

    public static Stream<ResourceLocation> identifiers() {
        return idToAspect.keySet().stream();
    }

    public static Set<Map.Entry<ResourceLocation, AspectData>> entries() {
        return idToAspect.entrySet();
    }

    public static List<AspectData> values() {
        return idToAspect.values().stream().toList();
    }

    public static AspectData get(ResourceLocation id) {
        AspectData blockData = idToAspect.get(id);
        if (blockData != null) {
            return blockData;
        }
        
        AspectData itemData = ItemAspectRegistry.get(id);
        if (itemData != null && !itemData.isEmpty()) {
            return itemData;
        }
        
        return AspectData.DEFAULT;
    }

    public static ResourceLocation getId(AspectData aspect) {
        Optional<Map.Entry<ResourceLocation, AspectData>> entryOptional = idToAspect.entrySet().stream()
                .filter((aspectEntry) -> Objects.equals(aspectEntry.getValue(), aspect))
                .findFirst();
        if(entryOptional.isPresent()) {
            return entryOptional.get().getKey();
        } else {
            throw new IllegalArgumentException("Could not get identifier from aspect data '" + aspect.toString() + "', as it was not registered!");
        }
    }

    public static boolean contains(ResourceLocation id) {
        return idToAspect.containsKey(id);
    }

    public static void clear() {
        idToAspect.clear();
    }

    public static void reset() {
        clear();
    }
}