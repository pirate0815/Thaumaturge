package dev.overgrown.thaumaturge.data_generator;

import dev.overgrown.thaumaturge.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;

public class ModBlockLootTables extends FabricBlockLootTableProvider {



    public ModBlockLootTables(FabricDataOutput dataOutput) {
        super(dataOutput);
    }

    @Override
    public void generate() {
        dropSelf(ModBlocks.FAUCET);
        dropSelf(ModBlocks.JAR);
        dropSelf(ModBlocks.VESSEL);
        dropSelf(ModBlocks.ALCHEMICAL_FURNACE);

        // Aspect Clusters
        dropSelf(ModBlocks.AER_CLUSTER);
        dropSelf(ModBlocks.AQUA_CLUSTER);
        dropSelf(ModBlocks.IGNIS_CLUSTER);
        dropSelf(ModBlocks.TERRA_CLUSTER);
        dropSelf(ModBlocks.ORDO_CLUSTER);
        dropSelf(ModBlocks.PERDITIO_CLUSTER);
    }
}
