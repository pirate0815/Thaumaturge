package dev.overgrown.thaumaturge.item.alchemical_sludge_bottle;

import dev.overgrown.thaumaturge.registry.ModItems;
import dev.overgrown.thaumaturge.util.AspectMap;
import dev.overgrown.thaumaturge.util.Corruption;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AlchemicalSludgeBottleItem extends Item {

    private static final String ASPECT_NBT_TAG = "Aspects";

    public AlchemicalSludgeBottleItem() {
        super(new FabricItemSettings().stacksTo(1));
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        super.onDestroyed(entity);
        AspectMap map = toAspectMap(entity.getItem());
        if (!map.isEmpty()) {
            int sum = map.getTotalAspectLevel();
            if (entity.level() instanceof ServerLevel serverWorld) {
                Corruption.addCorruption(serverWorld, entity.blockPosition(), sum);
            }
        }
    }

    public static ItemStack fromAspectMap(AspectMap aspects) {
        ItemStack stack = new ItemStack(ModItems.ALCHEMICAL_SLUDGE_BOTTLE);
        CompoundTag nbtCompound = new CompoundTag();
        CompoundTag aspectsNbt = aspects.toCompound();
        nbtCompound.put(ASPECT_NBT_TAG, aspectsNbt);
        stack.setTag(nbtCompound);
        return stack;
    }

    public static AspectMap toAspectMap(ItemStack stack) {
        AspectMap aspects = new AspectMap();
        addToAspectMap(stack, aspects);
        return aspects;
    }

    public static void addToAspectMap(ItemStack stack, AspectMap map) {
        if (stack.hasTag()) {
            CompoundTag compound = stack.getOrCreateTag();
            if (compound.contains(ASPECT_NBT_TAG)) {
                CompoundTag aspectsNbt = compound.getCompound(ASPECT_NBT_TAG);
                map.fromNbt(aspectsNbt);
            }
        }
    }
}
