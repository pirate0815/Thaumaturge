package dev.overgrown.thaumaturge.block.vessel;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.overgrown.thaumaturge.Thaumaturge;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AspectReactionPrimitiveManager extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {

    private static final Gson GSON = new Gson();
    private static final List<AspectReactionPrimitive> PRIMITIVE_LIST = new ArrayList<>();

    public AspectReactionPrimitiveManager() {
        super(GSON, "aspect_reaction_primitive");
    }

    @Override
    public ResourceLocation getFabricId() {
        return Thaumaturge.identifier("aspect_reaction_primitive");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        PRIMITIVE_LIST.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : prepared.entrySet()) {
            ResourceLocation id = entry.getKey();
            JsonElement json = entry.getValue();

            AspectReactionPrimitive.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> Thaumaturge.LOGGER.error("Failed to parse {}: {}", id, error))
                    .ifPresent(PRIMITIVE_LIST::add);
        }

        Thaumaturge.LOGGER.info("Loaded {} Aspect Reaction Primitives", PRIMITIVE_LIST.size());
        Thaumaturge.LOGGER.info(PRIMITIVE_LIST.toString());
    }

    public static List<AspectReactionPrimitive> getPrimitiveList() {
        return Collections.unmodifiableList(PRIMITIVE_LIST);
    }
}
