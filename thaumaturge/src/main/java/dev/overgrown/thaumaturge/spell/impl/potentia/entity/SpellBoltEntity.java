package dev.overgrown.thaumaturge.spell.impl.potentia.entity;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class SpellBoltEntity extends ThrowableProjectile {

    @Nullable
    private Player caster;
    private List<Consumer<Entity>> onHitEffects = new ArrayList<>();
    private static final EntityDataAccessor<Integer> CASTER_ID = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIER = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SEED = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> HIT_TARGET = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.BOOLEAN);
    private List<Consumer<BlockHitResult>> onBlockHitEffects = new ArrayList<>();
    private int despawnTimer = 10;
    private Vec3 direction; // Store the initial direction

    public SpellBoltEntity(EntityType<? extends ThrowableProjectile> type, Level world) {
        super(type, world);
        this.setNoGravity(true); // Disable gravity
    }

    public void setCaster(Player caster) {
        this.entityData.set(CASTER_ID, caster.getId());
        this.caster = caster;
    }

    @Nullable
    public Player getCaster() {
        if (this.caster == null && this.level() != null && this.level().getEntity(this.entityData.get(CASTER_ID)) instanceof Player player) {
            this.caster = player;
        }

        return this.caster;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(CASTER_ID, 0);
        this.entityData.define(TIER, 0);
        this.entityData.define(SEED, level().getRandom().nextLong());
        this.entityData.define(HIT_TARGET, false);
    }

    public long getSeed() {
        return entityData.get(SEED);
    }

    public int getTier() {
        return entityData.get(TIER);
    }

    public void setTier(int tier) {
        entityData.set(TIER, tier);
    }

    public void setOnBlockHitEffects(List<Consumer<BlockHitResult>> effects) {
        this.onBlockHitEffects = effects;
    }

    public void setOnHitEffects(List<Consumer<Entity>> effects) {
        this.onHitEffects = effects;
    }

    public void setHitTarget(boolean hit) {
        this.entityData.set(HIT_TARGET, hit);
    }

    public boolean hasHitTarget() {
        return this.entityData.get(HIT_TARGET);
    }

    public float getOpacity(float tickDelta) {
        return this.hasHitTarget() ? (this.despawnTimer - tickDelta) / 10F : 1F;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount >= 60 && !this.level().isClientSide) {
            discard();
            return;
        }

        if (this.hasHitTarget()) {
            this.setDeltaMovement(Vec3.ZERO);

            this.despawnTimer--;

            if (this.despawnTimer <= 0 && !this.level().isClientSide) {
                this.discard();
            }
        } else {
            // Maintain constant velocity in the initial direction
            if (this.direction != null) {
                this.setDeltaMovement(this.direction);
            }
        }
    }

    @Override
    public void setDeltaMovement(double x, double y, double z) {
        super.setDeltaMovement(x, y, z);
        this.direction = new Vec3(x, y, z); // Store the direction whenever velocity is set
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.hasHitTarget()) {
            return;
        }

        super.onHitBlock(blockHitResult);
        this.setHitTarget(true);

        // Apply block hit effects
        for (Consumer<BlockHitResult> effect : onBlockHitEffects) {
            effect.accept(blockHitResult);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (this.hasHitTarget() || entityHitResult.getEntity() == this.getCaster()) {
            return;
        }

        this.setHitTarget(true);
        this.onHitEffects.forEach(effect -> effect.accept(entityHitResult.getEntity()));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("CasterId", this.entityData.get(CASTER_ID));
        nbt.putInt("Tier", this.entityData.get(TIER));
        nbt.putLong("Seed", this.entityData.get(SEED));
        nbt.putBoolean("HitTarget", this.entityData.get(HIT_TARGET));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.entityData.set(CASTER_ID, nbt.getInt("CasterId"));
        this.entityData.set(TIER, nbt.getInt("Tier"));
        this.entityData.set(SEED, nbt.getLong("Seed"));
        this.entityData.set(HIT_TARGET, nbt.getBoolean("HitTarget"));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    protected float getGravity() {
        return 0.0f; // Ensure no gravity is applied
    }
}