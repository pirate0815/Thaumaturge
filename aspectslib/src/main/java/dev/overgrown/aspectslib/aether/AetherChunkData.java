package dev.overgrown.aspectslib.aether;

import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.BiomeAspectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class AetherChunkData {
    public static final int AETHER_SCALE = 100;

    private Level world;
    private final ChunkPos chunkPos;
    private final Map<ResourceLocation, Integer> currentAether;
    private final Map<ResourceLocation, Integer> maxAether;
    private long lastRecoveryTime;
    private double totalExpendedThisHour;
    private long hourStartTime;
    private boolean initialized = false;

    public AetherChunkData(Level world, ChunkPos chunkPos) {
        this.world = world;
        this.chunkPos = chunkPos;
        this.currentAether = new HashMap<>();
        this.maxAether = new HashMap<>();
        this.lastRecoveryTime = world.getGameTime();
        this.hourStartTime = world.getGameTime();
        this.totalExpendedThisHour = 0;

        initializeFromBiome();
    }

    private AetherChunkData(Level world, ChunkPos chunkPos, Map<ResourceLocation, Integer> currentAether,
                            Map<ResourceLocation, Integer> maxAether, long lastRecoveryTime,
                            double totalExpendedThisHour, long hourStartTime) {
        this.world = world;
        this.chunkPos = chunkPos;
        this.currentAether = currentAether;
        this.maxAether = maxAether;
        this.lastRecoveryTime = lastRecoveryTime;
        this.totalExpendedThisHour = totalExpendedThisHour;
        this.hourStartTime = hourStartTime;
        this.initialized = true;
    }

    protected void setWorld(@NotNull Level world) {
        this.world = world;
    }

    private void initializeFromBiome() {
        if (initialized) return;

        // Sample multiple points in the chunk for better biome representation
        int[] sampleX = {chunkPos.getMinBlockX() + 4, chunkPos.getMinBlockX() + 8, chunkPos.getMinBlockX() + 12};
        int[] sampleZ = {chunkPos.getMinBlockZ() + 4, chunkPos.getMinBlockZ() + 8, chunkPos.getMinBlockZ() + 12};

        Map<ResourceLocation, Integer> biomeAspectTotals = new HashMap<>();
        int sampleCount = 0;

        for (int x : sampleX) {
            for (int z : sampleZ) {
                BlockPos samplePos = new BlockPos(x, 64, z);
                Holder<Biome> biomeEntry = world.getBiome(samplePos);

                biomeEntry.unwrapKey().ifPresent(biomeKey -> {
                    AspectData biomeAspects = BiomeAspectRegistry.get(biomeKey);
                    if (!biomeAspects.isEmpty()) {
                        for (Map.Entry<ResourceLocation, Integer> entry : biomeAspects.getMap().entrySet()) {
                            biomeAspectTotals.merge(entry.getKey(), entry.getValue(), Integer::sum);
                        }
                    }
                });
                sampleCount++;
            }
        }

        // Calculate average and set capacities
        for (Map.Entry<ResourceLocation, Integer> entry : biomeAspectTotals.entrySet()) {
            int averageDensity = entry.getValue() / sampleCount;
            int capacity = averageDensity * AETHER_SCALE;
            maxAether.put(entry.getKey(), capacity);
            currentAether.put(entry.getKey(), capacity);
        }

        initialized = true;
    }

    public boolean canHarvest(ResourceLocation aspectId, int amount) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return false;
        }

        Integer current = currentAether.get(aspectId);
        return current != null && current >= amount;
    }

    public boolean harvestAether(ResourceLocation aspectId, int amount) {
        if (!canHarvest(aspectId, amount)) {
            return false;
        }

        Integer current = currentAether.get(aspectId);
        if (current != null) {
            currentAether.put(aspectId, current - amount);
            totalExpendedThisHour += amount;
            checkForDeadZone();
            return true;
        }
        return false;
    }

    private void checkForDeadZone() {
        long currentTime = world.getGameTime();

        // Reset hourly counter if needed
        if (currentTime - hourStartTime > 72000) { // 1 hour in ticks
            totalExpendedThisHour = 0;
            hourStartTime = currentTime;
        }

        // Check for permanent dead zone condition
        if (totalExpendedThisHour > AetherManager.getPermanentDeadZoneThreshold(world)) {
            AetherManager.markAsDeadZone(world, chunkPos, new DeadZoneData(true, world.getGameTime()));
            return;
        }

        // Check for temporary dead zone condition (all aspects severely depleted)
        boolean severelyDepleted = true;
        for (Map.Entry<ResourceLocation, Integer> entry : currentAether.entrySet()) {
            int max = maxAether.getOrDefault(entry.getKey(), 0);
            if (max > 0 && entry.getValue() > max * 0.1) { // Less than 90% depleted
                severelyDepleted = false;
                break;
            }
        }

        if (severelyDepleted) {
            AetherManager.markAsDeadZone(world, chunkPos, new DeadZoneData(false, world.getGameTime()));
        }
    }

    public void recoverAether() {
        if (world == null) return;
        
        if (AetherManager.isDeadZone(world, chunkPos)) {
            recoverDeadZone();
            return;
        }

        long currentTime = world.getGameTime();
        long timeSinceLastRecovery = currentTime - lastRecoveryTime;

        // Recover based on configured rate
        double recoveryRate = AetherManager.getRecoveryRate(world);
        if (timeSinceLastRecovery > 2400f) { // Every 120 Seconds
            float recoveryCycles = (timeSinceLastRecovery / 24000f); // 100 Units = 1.00 RU/M^2 per Minecraft Day
            int recoveryAmount = (int) (recoveryRate * recoveryCycles * AETHER_SCALE);

            for (Map.Entry<ResourceLocation, Integer> entry : maxAether.entrySet()) {
                ResourceLocation aspectId = entry.getKey();
                int max = entry.getValue();
                int current = currentAether.getOrDefault(aspectId, 0);
                if (current < max) {
                    currentAether.put(aspectId, Math.min(current + recoveryAmount, max));
                }
            }
            Set<ResourceLocation> uniqueCurrentAspects = new HashSet<ResourceLocation>(currentAether.keySet());
            uniqueCurrentAspects.removeAll(maxAether.keySet());

            for (ResourceLocation aspect : uniqueCurrentAspects) {
                this.modifyAspectLevel(aspect, - (int) (recoveryCycles * recoveryRate * AETHER_SCALE));

            }
            lastRecoveryTime = currentTime;
        }
    }

    private void recoverDeadZone() {
        DeadZoneData deadZoneData = AetherManager.getDeadZoneData(world, chunkPos);
        if (deadZoneData == null || deadZoneData.isPermanent()) {
            return;
        }

        long currentTime = world.getGameTime();
        long timeSinceLastRecovery = currentTime - lastRecoveryTime;

        if (timeSinceLastRecovery >= 24000) {
            int recoveryCycles = (int) (timeSinceLastRecovery / 24000);
            double recoveryAmount = AetherManager.getRecoveryRate(world) * recoveryCycles  * AETHER_SCALE;

            boolean sufficientlyRecovered = true;

            for (Map.Entry<ResourceLocation, Integer> entry : maxAether.entrySet()) {
                ResourceLocation aspectId = entry.getKey();
                int max = entry.getValue();
                int current = currentAether.getOrDefault(aspectId, 0);

                if (current < max) {
                    int newAmount = Math.min(max, current + (int) recoveryAmount);
                    currentAether.put(aspectId, newAmount);

                    // Check if the recovery threshold was reached
                    if (newAmount < max * AetherManager.getTemporaryDeadZoneRecoveryThreshold(world)) {
                        sufficientlyRecovered = false;
                    }
                }
            }

            lastRecoveryTime = currentTime - (timeSinceLastRecovery % 24000);

            if (sufficientlyRecovered) {
                AetherManager.removeDeadZone(world, chunkPos);
            }
        }
    }

    public int getCurrentAether(ResourceLocation aspectId) {
        return currentAether.getOrDefault(aspectId, 0);
    }

    public int getMaxAether(ResourceLocation aspectId) {
        return maxAether.getOrDefault(aspectId, 0);
    }

    public double getAetherPercentage(ResourceLocation aspectId) {
        int max = getMaxAether(aspectId);
        if (max == 0) return 0;
        return (double) getCurrentAether(aspectId) / max;
    }

    public Set<ResourceLocation> getAspectIds() {
        return Collections.unmodifiableSet(currentAether.keySet());
    }

    public void modifyAspectLevel(ResourceLocation aspect, int amount) {
        int level = currentAether.getOrDefault(aspect, 0) + amount;
        if (level > 0) {
            currentAether.put(aspect, level);
        } else if (!maxAether.containsKey(aspect)){
            currentAether.remove(aspect);
        }
    }

    public void setAspectLevel(ResourceLocation aspect, int level) {
        if (level > 0 || maxAether.containsKey(aspect)) {
            currentAether.put(aspect, level);
        } else {
            currentAether.remove(aspect);
        }
    }

    public boolean isEmpty() {
        return currentAether.isEmpty() && maxAether.isEmpty();
    }

    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();

        // Save current Aether
        ListTag currentList = new ListTag();
        for (Map.Entry<ResourceLocation, Integer> entry : currentAether.entrySet()) {
            CompoundTag aspectNbt = new CompoundTag();
            aspectNbt.putString("Aspect", entry.getKey().toString());
            aspectNbt.putInt("Amount", entry.getValue());
            currentList.add(aspectNbt);
        }
        nbt.put("CurrentAether", currentList);

        // Save max Aether
        ListTag maxList = new ListTag();
        for (Map.Entry<ResourceLocation, Integer> entry : maxAether.entrySet()) {
            CompoundTag aspectNbt = new CompoundTag();
            aspectNbt.putString("Aspect", entry.getKey().toString());
            aspectNbt.putInt("Amount", entry.getValue());
            maxList.add(aspectNbt);
        }
        nbt.put("MaxAether", maxList);

        nbt.putLong("LastRecoveryTime", lastRecoveryTime);
        nbt.putDouble("TotalExpendedThisHour", totalExpendedThisHour);
        nbt.putLong("HourStartTime", hourStartTime);
        nbt.putBoolean("Initialized", initialized);

        return nbt;
    }

    public static AetherChunkData fromNbt(CompoundTag nbt) {
        Map<ResourceLocation, Integer> currentAether = new HashMap<>();
        Map<ResourceLocation, Integer> maxAether = new HashMap<>();

        // Load current Aether
        if (nbt.contains("CurrentAether", Tag.TAG_LIST)) {
            ListTag currentList = nbt.getList("CurrentAether", Tag.TAG_COMPOUND);
            for (int i = 0; i < currentList.size(); i++) {
                CompoundTag aspectNbt = currentList.getCompound(i);
                ResourceLocation aspectId = new ResourceLocation(aspectNbt.getString("Aspect"));
                int amount = aspectNbt.getInt("Amount");
                currentAether.put(aspectId, amount);
            }
        }

        // Load max Aether
        if (nbt.contains("MaxAether", Tag.TAG_LIST)) {
            ListTag maxList = nbt.getList("MaxAether", Tag.TAG_COMPOUND);
            for (int i = 0; i < maxList.size(); i++) {
                CompoundTag aspectNbt = maxList.getCompound(i);
                ResourceLocation aspectId = new ResourceLocation(aspectNbt.getString("Aspect"));
                int amount = aspectNbt.getInt("Amount");
                maxAether.put(aspectId, amount);
            }
        }

        return new AetherChunkData(
                // World ist set separately when the first chunk data is requested from AetherWorldState
                null,
                new ChunkPos(0, 0), // Position will be set by caller
                currentAether,
                maxAether,
                nbt.getLong("LastRecoveryTime"),
                nbt.getDouble("TotalExpendedThisHour"),
                nbt.getLong("HourStartTime")
        );
    }
}