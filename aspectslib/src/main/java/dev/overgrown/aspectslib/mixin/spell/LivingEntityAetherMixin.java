package dev.overgrown.aspectslib.mixin.spell;

import dev.overgrown.aspectslib.spell.aether.PersonalAetherPool;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
 * Injects a Personal Aether pool onto every {@link LivingEntity}.
 *
 * <p>Storage uses two {@link EntityDataAccessor} fields (current + max) so that the
 * values are automatically synced to tracking clients.  NBT serialisation
 * ensures the values persist across server restarts.
 *
 * <p>Default pool sizes on first spawn:
 * <ul>
 *   <li>Players: 100 (Apprentice baseline; consuming mods should raise this)</li>
 *   <li>All other LivingEntities: 20 (untrained/creature baseline)</li>
 * </ul>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityAetherMixin extends Entity implements PersonalAetherPool {

    @Unique
    private static final EntityDataAccessor<Float> PERSONAL_AETHER =
            SynchedEntityData.defineId(LivingEntityAetherMixin.class,
                    EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Float> MAX_PERSONAL_AETHER =
            SynchedEntityData.defineId(LivingEntityAetherMixin.class,
                    EntityDataSerializers.FLOAT);

    public LivingEntityAetherMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    // DataTracker registration
    @Inject(
            method = "defineSynchedData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$initAetherTrackers(CallbackInfo ci) {
        float defaultMax = ((LivingEntity)(Object)this) instanceof net.minecraft.world.entity.player.Player
                ? 100f : 20f;
        this.entityData.define(PERSONAL_AETHER, defaultMax);
        this.entityData.define(MAX_PERSONAL_AETHER, defaultMax);
    }

    // NBT persistence

    @Inject(
            method = "addAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$writeAetherNbt(CompoundTag nbt, CallbackInfo ci) {
        nbt.putFloat("PersonalAether", this.entityData.get(PERSONAL_AETHER));
        nbt.putFloat("MaxPersonalAether", this.entityData.get(MAX_PERSONAL_AETHER));
    }

    @Inject(
            method = "readAdditionalSaveData",
            at = @At(
                    "TAIL"
            )
    )
    private void aspectslib$readAetherNbt(CompoundTag nbt, CallbackInfo ci) {
        if (nbt.contains("PersonalAether")) this.entityData.set(PERSONAL_AETHER, nbt.getFloat("PersonalAether"));
        if (nbt.contains("MaxPersonalAether")) this.entityData.set(MAX_PERSONAL_AETHER, nbt.getFloat("MaxPersonalAether"));
    }

    // PersonalAetherPool implementation
    @Override
    @Unique
    public double aspectslib$getPersonalAether() {
        return this.entityData.get(PERSONAL_AETHER);
    }

    @Override
    @Unique
    public void aspectslib$setPersonalAether(double amount) {
        double max = aspectslib$getMaxPersonalAether();
        this.entityData.set(PERSONAL_AETHER, (float) Math.max(0.0, Math.min(max, amount)));
    }

    @Override
    @Unique
    public double aspectslib$getMaxPersonalAether() {
        return this.entityData.get(MAX_PERSONAL_AETHER);
    }

    @Override
    @Unique
    public void aspectslib$setMaxPersonalAether(double max) {
        float clamped = (float) Math.max(0.0, max);
        this.entityData.set(MAX_PERSONAL_AETHER, clamped);
        // If current exceeds new max, clamp it down
        if (this.entityData.get(PERSONAL_AETHER) > clamped) {
            this.entityData.set(PERSONAL_AETHER, clamped);
        }
    }
}