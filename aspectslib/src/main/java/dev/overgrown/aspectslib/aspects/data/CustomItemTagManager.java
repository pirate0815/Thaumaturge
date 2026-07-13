package dev.overgrown.aspectslib.aspects.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.overgrown.aspectslib.AspectsLib;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * This class populates the ItemAspectRegistry, with default integer values for different aspects and loads item-aspect associations from datapacks.
 * <p>
 * Responsibilities:
 * <ol type="1">
 * <li>Loads item tags from data/aspectslib/tags/items</li>
 * <li>Populates ItemAspectRegistry</li>
 * </ol>
 * </p>
 * Dependencies: Runs after AspectManager
 */
public class CustomItemTagManager extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {

    private static final Gson GSON = new Gson();

    /**
     * Instantiate the CustomItemTagManager
     */
    public CustomItemTagManager() {
        super(GSON, "tags/items");
    }

    /**
     *  This method will look into the aspectslib:aspects items tag, and look for any objects that match the aspect
     *  json object, adding the correct data to the ItemAspectRegistry.
     */
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        ItemAspectRegistry.reset();

        if (ModRegistries.ASPECTS.isEmpty()) {
            AspectsLib.LOGGER.warn("Aspects map is empty, aspects may not be loaded yet");
            return;
        }

        AspectsLib.LOGGER.info("Processing {} items tag files", prepared.size());
        prepared.forEach((identifier, jsonElement) -> {
            AspectsLib.LOGGER.debug("Processing items tag: {}", identifier);
            if (identifier.equals(AspectsLib.identifier("aspects"))) {
                AspectsLib.LOGGER.info("Found aspects tag file, processing...");
                if (jsonElement instanceof JsonObject jsonObject) {
                    if (GsonHelper.isBooleanValue(jsonObject, "replace") && GsonHelper.getAsBoolean(jsonObject, "replace")) {
                        ItemAspectRegistry.reset();
                    }
                    if (GsonHelper.isArrayNode(jsonObject, "values")) {
                        JsonArray values = GsonHelper.getAsJsonArray(jsonObject, "values");
                        AspectsLib.LOGGER.info("Processing {} aspect entries", values.size());
                        for (JsonElement value : values) {
                            if (value instanceof JsonObject jsonItemObject) {
                                DataResult<ExtraCodecs.TagOrElementLocation> id = ExtraCodecs.TAG_OR_ELEMENT_ID.parse(JsonOps.INSTANCE, jsonItemObject.get("id"));
                                if(id.result().isPresent()) {
                                    ExtraCodecs.TagOrElementLocation tagEntry = id.result().get();
                                    ResourceLocation itemId = tagEntry.id();
                                    AspectsLib.LOGGER.debug("Processing entry: {} (tag: {})", itemId, tagEntry.tag());

                                    
                                    if (jsonItemObject.has("aspects")) {
                                        Object2IntOpenHashMap<ResourceLocation> aspectAmount = new Object2IntOpenHashMap<>();
                                        JsonObject jsonAspectObject = jsonItemObject.getAsJsonObject("aspects");
                                        for (String aspectID : jsonAspectObject.asMap().keySet()) {
                                            ResourceLocation aspectIdentifier = new ResourceLocation(aspectID);
                                            if (ModRegistries.ASPECTS.containsKey(aspectIdentifier)) {
                                                int amount = GsonHelper.getAsInt(jsonAspectObject, aspectID);
                                                aspectAmount.put(aspectIdentifier, amount);
                                                AspectsLib.LOGGER.debug("Added aspect {} with amount {} to items {}", aspectID, amount, itemId);
                                            } else {
                                                AspectsLib.LOGGER.warn("Could not find aspect: {}", aspectID);
                                            }
                                        }
                                        
                                        if (!aspectAmount.isEmpty()) {
                                            ItemAspectRegistry.register(itemId, new AspectData(aspectAmount));
                                            AspectsLib.LOGGER.debug("Registered {} aspects for items: {}", aspectAmount.size(), itemId);
                                        }
                                    }
                                } else {
                                    AspectsLib.LOGGER.warn("Failed to parse items ID from: {}", jsonItemObject.get("id"));
                                }
                            }
                        }
                    }
                } else {
                    AspectsLib.LOGGER.warn("aspects.json is not a valid JSON object");
                }
            }
        });
        AspectsLib.LOGGER.info("Finished loading aspects from items tags. Registry contains {} items aspects.", ItemAspectRegistry.size());
    }

    @Override
    public ResourceLocation getFabricId() {
        return AspectsLib.identifier("item_aspects");
    }

    /**
     *  This method states that this should be run AFTER AspectManager.
     */
    @Override
    public Collection<ResourceLocation> getFabricDependencies() {
        return List.of(AspectsLib.identifier("aspects"));
    }
}