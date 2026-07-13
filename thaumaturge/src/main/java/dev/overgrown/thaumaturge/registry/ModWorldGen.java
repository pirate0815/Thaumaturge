package dev.overgrown.thaumaturge.registry;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.worldgen.AspectClusterFeature;
import dev.overgrown.thaumaturge.worldgen.AspectClusterFeatureConfig;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ModWorldGen {

    // Custom feature type
    public static final Feature<AspectClusterFeatureConfig> ASPECT_CLUSTER_FEATURE =
            Registry.register(BuiltInRegistries.FEATURE, Thaumaturge.identifier("aspect_cluster"),
                    new AspectClusterFeature(AspectClusterFeatureConfig.CODEC));

    // Placed feature keys (reference JSON files in data/thaumaturge/worldgen/placed_feature/)
    private static final ResourceKey<PlacedFeature> IGNIS_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("ignis_cluster"));
    private static final ResourceKey<PlacedFeature> IGNIS_CLUSTER_NETHER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("ignis_cluster_nether"));
    private static final ResourceKey<PlacedFeature> AER_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("aer_cluster"));
    private static final ResourceKey<PlacedFeature> AQUA_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("aqua_cluster"));
    private static final ResourceKey<PlacedFeature> TERRA_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("terra_cluster"));
    private static final ResourceKey<PlacedFeature> ORDO_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("ordo_cluster"));
    private static final ResourceKey<PlacedFeature> PERDITIO_CLUSTER =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("perditio_cluster"));
    private static final ResourceKey<PlacedFeature> PERDITIO_CLUSTER_END =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumaturge.identifier("perditio_cluster_end"));

    public static void initialize() {
        // Ignis - Overworld: near lava level
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                IGNIS_CLUSTER
        );

        // Ignis - Nether: all nether biomes
        BiomeModifications.addFeature(
                BiomeSelectors.foundInTheNether(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                IGNIS_CLUSTER_NETHER
        );

        // Aer - Mountain biomes at high Y
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                AER_CLUSTER
        );

        // Aqua - Ocean biomes (all ocean types)
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_OCEAN)
                        .or(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN)),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                AQUA_CLUSTER
        );

        // Terra - Jungle biomes and Dripstone Caves
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE)
                        .or(BiomeSelectors.includeByKey(Biomes.DRIPSTONE_CAVES)),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                TERRA_CLUSTER
        );

        // Ordo - All overworld caves (rare)
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                ORDO_CLUSTER
        );

        // Perditio - Badlands and Mushroom Fields
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_BADLANDS)
                        .or(BiomeSelectors.includeByKey(Biomes.MUSHROOM_FIELDS)),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                PERDITIO_CLUSTER
        );

        // Perditio - End Islands
        BiomeModifications.addFeature(
                BiomeSelectors.foundInTheEnd(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                PERDITIO_CLUSTER_END
        );
    }
}
