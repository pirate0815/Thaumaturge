package dev.overgrown.thaumaturge.registry;

import dev.overgrown.thaumaturge.Thaumaturge;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

public class ModCreativeTabs {
    public static final CreativeModeTab ITEMS = CreativeModeTab.builder(null,-1)
            .title(Component.translatable("itemGroup.thaumaturge"))
            .icon(ModItems.ORDO_CLUSTER::getDefaultInstance)
            .displayItems((displayContext, entries) -> {
                entries.accept(ModItems.MATRIX);
                entries.accept(ModItems.PEDESTAL);
            })
            .build();

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Thaumaturge.identifier("items"),ITEMS);
    }

    private static ResourceKey<CreativeModeTab> register(String id) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation(id));
    }
}
