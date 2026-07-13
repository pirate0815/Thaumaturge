package dev.overgrown.thaumaturge.registry;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.spell.impl.potentia.entity.SpellBoltEntity;
import dev.overgrown.thaumaturge.spell.impl.vinculum.entity.ArcaneMineEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<SpellBoltEntity> SPELL_BOLT =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    Thaumaturge.identifier("spell_bolt"),
                    EntityType.Builder.of(SpellBoltEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .noSave()
                            .build(Thaumaturge.identifier("spell_bolt").toString())
            );

    public static final EntityType<ArcaneMineEntity> ARCANE_MINE =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    Thaumaturge.identifier("arcane_mine"),
                    EntityType.Builder.<ArcaneMineEntity>of(ArcaneMineEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.1f) // Flat mine shape
                            .noSave()
                            .build(Thaumaturge.identifier("arcane_mine").toString())
            );
}