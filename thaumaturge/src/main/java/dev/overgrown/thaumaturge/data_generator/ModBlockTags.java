package dev.overgrown.thaumaturge.data_generator;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.concurrent.CompletableFuture;

public class ModBlockTags extends FabricTagProvider.BlockTagProvider {

    public static final TagKey<Block> BLOOK_TOOL_PICKAXE = TagKey.create(Registries.BLOCK, ResourceLocation.tryBuild("minecraft", "mineable/pickaxe"));
    public static final TagKey<Block> BLOOK_TOOL_SHOVEL = TagKey.create(Registries.BLOCK, ResourceLocation.tryBuild("minecraft", "mineable/shovel"));
    public static final TagKey<Block> RUBICO_ROCK_REPLACABLE = TagKey.create(Registries.BLOCK, Thaumaturge.identifier("rubibo_rock_replacable"));
    public static final TagKey<Block> RUBICO_SAND_REPLACABLE = TagKey.create(Registries.BLOCK, Thaumaturge.identifier("rubico_sand_replacable"));

    public ModBlockTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        tag(BLOOK_TOOL_PICKAXE)
                .add(ModBlocks.FAUCET.builtInRegistryHolder().key())
                .add(ModBlocks.JAR.builtInRegistryHolder().key())
                .add(ModBlocks.VESSEL.builtInRegistryHolder().key())
                .add(ModBlocks.ALCHEMICAL_FURNACE.builtInRegistryHolder().key())
                .add(ModBlocks.AER_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.AQUA_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.IGNIS_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.TERRA_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.ORDO_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.PERDITIO_CLUSTER.builtInRegistryHolder().key())
                .add(ModBlocks.RUBICO_ROCK.builtInRegistryHolder().key());

        tag(BLOOK_TOOL_SHOVEL)
                .add(ModBlocks.RUBICO_SAND.builtInRegistryHolder().key());

        tag(RUBICO_ROCK_REPLACABLE)
                .add(Blocks.STONE.builtInRegistryHolder().key())
                .add(Blocks.COBBLESTONE.builtInRegistryHolder().key())
                .add(Blocks.DIORITE.builtInRegistryHolder().key())
                .add(Blocks.GRANITE.builtInRegistryHolder().key())
                .add(Blocks.SANDSTONE.builtInRegistryHolder().key())
                .add(Blocks.RED_SANDSTONE.builtInRegistryHolder().key())
                .add(Blocks.DEEPSLATE.builtInRegistryHolder().key())
                .add(Blocks.COBBLED_DEEPSLATE.builtInRegistryHolder().key())
                .add(Blocks.NETHERRACK.builtInRegistryHolder().key())
                .add(Blocks.END_STONE.builtInRegistryHolder().key());

        tag(RUBICO_SAND_REPLACABLE)
                .add(Blocks.SAND.builtInRegistryHolder().key())
                .add(Blocks.RED_SAND.builtInRegistryHolder().key())
                .add(Blocks.DIRT.builtInRegistryHolder().key())
                .add(Blocks.DIRT_PATH.builtInRegistryHolder().key())
                .add(Blocks.COARSE_DIRT.builtInRegistryHolder().key())
                .add(Blocks.FARMLAND.builtInRegistryHolder().key())
                .add(Blocks.GRASS_BLOCK.builtInRegistryHolder().key())
                .add(Blocks.GRAVEL.builtInRegistryHolder().key())
                .add(Blocks.CLAY.builtInRegistryHolder().key());
    }
}
