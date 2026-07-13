package dev.overgrown.aspectslib.aspects.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.overgrown.aspectslib.AspectsLib;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.biome.Biome;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class UniversalAspectManager extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {

    private static final Gson GSON = new Gson();

    public UniversalAspectManager() {
        super(GSON, "aspect_assignments");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        ItemAspectRegistry.clear();
        BlockAspectRegistry.clear();
        EntityAspectRegistry.clear();
        BiomeAspectRegistry.clear();

        if (ModRegistries.ASPECTS.isEmpty()) {
            AspectsLib.LOGGER.warn("Aspects map is empty, aspects may not be loaded yet");
            return;
        }

        AspectsLib.LOGGER.info("Processing {} aspect assignment files", prepared.size());
        
        for (Map.Entry<ResourceLocation, JsonElement> entry : prepared.entrySet()) {
            ResourceLocation fileId = entry.getKey();
            JsonElement jsonElement = entry.getValue();
            
            AspectsLib.LOGGER.debug("Processing aspect assignment file: {}", fileId);
            
            if (jsonElement instanceof JsonArray jsonArray) {
                for (JsonElement element : jsonArray) {
                    if (element instanceof JsonObject assignment) {
                        processAssignment(assignment);
                    }
                }
            } else {
                AspectsLib.LOGGER.warn("Aspect assignment file {} is not a JSON array", fileId);
            }
        }
        
        AspectsLib.LOGGER.info("Finished loading universal aspect assignments");
    }

    private void processAssignment(JsonObject assignment) {
        if (!assignment.has("aspects")) {
            AspectsLib.LOGGER.warn("Assignment missing 'aspects' field");
            return;
        }

        Object2IntOpenHashMap<ResourceLocation> aspects = parseAspects(assignment.getAsJsonObject("aspects"));
        if (aspects.isEmpty()) {
            return;
        }

        AspectData aspectData = new AspectData(aspects);

        if (assignment.has("item")) {
            String itemId = GsonHelper.getAsString(assignment, "item");
            ResourceLocation id = new ResourceLocation(itemId);
            ItemAspectRegistry.register(id, aspectData);
        } else if (assignment.has("item_tag")) {
            String tagId = GsonHelper.getAsString(assignment, "item_tag");
            if (tagId.startsWith("#")) {
                tagId = tagId.substring(1);
            }
            ResourceLocation tagIdentifier = new ResourceLocation(tagId);
            
            // Register the tag for lazy resolution
            ItemAspectRegistry.registerTag(tagIdentifier, aspectData);
        } else if (assignment.has("block")) {
            String blockId = GsonHelper.getAsString(assignment, "block");
            BlockAspectRegistry.register(new ResourceLocation(blockId), aspectData);
        } else if (assignment.has("block_tag")) {
            String tagId = GsonHelper.getAsString(assignment, "block_tag");
            if (tagId.startsWith("#")) {
                tagId = tagId.substring(1);
            }
            BlockAspectRegistry.register(new ResourceLocation(tagId), aspectData);
        } else if (assignment.has("entity")) {
            String entityId = GsonHelper.getAsString(assignment, "entity");
            EntityAspectRegistry.register(new ResourceLocation(entityId), aspectData);
        } else if (assignment.has("entity_tag")) {
            String tagId = GsonHelper.getAsString(assignment, "entity_tag");
            if (tagId.startsWith("#")) {
                tagId = tagId.substring(1);
            }
            EntityAspectRegistry.register(new ResourceLocation(tagId), aspectData);
        } else if (assignment.has("biome")) {
            String biomeId = GsonHelper.getAsString(assignment, "biome");
            ResourceLocation id = new ResourceLocation(biomeId);
            ResourceKey<Biome> biomeKey = ResourceKey.create(Registries.BIOME, id);
            BiomeAspectRegistry.register(biomeKey, aspectData);
        } else if (assignment.has("biome_tag")) {
            String tagId = GsonHelper.getAsString(assignment, "biome_tag");
            if (tagId.startsWith("#")) {
                tagId = tagId.substring(1);
            }
            BiomeAspectRegistry.register(new ResourceLocation(tagId), aspectData);
        } else {
            AspectsLib.LOGGER.warn("Assignment has no valid target (item, item_tag, block, block_tag, entity, entity_tag, biome, biome_tag)");
        }
    }

    private Object2IntOpenHashMap<ResourceLocation> parseAspects(JsonObject aspectsJson) {
        Object2IntOpenHashMap<ResourceLocation> aspects = new Object2IntOpenHashMap<>();
        
        for (Map.Entry<String, JsonElement> entry : aspectsJson.asMap().entrySet()) {
            String aspectId = entry.getKey();
            JsonElement valueElement = entry.getValue();
            
            if (valueElement.isJsonPrimitive() && valueElement.getAsJsonPrimitive().isNumber()) {
                ResourceLocation aspectIdentifier = new ResourceLocation(aspectId);
                if (ModRegistries.ASPECTS.containsKey(aspectIdentifier)) {
                    int amount = valueElement.getAsInt();
                    aspects.put(aspectIdentifier, amount);
                    AspectsLib.LOGGER.debug("Added aspect {} with amount {}", aspectId, amount);
                } else {
                    AspectsLib.LOGGER.warn("Unknown aspect: {}", aspectId);
                }
            } else {
                AspectsLib.LOGGER.warn("Invalid aspect amount for {}: {}", aspectId, valueElement);
            }
        }
        
        return aspects;
    }

    @Override
    public ResourceLocation getFabricId() {
        return AspectsLib.identifier("universal_aspects");
    }

    @Override
    public Collection<ResourceLocation> getFabricDependencies() {
        return List.of(AspectsLib.identifier("aspects"));
    }
}