package dev.overgrown.aspectslib.aspects.item;

import dev.overgrown.aspectslib.aspects.api.IAspectDataProvider;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AspectShardItem extends Item implements IAspectDataProvider {
    private final String aspectName;

    public AspectShardItem(String aspectName, Properties settings) {
        super(settings);
        this.aspectName = aspectName;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        setAspectData(stack);
        return stack;
    }

    private void setAspectData(ItemStack stack) {
        AspectData.Builder builder = new AspectData.Builder(AspectData.DEFAULT);
        builder.addByName(aspectName, 1);
        stack.addTagElement("AspectsLibData", builder.build().toNbt());
    }

    @Override
    public AspectData aspectslib$getAspectData() {
        return AspectData.DEFAULT; // Implement actual logic
    }

    @Override
    public void aspectslib$setAspectData(AspectData data) {
        // Implement actual logic
    }
}