package dev.overgrown.aspectslib.mixin.aspects;

import dev.overgrown.aspectslib.aspects.api.IAspectAffinityEntity;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.EntityAspectRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements IAspectAffinityEntity {

    @Unique
    private AspectData aspectslib$originalAspectData = AspectData.DEFAULT;

    @Unique
    @Override
    public AspectData aspectslib$getOriginalAspectData() {
        return this.aspectslib$originalAspectData;
    }

    @Unique
    @Override
    public void aspectslib$setOriginalAspectData(AspectData data) {
        this.aspectslib$originalAspectData = data;
    }

    @Unique
    private static final EntityDataAccessor<CompoundTag> ASPECTS_DATA = SynchedEntityData.defineId(LivingEntityMixin.class, EntityDataSerializers.COMPOUND_TAG);

    @Unique
    private AspectData aspectslib$aspectData = AspectData.DEFAULT;

    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onEntityInit(EntityType<? extends LivingEntity> entityType, Level world, CallbackInfo ci) {
        // Initialize from registry only on server
        if (!world.isClientSide) {
            ResourceLocation entityId = EntityType.getKey(entityType);
            AspectData data = EntityAspectRegistry.get(entityId);
            if (data != null) {
                this.aspectslib$setAspectData(data);
                this.aspectslib$setOriginalAspectData(data); // Store original for reference
            }
        }
    }
    
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    public void aspects_writeOriginalDataToNbt(CompoundTag nbt, CallbackInfo ci) {
        if (!this.aspectslib$originalAspectData.isEmpty()) {
            nbt.put("AspectsLibOriginalData", this.aspectslib$originalAspectData.toNbt());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    public void aspects_readOriginalDataFromNbt(CompoundTag nbt, CallbackInfo ci) {
        if (nbt.contains("AspectsLibOriginalData", Tag.TAG_COMPOUND)) {
            this.aspectslib$originalAspectData = AspectData.fromNbt(nbt.getCompound("AspectsLibOriginalData"));
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void aspects_initDataTracker(CallbackInfo ci) {
        this.entityData.define(ASPECTS_DATA, new CompoundTag());
    }

    @Inject(method = "onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V", at = @At("TAIL"))
    private void aspects_onTrackedDataSet(EntityDataAccessor<?> data, CallbackInfo ci) {
        if (ASPECTS_DATA.equals(data) && this.level().isClientSide) {
            CompoundTag nbt = this.entityData.get(ASPECTS_DATA);
            this.aspectslib$aspectData = AspectData.fromNbt(nbt);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    public void aspects_writeCustomDataToNbt(CompoundTag nbt, CallbackInfo ci) {
        if (!this.aspectslib$getAspectData().isEmpty()) {
            nbt.put("AspectsLibData", this.aspectslib$getAspectData().toNbt());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    public void aspects_readCustomDataFromNbt(CompoundTag nbt, CallbackInfo ci) {
        if (nbt.contains("AspectsLibData", Tag.TAG_COMPOUND)) {
            this.aspectslib$setAspectData(AspectData.fromNbt(nbt.getCompound("AspectsLibData")));
        }
    }

    @Override
    public AspectData aspectslib$getAspectData() {
        return this.aspectslib$aspectData;
    }

    @Override
    public void aspectslib$setAspectData(AspectData data) {
        this.aspectslib$aspectData = data;
        if (!this.level().isClientSide) {
            this.entityData.set(ASPECTS_DATA, data.toNbt());
        }
    }
}