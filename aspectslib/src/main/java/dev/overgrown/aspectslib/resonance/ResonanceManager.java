package dev.overgrown.aspectslib.resonance;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.overgrown.aspectslib.AspectsLib;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.*;

public class ResonanceManager extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {
    public static final Map<ResourceLocation, List<Resonance>> RESONANCE_MAP = new HashMap<>();
    private static final Gson GSON = new Gson();
    private static final Codec<Resonance> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("aspect1").forGetter(Resonance::aspect1),
                    ResourceLocation.CODEC.fieldOf("aspect2").forGetter(Resonance::aspect2),
                    Codec.STRING.fieldOf("type").xmap(
                            s -> Resonance.Type.valueOf(s.toUpperCase()),
                            type -> type.name().toLowerCase()
                    ).forGetter(Resonance::type),
                    Codec.DOUBLE.optionalFieldOf("factor", 1.5).forGetter(Resonance::factor)
            ).apply(instance, Resonance::new)
    );

    public ResonanceManager() {
        super(GSON, "resonance");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        RESONANCE_MAP.clear();

        AspectsLib.LOGGER.info("Found {} resonance files", prepared.size());

        prepared.forEach((id, json) -> {
            AspectsLib.LOGGER.info("Processing resonance file: {}", id);

            CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(error -> AspectsLib.LOGGER.error("Failed to parse resonance file {}: {}", id, error))
                    .ifPresent(resonance -> {
                        AspectsLib.LOGGER.info("Loaded resonance: {} <-> {} ({})",
                                resonance.aspect1(), resonance.aspect2(), resonance.type());

                        RESONANCE_MAP.computeIfAbsent(resonance.aspect1(), k -> new ArrayList<>()).add(resonance);
                        RESONANCE_MAP.computeIfAbsent(resonance.aspect2(), k -> new ArrayList<>()).add(resonance);
                    });
        });

        AspectsLib.LOGGER.info("Loaded resonance relationships for {} aspects", RESONANCE_MAP.size());
    }

    @Override
    public ResourceLocation getFabricId() {
        return AspectsLib.identifier("resonance");
    }

    @Override
    public Collection<ResourceLocation> getFabricDependencies() {
        return List.of(AspectsLib.identifier("aspects"));
    }
}