package dev.overgrown.aspectslib.aether;

import dev.overgrown.aspectslib.aspects.data.AspectData;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class AetherAPI {

    /**
     * Checks if a spell can be cast at the given position with the specified aspect costs
     */
    public static boolean canCastSpell(ServerLevel world, BlockPos pos, AspectData cost) {
        return canCastSpell(world, new ChunkPos(pos), cost);
    }

    /**
     * Checks if a spell can be cast in the given chunk with the specified aspect costs
     */
    public static boolean canCastSpell(ServerLevel world, ChunkPos chunkPos, AspectData cost) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return false;
        }

        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);
        for (Object2IntMap.Entry<ResourceLocation> entry : cost.getMap().object2IntEntrySet()) {
            if (!aetherData.canHarvest(entry.getKey(), entry.getIntValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Harvests Aether for spell casting. Returns true if successful.
     */
    public static boolean castSpell(ServerLevel world, BlockPos pos, AspectData cost) {
        return castSpell(world, new ChunkPos(pos), cost);
    }

    /**
     * Harvests Aether for spell casting. Returns true if successful.
     */
    public static boolean castSpell(ServerLevel world, ChunkPos chunkPos, AspectData cost) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return false;
        }

        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);

        // First, check if we can harvest all required aspects
        for (Object2IntMap.Entry<ResourceLocation> entry : cost.getMap().object2IntEntrySet()) {
            if (!aetherData.canHarvest(entry.getKey(), entry.getIntValue())) {
                return false;
            }
        }

        // Then, harvest all aspects (transactional)
        boolean allHarvested = true;
        for (Object2IntMap.Entry<ResourceLocation> entry : cost.getMap().object2IntEntrySet()) {
            if (!aetherData.harvestAether(entry.getKey(), entry.getIntValue())) {
                allHarvested = false;
                break;
            }
        }

        return allHarvested;
    }

    public static boolean hasTotalAether(ServerLevel world, BlockPos pos, double requiredRU) {
        if (isDeadZone(world, pos)) {
            return false;
        }

        ChunkPos chunkPos = new ChunkPos(pos);
        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);

        double totalAether = 0;
        for (ResourceLocation aspectId : aetherData.getAspectIds()) {
            totalAether += aetherData.getCurrentAether(aspectId);
        }

        return totalAether >= requiredRU;
    }

    /**
     * Gets the current Aether level for a specific aspect at a position
     */
    public static int getAetherLevel(ServerLevel world, BlockPos pos, ResourceLocation aspectId) {
        return getAetherLevel(world, new ChunkPos(pos), aspectId);
    }

    /**
     * Gets the current Aether level for a specific aspect in a chunk
     */
    public static int getAetherLevel(ServerLevel world, ChunkPos chunkPos, ResourceLocation aspectId) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return 0;
        }

        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);
        return aetherData.getCurrentAether(aspectId);
    }

    /**
     * Gets the maximum Aether capacity for a specific aspect at a position
     */
    public static int getAetherCapacity(ServerLevel world, BlockPos pos, ResourceLocation aspectId) {
        return getAetherCapacity(world, new ChunkPos(pos), aspectId);
    }

    /**
     * Gets the maximum Aether capacity for a specific aspect in a chunk
     */
    public static int getAetherCapacity(ServerLevel world, ChunkPos chunkPos, ResourceLocation aspectId) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return 0;
        }

        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);
        return aetherData.getMaxAether(aspectId);
    }

    /**
     * Gets the Aether percentage (0.0 to 1.0) for a specific aspect at a position
     */
    public static double getAetherPercentage(ServerLevel world, BlockPos pos, ResourceLocation aspectId) {
        return getAetherPercentage(world, new ChunkPos(pos), aspectId);
    }

    /**
     * Gets the Aether percentage (0.0 to 1.0) for a specific aspect in a chunk
     */
    public static double getAetherPercentage(ServerLevel world, ChunkPos chunkPos, ResourceLocation aspectId) {
        if (AetherManager.isDeadZone(world, chunkPos)) {
            return 0.0;
        }

        AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);
        return aetherData.getAetherPercentage(aspectId);
    }

    /**
     * Checks if a position is in a dead zone
     */
    public static boolean isDeadZone(Level world, BlockPos pos) {
        return isDeadZone(world, new ChunkPos(pos));
    }

    /**
     * Checks if a chunk is a dead zone
     */
    public static boolean isDeadZone(Level world, ChunkPos chunkPos) {
        return AetherManager.isDeadZone(world, chunkPos);
    }

    /**
     * Checks if a dead zone is permanent
     */
    public static boolean isPermanentDeadZone(Level world, BlockPos pos) {
        return isPermanentDeadZone(world, new ChunkPos(pos));
    }

    /**
     * Checks if a dead zone is permanent
     */
    public static boolean isPermanentDeadZone(Level world, ChunkPos chunkPos) {
        DeadZoneData deadZoneData = AetherManager.getDeadZoneData(world, chunkPos);
        return deadZoneData != null && deadZoneData.isPermanent();
    }

    /**
     * Forces recovery of Aether at a position (useful for debugging or admin commands)
     */
    public static void forceRecovery(ServerLevel world, BlockPos pos) {
        forceRecovery(world, new ChunkPos(pos));
    }

    /**
     * Forces recovery of Aether in a chunk (useful for debugging or admin commands)
     */
    public static void forceRecovery(ServerLevel world, ChunkPos chunkPos) {
        if (!AetherManager.isDeadZone(world, chunkPos)) {
            AetherChunkData aetherData = AetherManager.getAetherData(world, chunkPos);
            aetherData.recoverAether();
        }
    }

    /**
     * Creates a temporary dead zone at the specified position
     */
    public static void createTemporaryDeadZone(Level world, BlockPos pos) {
        createTemporaryDeadZone(world, new ChunkPos(pos));
    }

    /**
     * Creates a temporary dead zone in the specified chunk
     */
    public static void createTemporaryDeadZone(Level world, ChunkPos chunkPos) {
        AetherManager.markAsDeadZone(world, chunkPos, new DeadZoneData(false, world.getGameTime()));
    }

    /**
     * Creates a permanent dead zone at the specified position
     */
    public static void createPermanentDeadZone(Level world, BlockPos pos) {
        createPermanentDeadZone(world, new ChunkPos(pos));
    }

    /**
     * Creates a permanent dead zone in the specified chunk
     */
    public static void createPermanentDeadZone(Level world, ChunkPos chunkPos) {
        AetherManager.markAsDeadZone(world, chunkPos, new DeadZoneData(true, world.getGameTime()));
    }

    /**
     * Removes a dead zone at the specified position
     */
    public static void removeDeadZone(Level world, BlockPos pos) {
        removeDeadZone(world, new ChunkPos(pos));
    }

    /**
     * Removes a dead zone in the specified chunk
     */
    public static void removeDeadZone(Level world, ChunkPos chunkPos) {
        AetherManager.removeDeadZone(world, chunkPos);
    }
}