package dev.overgrown.aspectslib.aspects.data;

import java.util.*;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public class BiomeAspectRegistry {

    private static final HashMap<ResourceKey<Biome>, AspectData> keyToAspect = new HashMap<>();
    private static final HashMap<ResourceLocation, AspectData> idToAspect = new HashMap<>();

    public static AspectData register(ResourceKey<Biome> key, AspectData aspect) {
        if(keyToAspect.containsKey(key)) {
            AspectData existing = keyToAspect.get(key);
            AspectData combined = existing.addAspect(aspect);
            keyToAspect.put(key, combined);
            return combined;
        }
        keyToAspect.put(key, aspect);
        return aspect;
    }

    public static AspectData register(ResourceLocation id, AspectData aspect) {
        if(idToAspect.containsKey(id)) {
            AspectData existing = idToAspect.get(id);
            AspectData combined = existing.addAspect(aspect);
            idToAspect.put(id, combined);
            return combined;
        }
        idToAspect.put(id, aspect);
        return aspect;
    }

    public static void update(ResourceKey<Biome> key, AspectData aspect) {
        keyToAspect.put(key, aspect);
    }

    public static void update(ResourceLocation id, AspectData aspect) {
        idToAspect.put(id, aspect);
    }

    protected static void remove(ResourceKey<Biome> key) {
        keyToAspect.remove(key);
    }

    protected static void remove(ResourceLocation id) {
        idToAspect.remove(id);
    }

    public static int size() {
        return keyToAspect.size() + idToAspect.size();
    }

    public static Stream<ResourceKey<Biome>> biomeKeys() {
        return keyToAspect.keySet().stream();
    }

    public static Stream<ResourceLocation> identifiers() {
        return idToAspect.keySet().stream();
    }

    public static Set<Map.Entry<ResourceKey<Biome>, AspectData>> biomeEntries() {
        return keyToAspect.entrySet();
    }

    public static Set<Map.Entry<ResourceLocation, AspectData>> entries() {
        return idToAspect.entrySet();
    }

    public static List<AspectData> values() {
        List<AspectData> combined = new ArrayList<>();
        combined.addAll(keyToAspect.values());
        combined.addAll(idToAspect.values());
        return combined;
    }

    public static AspectData get(ResourceKey<Biome> key) {
        // First check direct key mappings
        AspectData keyData = keyToAspect.get(key);
        if (keyData != null && !keyData.isEmpty()) {
            return keyData;
        }

        // Then check identifier mappings
        ResourceLocation biomeId = key.location();
        AspectData idData = idToAspect.get(biomeId);
        if (idData != null && !idData.isEmpty()) {
            return idData;
        }

        return AspectData.DEFAULT;
    }


    public static AspectData get(ResourceLocation id) {
        AspectData data = idToAspect.get(id);
        if (data != null && !data.isEmpty()) {
            return data;
        }

        // Also check if there's a key mapping for this identifier
        for (Map.Entry<ResourceKey<Biome>, AspectData> entry : keyToAspect.entrySet()) {
            if (entry.getKey().location().equals(id)) {
                return entry.getValue();
            }
        }

        return AspectData.DEFAULT;
    }

    public static ResourceKey<Biome> getKey(AspectData aspect) {
        Optional<Map.Entry<ResourceKey<Biome>, AspectData>> entryOptional = keyToAspect.entrySet().stream()
                .filter((aspectEntry) -> Objects.equals(aspectEntry.getValue(), aspect))
                .findFirst();
        if(entryOptional.isPresent()) {
            return entryOptional.get().getKey();
        } else {
            throw new IllegalArgumentException("Could not get registry key from aspect data '" + aspect.toString() + "', as it was not registered!");
        }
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

    public static boolean contains(ResourceKey<Biome> key) {
        return keyToAspect.containsKey(key) || idToAspect.containsKey(key.location());
    }

    public static boolean contains(ResourceLocation id) {
        return idToAspect.containsKey(id);
    }

    public static void clear() {
        keyToAspect.clear();
        idToAspect.clear();
    }

    public static void reset() {
        clear();
    }
}