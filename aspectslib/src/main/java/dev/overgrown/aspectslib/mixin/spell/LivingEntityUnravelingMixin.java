package dev.overgrown.aspectslib.mixin.spell;

import dev.overgrown.aspectslib.spell.unraveling.UnravelingTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Persists Unraveling stress values to/from NBT so they survive server restarts.
 * The in-memory map in {@link UnravelingTracker} is authoritative at runtime;
 * this mixin only handles disk persistence.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityUnravelingMixin extends Entity {

    public LivingEntityUnravelingMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(
            method = "addAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$writeUnravelingNbt(CompoundTag nbt, CallbackInfo ci) {
        UnravelingTracker.writeNbt((LivingEntity)(Object)this, nbt);
    }

    @Inject(
            method = "readAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$readUnravelingNbt(CompoundTag nbt, CallbackInfo ci) {
        UnravelingTracker.readNbt((LivingEntity)(Object)this, nbt);
    }
}