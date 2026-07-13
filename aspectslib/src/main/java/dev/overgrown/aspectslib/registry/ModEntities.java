package dev.overgrown.aspectslib.registry;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.entity.aura_node.AuraNodeEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<AuraNodeEntity> AURA_NODE = FabricEntityTypeBuilder.create(MobCategory.AMBIENT, AuraNodeEntity::new)
            .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
            .trackRangeBlocks(64).trackedUpdateRate(3)
            .build();

    public static void register() {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, AspectsLib.identifier("aura_node"), AURA_NODE);
    }
}