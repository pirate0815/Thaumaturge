package dev.overgrown.thaumaturge.item.apophenia.predicate;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.integration.modonomicon.ModonomiconIntegration;
import dev.overgrown.thaumaturge.item.apophenia.ApopheniaItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public class ApopheniaModelProvider {
    public static void register() {
        ItemProperties.registerGeneric(
                new ResourceLocation(Thaumaturge.MOD_ID, "open"),
                (stack, world, entity, seed) -> {
                    // Use Modonomicon's open state if available, otherwise fall back to original behavior
                    if (ModonomiconIntegration.isModonomiconLoaded()) {
                        return ModonomiconIntegration.isBookOpen(stack) ? 1.0F : 0.0F;
                    } else {
                        return ApopheniaItem.isOpen(stack) ? 1.0F : 0.0F;
                    }
                }
        );

        // Also register Modonomicon's open state property for compatibility
        if (ModonomiconIntegration.isModonomiconLoaded()) {
            ItemProperties.registerGeneric(
                    new ResourceLocation("modonomicon", "open_state"),
                    (stack, world, entity, seed) -> {
                        return ModonomiconIntegration.isBookOpen(stack) ? 1.0F : 0.0F;
                    }
            );
        }
    }
}