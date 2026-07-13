package dev.overgrown.thaumaturge.spell.impl.vinculum.entity;

import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffect;
import dev.overgrown.thaumaturge.spell.component.GauntletSpellEffectRegistry;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Proximity-triggered arcane mine that stores a focus's spell payload and
 * fires it when any entity steps within the detection box.
 *
 * <h3>Stored data</h3>
 * <ul>
 *   <li>{@code storedAspects} — maps Aspect ID to Modifier ID (mirrors what
 *       the gauntlet's focus holds at deploy time).</li>
 *   <li>{@code spellTier} — the focus tier used at deploy time.</li>
 * </ul>
 *
 * <p>When triggered, {@link #applyStoredEffects} looks up each aspect in
 * {@link GauntletSpellEffectRegistry} and calls
 * {@link GauntletSpellEffect#apply} with a context targeting the trigger entity.
 */
public class ArcaneMineEntity extends Entity {

    private static final EntityDataAccessor<Integer> ARMING_TIME =
            SynchedEntityData.defineId(ArcaneMineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ARMED =
            SynchedEntityData.defineId(ArcaneMineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TRIGGERED =
            SynchedEntityData.defineId(ArcaneMineEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID casterUuid;
    private final Map<ResourceLocation, ResourceLocation> storedAspects; // aspect → modifier
    private String spellTier;
    private int triggerCooldown = 0;

    // ── Constructors ──────────────────────────────────────────────────────────

    public ArcaneMineEntity(EntityType<?> type, Level world) {
        super(type, world);
        this.storedAspects = new LinkedHashMap<>();
        this.spellTier     = "advanced";
        this.setInvulnerable(true);
        this.setNoGravity(true);
    }

    public ArcaneMineEntity(Level world, ServerPlayer caster,
                            Map<ResourceLocation, ResourceLocation> aspects, String tier) {
        this(dev.overgrown.thaumaturge.registry.ModEntities.ARCANE_MINE, world);
        this.casterUuid = caster.getUUID();
        this.storedAspects.putAll(aspects);
        this.spellTier = tier;
        this.setPos(caster.getX(), caster.getY(), caster.getZ());
        this.entityData.set(ARMING_TIME, 40);
        this.entityData.set(ARMED, false);
        this.entityData.set(TRIGGERED, false);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(ARMING_TIME, 0);
        this.entityData.define(ARMED, false);
        this.entityData.define(TRIGGERED, false);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            if (!this.isArmed() && !this.isTriggered()) {
                for (int i = 0; i < 2; i++) {
                    double ox = (this.random.nextDouble() - 0.5) * 0.5;
                    double oz = (this.random.nextDouble() - 0.5) * 0.5;
                    this.level().addParticle(ParticleTypes.REVERSE_PORTAL,
                            this.getX() + ox, this.getY() + 0.1, this.getZ() + oz,
                            0, 0.1, 0);
                }
            }
            return;
        }

        if (this.isTriggered()) {
            if (--triggerCooldown <= 0) this.discard();
            return;
        }

        if (!this.isArmed()) {
            int t = this.entityData.get(ARMING_TIME);
            if (t > 0) {
                this.entityData.set(ARMING_TIME, t - 1);
            } else {
                this.entityData.set(ARMED, true);
                this.level().playSound(null, this.blockPosition(),
                        SoundEvents.RESPAWN_ANCHOR_SET_SPAWN,
                        getSoundSource(), 0.5f, 1.0f);
            }
        } else {
            AABB det = new AABB(getX() - 0.5, getY(), getZ() - 0.5,
                    getX() + 0.5, getY() + 0.5, getZ() + 0.5);
            List<Entity> candidates = this.level().getEntities(this, det,
                    e -> e.isAlive() && !e.isSpectator());
            if (!candidates.isEmpty()) {
                trigger(candidates.get(0));
            }
        }
    }

    private void trigger(Entity triggerEntity) {
        if (this.isTriggered() || !this.isArmed()) return;

        this.entityData.set(TRIGGERED, true);
        this.triggerCooldown = 10;

        this.level().playSound(null, this.blockPosition(),
                SoundEvents.GENERIC_EXPLODE, getSoundSource(), 0.7f, 1.2f);

        if (this.level() instanceof ServerLevel sw) {
            sw.sendParticles(ParticleTypes.EXPLOSION,
                    getX(), getY() + 0.5, getZ(), 5, 0.5, 0.5, 0.5, 0.1);
        }

        ServerPlayer caster = getCaster();
        if (caster != null && !storedAspects.isEmpty()) {
            applyStoredEffects(caster, triggerEntity);
        }
    }

    /**
     * Applies each stored aspect's effect to the trigger entity using the {@link GauntletSpellEffectRegistry}.
     */
    private void applyStoredEffects(ServerPlayer caster, Entity triggerEntity) {
        if (!(level() instanceof ServerLevel serverWorld)) return;

        for (Map.Entry<ResourceLocation, ResourceLocation> entry : storedAspects.entrySet()) {
            ResourceLocation aspectId   = entry.getKey();
            ResourceLocation modifierId = entry.getValue();

            GauntletSpellEffectRegistry.get(aspectId).ifPresent(effect -> {
                List<Entity> targets = switch (spellTier) {
                    case "lesser"  -> caster.isAlive() ? List.of(caster) : List.of();
                    case "greater" -> {
                        // AoE around the mine
                        AABB aoeBox = new AABB(getX() - 3, getY() - 1, getZ() - 3,
                                getX() + 3, getY() + 2, getZ() + 3);
                        yield level().getEntities(caster, aoeBox,
                                e -> e.isAlive() && !e.isSpectator());
                    }
                    default        -> triggerEntity.isAlive() ? List.of(triggerEntity) : List.of();
                };

                List<ResourceLocation> mods = modifierId != null ? List.of(modifierId) : List.of();

                GauntletSpellEffect.GauntletCastContext ctx =
                        new GauntletSpellEffect.GauntletCastContext(
                                caster,
                                serverWorld,
                                position(),
                                targets,
                                List.of(),
                                spellTier,
                                mods,
                                1.0,
                                false
                        );

                effect.apply(ctx);
            });
        }
    }

    public boolean isArmed() {
        return this.entityData.get(ARMED);
    }

    public boolean isTriggered(){
        return this.entityData.get(TRIGGERED);
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    public boolean collides() {
        return !this.isTriggered();
    }

    private ServerPlayer getCaster() {
        if (casterUuid != null && level() instanceof ServerLevel sw) {
            return sw.getServer().getPlayerList().getPlayer(casterUuid);
        }
        return null;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        if (!getType().canSerialize()) return;
        this.entityData.set(ARMING_TIME, nbt.getInt("ArmingTime"));
        this.entityData.set(ARMED, nbt.getBoolean("Armed"));
        this.entityData.set(TRIGGERED, nbt.getBoolean("Triggered"));
        this.spellTier = nbt.getString("SpellTier");
        if (nbt.hasUUID("CasterUUID")) this.casterUuid = nbt.getUUID("CasterUUID");

        this.storedAspects.clear();
        ListTag list = nbt.getList("StoredAspects", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            this.storedAspects.put(new ResourceLocation(c.getString("Aspect")),
                    new ResourceLocation(c.getString("Modifier")));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        if (!getType().canSerialize()) return;
        nbt.putInt    ("ArmingTime", this.entityData.get(ARMING_TIME));
        nbt.putBoolean("Armed",      this.entityData.get(ARMED));
        nbt.putBoolean("Triggered",  this.entityData.get(TRIGGERED));
        nbt.putString ("SpellTier",  this.spellTier);
        if (this.casterUuid != null) nbt.putUUID("CasterUUID", this.casterUuid);

        ListTag list = new ListTag();
        for (Map.Entry<ResourceLocation, ResourceLocation> e : storedAspects.entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putString("Aspect",   e.getKey().toString());
            c.putString("Modifier", e.getValue().toString());
            list.add(c);
        }
        nbt.put("StoredAspects", list);
    }
}