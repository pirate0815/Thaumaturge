package dev.overgrown.aspectslib.mixin.spell;

import dev.overgrown.aspectslib.spell.perception.AetherSightCapability;
import dev.overgrown.aspectslib.spell.perception.AetherSightData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects {@link AetherSightCapability} onto every {@link LivingEntity}.
 * Sight data is persisted via NBT so practitioner progress survives restarts.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntitySightMixin extends Entity implements AetherSightCapability {

    @Unique
    private AetherSightData aspectslib$sightData = new AetherSightData();

    public LivingEntitySightMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    // NBT persistence
    @Inject(
            method = "addAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$writeSightNbt(CompoundTag nbt, CallbackInfo ci) {
        nbt.put("AetherSight", aspectslib$sightData.toNbt());
    }

    @Inject(
            method = "readAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$readSightNbt(CompoundTag nbt, CallbackInfo ci) {
        if (nbt.contains("AetherSight")) {
            aspectslib$sightData = AetherSightData.fromNbt(nbt.getCompound("AetherSight"));
        }
    }

    // AetherSightCapability implementation
    @Override
    @Unique
    public AetherSightData aspectslib$getSightData() {
        return aspectslib$sightData;
    }
}