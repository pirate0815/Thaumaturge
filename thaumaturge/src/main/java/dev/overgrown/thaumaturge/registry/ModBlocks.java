package dev.overgrown.thaumaturge.registry;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.block.matrix.MatrixBlock;
import dev.overgrown.thaumaturge.block.pedestal.PedestalBlock;
import dev.overgrown.thaumaturge.block.pedestal.PedestalBlockEntity;
import dev.overgrown.thaumaturge.block.alchemical_furnace.AlchemicalFurnaceBlock;
import dev.overgrown.thaumaturge.block.alchemical_furnace.AlchemicalFurnaceBlockEntity;
import dev.overgrown.thaumaturge.block.aspect_clusters.*;
import dev.overgrown.thaumaturge.block.faucet.FaucetBlock;
import dev.overgrown.thaumaturge.block.faucet.FaucetBlockEntity;
import dev.overgrown.thaumaturge.block.focal_manipulator.FocalManipulatorBlock;
import dev.overgrown.thaumaturge.block.focal_manipulator.FocalManipulatorBlockEntity;
import dev.overgrown.thaumaturge.block.jar.JarBlock;
import dev.overgrown.thaumaturge.block.jar.JarBlockEntity;
import dev.overgrown.thaumaturge.block.rubico.RubicoBlock;
import dev.overgrown.thaumaturge.block.vessel.VesselBlock;
import dev.overgrown.thaumaturge.block.vessel.VesselBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
    public static final Block VESSEL = new VesselBlock(FabricBlockSettings.copyOf(Blocks.CAULDRON));
    public static final BlockEntityType<VesselBlockEntity> VESSEL_BLOCK_ENTITY =
            FabricBlockEntityTypeBuilder.create(VesselBlockEntity::new, VESSEL).build();

    // Aspect Clusters
    public static final Block AER_CLUSTER = new AerClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    public static final Block AQUA_CLUSTER = new AquaClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    public static final Block IGNIS_CLUSTER = new IgnisClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    public static final Block TERRA_CLUSTER = new TerraClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    public static final Block ORDO_CLUSTER = new OrdoClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    public static final Block PERDITIO_CLUSTER = new PerditioClusterBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_CLUSTER).luminance(4));
    
    // Faucet
    public static final Block FAUCET = new FaucetBlock(FabricBlockSettings.of().noOcclusion().forceSolidOff().destroyTime(1f).explosionResistance(1f).mapColor(MapColor.COLOR_BLACK).pushReaction(PushReaction.BLOCK));
    public static final BlockEntityType<FaucetBlockEntity> FAUCET_BLOCK_ENTITY = FabricBlockEntityTypeBuilder.create(FaucetBlockEntity::new, FAUCET).build();

    // Jar
    public static final Block JAR = new JarBlock(FabricBlockSettings.of().noOcclusion().forceSolidOff().destroyTime(1f).explosionResistance(1f).pushReaction(PushReaction.BLOCK).mapColor(MapColor.COLOR_BROWN).sound(SoundType.GLASS));
    public static final BlockEntityType<JarBlockEntity> JAR_BLOCK_ENTITY = FabricBlockEntityTypeBuilder.create(JarBlockEntity::new, JAR).build();

    // Alchemical Furnace
    public static final Block ALCHEMICAL_FURNACE = new AlchemicalFurnaceBlock(FabricBlockSettings.copyOf(Blocks.BLAST_FURNACE));
    public static final BlockEntityType<AlchemicalFurnaceBlockEntity> ALCHEMICAL_FURNACE_BLOCK_ENTITY = FabricBlockEntityTypeBuilder.create(AlchemicalFurnaceBlockEntity::new, ALCHEMICAL_FURNACE).build();

    public static final Block MATRIX = new MatrixBlock(BlockBehaviour.Properties.of());
    public static final Block PEDESTAL = new PedestalBlock(BlockBehaviour.Properties.of());
    public static final BlockEntityType<PedestalBlockEntity> PEDESTAL_BE = BlockEntityType.Builder.of(PedestalBlockEntity::new,PEDESTAL).build(null);

    public static final Block FOCAL_MANIPULATOR = new FocalManipulatorBlock(
            FabricBlockSettings.copyOf(Blocks.STONE).noOcclusion()
    );
    public static final BlockEntityType<FocalManipulatorBlockEntity> FOCAL_MANIPULATOR_BLOCK_ENTITY =
            FabricBlockEntityTypeBuilder.create(FocalManipulatorBlockEntity::new, FOCAL_MANIPULATOR).build();

    // Rubico
    public static final Block RUBICO_ROCK = new RubicoBlock(FabricBlockSettings.copyOf(Blocks.NETHERRACK).mapColor(DyeColor.PURPLE));
    public static final Block RUBICO_SAND = new RubicoBlock(FabricBlockSettings.copyOf(Blocks.SOUL_SAND).mapColor(DyeColor.PURPLE).sound(SoundType.SAND));

    public static void initialize() {
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("vessel"), VESSEL);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumaturge.identifier("vessel"), VESSEL_BLOCK_ENTITY);

        // Register Aspect Clusters
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("aer_cluster"), AER_CLUSTER);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("aqua_cluster"), AQUA_CLUSTER);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("ignis_cluster"), IGNIS_CLUSTER);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("terra_cluster"), TERRA_CLUSTER);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("ordo_cluster"), ORDO_CLUSTER);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("perditio_cluster"), PERDITIO_CLUSTER);

        // Register Alchemical Blocks
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("faucet"), FAUCET);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumaturge.identifier("faucet"), FAUCET_BLOCK_ENTITY);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("jar"), JAR);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumaturge.identifier("jar"), JAR_BLOCK_ENTITY);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("alchemical_furnace"), ALCHEMICAL_FURNACE);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumaturge.identifier("alchemical_furnace"), ALCHEMICAL_FURNACE_BLOCK_ENTITY);
        Registry.register(BuiltInRegistries.BLOCK,Thaumaturge.identifier("matrix"),MATRIX);
        Registry.register(BuiltInRegistries.BLOCK,Thaumaturge.identifier("pedestal"),PEDESTAL);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,Thaumaturge.identifier("pedestal"),PEDESTAL_BE);

        // Rubico
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("rubico_rock"), RUBICO_ROCK);
        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("rubico_sand"), RUBICO_SAND);


        Registry.register(BuiltInRegistries.BLOCK, Thaumaturge.identifier("focal_manipulator"), FOCAL_MANIPULATOR);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumaturge.identifier("focal_manipulator"), FOCAL_MANIPULATOR_BLOCK_ENTITY);
    }
}