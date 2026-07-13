package dev.overgrown.aspectslib.mixin.aspects;

import dev.overgrown.aspectslib.aspects.api.IAspectDataProvider;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.ItemAspectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IAspectDataProvider {

    @Shadow public abstract Item getItem();
    @Shadow public abstract CompoundTag getOrCreateTag();
    @Shadow public abstract CompoundTag getTag();

    @Unique
    private AspectData aspectslib$cachedAspectData = null;

    @Unique
    private boolean aspectslib$aspectDataInitialized = false;

    @Override
    public AspectData aspectslib$getAspectData() {
        if (!aspectslib$aspectDataInitialized) {
            aspectslib$initializeAspectData();
            aspectslib$aspectDataInitialized = true;
        }

        return Objects.requireNonNullElse(aspectslib$cachedAspectData, AspectData.DEFAULT);
    }

    @Override
    public void aspectslib$setAspectData(AspectData data) {
        aspectslib$cachedAspectData = data;
        aspectslib$aspectDataInitialized = true;

        // Handle NBT persistence (Null-safe data handling)
        CompoundTag nbt = getTag();
        if (data == null) {
            if (nbt != null) {
                nbt.remove("AspectsLibData");
                if (nbt.isEmpty()) {
                    ((ItemStack) (Object) this).setTag(null);
                }
            }
        } else if (!data.isEmpty()) {
            getOrCreateTag().put("AspectsLibData", data.toNbt());
        }
    }

    /** Initialize aspect data from NBT or registry defaults */
    @Unique
    private void aspectslib$initializeAspectData() {
        CompoundTag nbt = getTag();
        if (nbt != null && nbt.contains("AspectsLibData")) {
            aspectslib$cachedAspectData = AspectData.fromNbt(nbt.getCompound("AspectsLibData"));
            return;
        }

        // Get aspects from registry (including tag-based aspects)
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(getItem());
        AspectData registryAspects = ItemAspectRegistry.get(itemId);
        
        if (registryAspects != null && !registryAspects.isEmpty()) {
            aspectslib$cachedAspectData = registryAspects;
        } else {
            aspectslib$cachedAspectData = null;
        }
    }

    /** Reset cache when NBT changes */
    @Inject(method = "setTag", at = @At("RETURN"))
    private void onSetNbt(CompoundTag nbt, CallbackInfo ci) {
        aspectslib$aspectDataInitialized = false;
        aspectslib$cachedAspectData = null;
    }

    /** Copy aspect data when item is copied */
    @Inject(method = "copy", at = @At("RETURN"))
    private void onCopy(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack copy = cir.getReturnValue();
        if (aspectslib$cachedAspectData != null && !aspectslib$cachedAspectData.isEmpty()) {
            IAspectDataProvider copyProvider = (IAspectDataProvider) (Object) copy;
            if (copyProvider != null) {
                copyProvider.aspectslib$setAspectData(aspectslib$cachedAspectData);
            }
        }
    }
}