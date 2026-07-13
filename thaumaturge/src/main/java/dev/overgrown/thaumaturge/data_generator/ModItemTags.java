package dev.overgrown.thaumaturge.data_generator;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import java.util.concurrent.CompletableFuture;

public class ModItemTags extends FabricTagProvider.ItemTagProvider {

    public static final TagKey<Item> VESSEL_NO_SLUDGE = TagKey.create(Registries.ITEM, Thaumaturge.identifier("vessel_no_sludge"));

    public ModItemTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider arg) {
        tag(VESSEL_NO_SLUDGE)
                .addOptional(AspectsLib.identifier("aer_aspect_shard"))
                .addOptional(AspectsLib.identifier("aqua_aspect_shard"))
                .addOptional(AspectsLib.identifier("ignis_aspect_shard"))
                .addOptional(AspectsLib.identifier("ordo_aspect_shard"))
                .addOptional(AspectsLib.identifier("perditio_aspect_shard"))
                .addOptional(AspectsLib.identifier("terra_aspect_shard"))
                .addOptional(AspectsLib.identifier("gelum_aspect_shard"))
                .addOptional(AspectsLib.identifier("lux_aspect_shard"))
                .addOptional(AspectsLib.identifier("metallum_aspect_shard"))
                .addOptional(AspectsLib.identifier("mortuus_aspect_shard"))
                .addOptional(AspectsLib.identifier("motus_aspect_shard"))
                .addOptional(AspectsLib.identifier("permutatio_aspect_shard"))
                .addOptional(AspectsLib.identifier("potentia_aspect_shard"))
                .addOptional(AspectsLib.identifier("vacuos_aspect_shard"))
                .addOptional(AspectsLib.identifier("victus_aspect_shard"))
                .addOptional(AspectsLib.identifier("vitreus_aspect_shard"))
                .addOptional(AspectsLib.identifier("bestia_aspect_shard"))
                .addOptional(AspectsLib.identifier("exanimis_aspect_shard"))
                .addOptional(AspectsLib.identifier("herba_aspect_shard"))
                .addOptional(AspectsLib.identifier("instrumentum_aspect_shard"))
                .addOptional(AspectsLib.identifier("praecantatio_aspect_shard"))
                .addOptional(AspectsLib.identifier("spiritus_aspect_shard"))
                .addOptional(AspectsLib.identifier("tenebrae_aspect_shard"))
                .addOptional(AspectsLib.identifier("vinculum_aspect_shard"))
                .addOptional(AspectsLib.identifier("volatus_aspect_shard"))
                .addOptional(AspectsLib.identifier("alienis_aspect_shard"))
                .addOptional(AspectsLib.identifier("alkimia_aspect_shard"))
                .addOptional(AspectsLib.identifier("auram_aspect_shard"))
                .addOptional(AspectsLib.identifier("aversio_aspect_shard"))
                .addOptional(AspectsLib.identifier("cognitio_aspect_shard"))
                .addOptional(AspectsLib.identifier("desiderium_aspect_shard"))
                .addOptional(AspectsLib.identifier("fabrico_aspect_shard"))
                .addOptional(AspectsLib.identifier("humanus_aspect_shard"))
                .addOptional(AspectsLib.identifier("machina_aspect_shard"))
                .addOptional(AspectsLib.identifier("praemunio_aspect_shard"))
                .addOptional(AspectsLib.identifier("sensus_aspect_shard"))
                .addOptional(AspectsLib.identifier("vitium_aspect_shard"))
                .addOptional(AspectsLib.identifier("fames_aspect_shard"));

        // Add gauntlet to trimmable armor
        tag(ItemTags.TRIMMABLE_ARMOR)
                .addOptional(Thaumaturge.identifier("basic_casting_gauntlet"));
    }
}