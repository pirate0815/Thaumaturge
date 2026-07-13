package dev.overgrown.aspectslib.aether;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.ArrayList;
import java.util.List;

public class AetherEvents {

    public static void initialize() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            AetherManager.setServer(server);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Process Aether recovery every 5 seconds (100 ticks) for performance
            if (server.getTickCount() % 100 == 0) {
                processAetherRecovery(server);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            AetherManager.saveAllData();
        });
    }

    private static void processAetherRecovery(MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            // Only process loaded chunks for performance
            List<LevelChunk> loadedChunks = getLoadedChunks(world);

            for (LevelChunk chunk : loadedChunks) {
                ChunkPos chunkPos = chunk.getPos();
                AetherChunkData chunkData = AetherManager.getAetherData(world, chunkPos);
                chunkData.recoverAether();
            }
        }
    }

    private static List<LevelChunk> getLoadedChunks(ServerLevel world) {
        List<LevelChunk> chunks = new ArrayList<>();
        ServerChunkCache chunkManager = world.getChunkSource();

        for (ServerPlayer player : world.players()) {
            ChunkPos chunkPos = player.chunkPosition();
            LevelChunk chunk = chunkManager.getChunkNow(chunkPos.x, chunkPos.z);
            if (chunk != null && !chunks.contains(chunk)) {
                chunks.add(chunk);
            }
        }

        return chunks;
    }
}