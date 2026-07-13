package dev.overgrown.aspectslib.aether;

import com.google.gson.JsonElement;
import dev.overgrown.aspectslib.AspectsLib;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.DimensionDataStorage;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AetherManager extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {
    private static final Map<ResourceLocation, AetherConfig> DIMENSION_CONFIGS = new ConcurrentHashMap<>();
    private static final Map<ChunkPos, AetherChunkData> CHUNK_CACHE = new ConcurrentHashMap<>();
    private static MinecraftServer server;

    public AetherManager() {
        super(AspectsLib.GSON, "aether_config");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        DIMENSION_CONFIGS.clear();
        CHUNK_CACHE.clear();

        prepared.forEach((id, json) -> {
            try {
                AetherConfig config = AspectsLib.GSON.fromJson(json, AetherConfig.class);
                DIMENSION_CONFIGS.put(id, config);
                AspectsLib.LOGGER.debug("Loaded Aether config for dimension: {}", id);
            } catch (Exception e) {
                AspectsLib.LOGGER.error("Failed to load Aether config {}: {}", id, e.getMessage());
            }
        });

        AspectsLib.LOGGER.info("Loaded {} Aether dimension configurations", DIMENSION_CONFIGS.size());
    }

    public static void setServer(MinecraftServer server) {
        AetherManager.server = server;
    }

    public static AetherChunkData getAetherData(ServerLevel world, ChunkPos chunkPos) {
        AetherWorldState worldState = getWorldState(world);
        return worldState.getOrCreateChunkData(chunkPos, world);
    }

    public static void markAsDeadZone(Level world, ChunkPos chunkPos, DeadZoneData data) {
        if (world.isClientSide()) return;

        ServerLevel serverWorld = (ServerLevel) world;
        AetherWorldState worldState = getWorldState(serverWorld);
        worldState.markAsDeadZone(chunkPos, data);
        CHUNK_CACHE.remove(chunkPos);
    }

    public static void removeDeadZone(Level world, ChunkPos chunkPos) {
        if (world.isClientSide()) return;

        ServerLevel serverWorld = (ServerLevel) world;
        AetherWorldState worldState = getWorldState(serverWorld);
        worldState.removeDeadZone(chunkPos);
    }

    public static boolean isDeadZone(Level world, ChunkPos chunkPos) {
        if (world.isClientSide()) {
            return false;
        }

        ServerLevel serverWorld = (ServerLevel) world;
        AetherWorldState worldState = getWorldState(serverWorld);
        return worldState.isDeadZone(chunkPos);
    }

    public static DeadZoneData getDeadZoneData(Level world, ChunkPos chunkPos) {
        if (world.isClientSide()) return null;

        ServerLevel serverWorld = (ServerLevel) world;
        AetherWorldState worldState = getWorldState(serverWorld);
        return worldState.getDeadZoneData(chunkPos);
    }

    private static AetherWorldState getWorldState(ServerLevel world) {
        DimensionDataStorage persistentStateManager = world.getDataStorage();
        return persistentStateManager.computeIfAbsent(
                AetherWorldState::fromNbt,
                AetherWorldState::new,
                "aspectslib_aether"
        );
    }

    public static Collection<AetherChunkData> getAllChunkData(Level world) {
        if (world.isClientSide()) return CHUNK_CACHE.values();

        ServerLevel serverWorld = (ServerLevel) world;
        AetherWorldState worldState = getWorldState(serverWorld);
        return worldState.getAllChunkData();
    }

    public static void saveAllData() {
        if (server != null) {
            for (ServerLevel world : server.getAllLevels()) {
                AetherWorldState worldState = getWorldState(world);
                worldState.setDirty();
            }
        }
    }

    // ========== CONFIGURATION GETTER METHODS ==========

    /**
     * Gets the Aether recovery rate for the specified world
     * @param world The world to get the recovery rate for
     * @return The recovery rate in RU per day
     */
    public static double getRecoveryRate(Level world) {
        ResourceLocation dimensionId = world.dimension().location();
        AetherConfig config = DIMENSION_CONFIGS.get(dimensionId);
        return config != null ? config.recoveryRate : 1.0;
    }

    /**
     * Gets the permanent dead zone threshold for the specified world
     * @param world The world to get the threshold for
     * @return The RU threshold for permanent dead zones
     */
    public static int getPermanentDeadZoneThreshold(Level world) {
        ResourceLocation dimensionId = world.dimension().location();
        AetherConfig config = DIMENSION_CONFIGS.get(dimensionId);
        return config != null ? config.permanentDeadZoneThreshold : 10000;
    }

    /**
     * Gets the temporary dead zone recovery threshold for the specified world
     * @param world The world to get the threshold for
     * @return The recovery threshold as a percentage (0.0 to 1.0)
     */
    public static double getTemporaryDeadZoneRecoveryThreshold(Level world) {
        ResourceLocation dimensionId = world.dimension().location();
        AetherConfig config = DIMENSION_CONFIGS.get(dimensionId);
        return config != null ? config.temporaryDeadZoneRecoveryThreshold : 0.1;
    }

    /**
     * Gets the chunk volume for Aether calculations
     * @param world The world to get the volume for
     * @return The volume of a chunk in cubic meters
     */
    public static int getChunkVolume(Level world) {
        ResourceLocation dimensionId = world.dimension().location();
        AetherConfig config = DIMENSION_CONFIGS.get(dimensionId);
        return config != null ? config.chunkVolume : (16 * 16 * 256); // Default chunk volume
    }

    /**
     * Gets the Aether configuration for a specific dimension
     * @param dimensionId The dimension identifier
     * @return The Aether configuration, or null if not found
     */
    public static AetherConfig getDimensionConfig(ResourceLocation dimensionId) {
        return DIMENSION_CONFIGS.get(dimensionId);
    }

    /**
     * Checks if a dimension has custom Aether configuration
     * @param dimensionId The dimension identifier
     * @return True if the dimension has custom configuration
     */
    public static boolean hasDimensionConfig(ResourceLocation dimensionId) {
        return DIMENSION_CONFIGS.containsKey(dimensionId);
    }

    /**
     * Gets all registered dimension configurations
     * @return A map of all dimension configurations
     */
    public static Map<ResourceLocation, AetherConfig> getAllDimensionConfigs() {
        return new ConcurrentHashMap<>(DIMENSION_CONFIGS);
    }

    @Override
    public ResourceLocation getFabricId() {
        return AspectsLib.identifier("aether");
    }

    // Aether configuration per dimension
    public static class AetherConfig {
        public double recoveryRate = 1.0; // RU per day
        public int permanentDeadZoneThreshold = 10000;
        public double temporaryDeadZoneRecoveryThreshold = 0.1; // 10% of capacity
        public int chunkVolume = 16 * 16 * 256; // Default chunk volume

        public AetherConfig() {}

        public AetherConfig(double recoveryRate, int permanentDeadZoneThreshold, double temporaryDeadZoneRecoveryThreshold, int chunkVolume) {
            this.recoveryRate = recoveryRate;
            this.permanentDeadZoneThreshold = permanentDeadZoneThreshold;
            this.temporaryDeadZoneRecoveryThreshold = temporaryDeadZoneRecoveryThreshold;
            this.chunkVolume = chunkVolume;
        }
    }
}