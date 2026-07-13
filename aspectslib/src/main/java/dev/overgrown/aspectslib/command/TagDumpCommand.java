package dev.overgrown.aspectslib.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.overgrown.aspectslib.AspectsLib;
import java.util.*;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class TagDumpCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("tagdump")
                .requires(source -> source.hasPermission(2))
                .executes(TagDumpCommand::dumpAllTags)
                .then(Commands.literal("item")
                        .executes(TagDumpCommand::dumpItemTags)));
    }
    
    private static int dumpAllTags(CommandContext<CommandSourceStack> context) {
        return dumpItemTags(context);
    }
    
    private static int dumpItemTags(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        // Collect all unique tags from all items
        Set<ResourceLocation> allTags = new HashSet<>();
        Map<ResourceLocation, List<Item>> tagToItems = new HashMap<>();
        
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            
            // Get all tags for this item
            item.builtInRegistryHolder().tags().forEach(tagKey -> {
                ResourceLocation tagId = tagKey.location();
                allTags.add(tagId);
                tagToItems.computeIfAbsent(tagId, k -> new ArrayList<>()).add(item);
            });
        }
        
        // Sort tags by namespace and path
        List<ResourceLocation> sortedTags = allTags.stream()
                .sorted(Comparator.comparing(ResourceLocation::getNamespace)
                        .thenComparing(ResourceLocation::getPath))
                .collect(Collectors.toList());
        
        source.sendSuccess(() -> Component.literal("§a=== Item Tags Dump ==="), false);
        source.sendSuccess(() -> Component.literal("§eFound " + sortedTags.size() + " unique item tags"), false);
        
        // Group by namespace
        Map<String, List<ResourceLocation>> byNamespace = sortedTags.stream()
                .collect(Collectors.groupingBy(ResourceLocation::getNamespace));
        
        for (Map.Entry<String, List<ResourceLocation>> namespaceEntry : byNamespace.entrySet()) {
            String namespace = namespaceEntry.getKey();
            List<ResourceLocation> tags = namespaceEntry.getValue();
            
            source.sendSuccess(() -> Component.literal("§6[" + namespace + "] (" + tags.size() + " tags):"), false);
            
            for (ResourceLocation tagId : tags) {
                List<Item> items = tagToItems.get(tagId);
                String tagPath = tagId.getPath();
                int itemCount = items != null ? items.size() : 0;
                
                // Show first 3 example items
                String examples = "";
                if (items != null && !items.isEmpty()) {
                    examples = items.stream()
                            .limit(3)
                            .map(item -> BuiltInRegistries.ITEM.getKey(item).getPath())
                            .collect(Collectors.joining(", "));
                    if (items.size() > 3) {
                        examples += ", ...";
                    }
                }
                
                String finalExamples = examples;
                source.sendSuccess(() -> Component.literal("  §7- " + tagPath + " §8(" + itemCount + " items) §3" + finalExamples), false);
            }
        }
        
        // Also log to console
        AspectsLib.LOGGER.info("=== Item Tags Dump ===");
        AspectsLib.LOGGER.info("Found {} unique item tags", sortedTags.size());
        
        for (Map.Entry<String, List<ResourceLocation>> namespaceEntry : byNamespace.entrySet()) {
            String namespace = namespaceEntry.getKey();
            List<ResourceLocation> tags = namespaceEntry.getValue();
            
            AspectsLib.LOGGER.info("[{}] ({} tags):", namespace, tags.size());
            
            for (ResourceLocation tagId : tags) {
                List<Item> items = tagToItems.get(tagId);
                int itemCount = items != null ? items.size() : 0;
                AspectsLib.LOGGER.info("  - {} ({} items)", tagId, itemCount);
            }
        }
        
        return 1;
    }
}