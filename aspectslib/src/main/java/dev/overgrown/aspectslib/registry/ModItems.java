package dev.overgrown.aspectslib.registry;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.aspects.item.AspectShardItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {
    private static final Map<String, Item> ASPECT_SHARDS = new LinkedHashMap<>();
    public static final ResourceKey<CreativeModeTab> ASPECT_SHARDS_GROUP =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, AspectsLib.identifier("aspect_shards"));

    public static void initialize() {
        registerAspectShards();
        registerItemGroup();
    }

    private static void registerAspectShards() {
        registerShard("aer");
        registerShard("aqua");
        registerShard("ignis");
        registerShard("ordo");
        registerShard("perditio");
        registerShard("terra");
        registerShard("gelum");
        registerShard("lux");
        registerShard("metallum");
        registerShard("mortuus");
        registerShard("motus");
        registerShard("permutatio");
        registerShard("potentia");
        registerShard("vacuos");
        registerShard("victus");
        registerShard("vitreus");
        registerShard("bestia");
        registerShard("exanimis");
        registerShard("herba");
        registerShard("instrumentum");
        registerShard("praecantatio");
        registerShard("spiritus");
        registerShard("tenebrae");
        registerShard("vinculum");
        registerShard("volatus");
        registerShard("alienis");
        registerShard("alkimia");
        registerShard("auram");
        registerShard("aversio");
        registerShard("cognitio");
        registerShard("desiderium");
        registerShard("fabrico");
        registerShard("humanus");
        registerShard("machina");
        registerShard("praemunio");
        registerShard("sensus");
        registerShard("vitium");
        registerShard("fames");
    }

    private static void registerShard(String aspectName) {
        ResourceLocation id = AspectsLib.identifier(aspectName + "_aspect_shard");
        Item item = new AspectShardItem(aspectName, new FabricItemSettings().stacksTo(64));
        Registry.register(BuiltInRegistries.ITEM, id, item);
        ASPECT_SHARDS.put(aspectName, item);
        AspectsLib.LOGGER.info("Registered aspect shard: {}", id);
    }

    private static void registerItemGroup() {
        CreativeModeTab group = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.aspectslib.aspect_shards"))
                .icon(() -> new ItemStack(ASPECT_SHARDS.get("aer")))
                .displayItems((displayContext, entries) -> {
                    for (Item item : ASPECT_SHARDS.values()) {
                        entries.accept(item);
                    }
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ASPECT_SHARDS_GROUP, group);
        AspectsLib.LOGGER.info("Registered item group: {}", ASPECT_SHARDS_GROUP.location());
    }

    public static Item getAspectShard(String aspectName) {
        return ASPECT_SHARDS.get(aspectName);
    }
}