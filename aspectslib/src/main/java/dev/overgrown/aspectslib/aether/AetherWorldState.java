package dev.overgrown.aspectslib.aether;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class AetherWorldState extends SavedData {
    private final Map<ChunkPos, AetherChunkData> chunkData = new HashMap<>();
    private final Map<ChunkPos, DeadZoneData> deadZones = new HashMap<>();
    private Level world;

    public AetherWorldState() {
        super();
    }

    public AetherChunkData getOrCreateChunkData(ChunkPos chunkPos, Level world) {
        // Ensure that on first request of a chunk, the world reference is set for all chunks loaded from disk
        if (this.world == null) {
            this.world = world;
            for (AetherChunkData aetherChunkData : chunkData.values()) {
                aetherChunkData.setWorld(this.world);
            }
        }
        return chunkData.computeIfAbsent(chunkPos, pos -> {
            AetherChunkData data = new AetherChunkData(world, pos);
            setDirty();
            return data;
        });
    }

    public void markAsDeadZone(ChunkPos chunkPos, DeadZoneData data) {
        chunkData.remove(chunkPos);
        deadZones.put(chunkPos, data);
        setDirty();
    }

    public void removeDeadZone(ChunkPos chunkPos) {
        deadZones.remove(chunkPos);
        setDirty();
    }

    public boolean isDeadZone(ChunkPos chunkPos) {
        return deadZones.containsKey(chunkPos);
    }

    public DeadZoneData getDeadZoneData(ChunkPos chunkPos) {
        return deadZones.get(chunkPos);
    }

    public Collection<AetherChunkData> getAllChunkData() {
        return chunkData.values();
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        // Save chunk data
        ListTag chunkDataList = new ListTag();
        for (Map.Entry<ChunkPos, AetherChunkData> entry : chunkData.entrySet()) {
            if (!entry.getValue().isEmpty()) { // Only save non-empty data
                CompoundTag chunkNbt = new CompoundTag();
                chunkNbt.putLong("Pos", entry.getKey().toLong());
                chunkNbt.put("Data", entry.getValue().toNbt());
                chunkDataList.add(chunkNbt);
            }
        }
        nbt.put("ChunkData", chunkDataList);

        // Save dead zones
        ListTag deadZoneList = new ListTag();
        for (Map.Entry<ChunkPos, DeadZoneData> entry : deadZones.entrySet()) {
            CompoundTag deadZoneNbt = new CompoundTag();
            deadZoneNbt.putLong("Pos", entry.getKey().toLong());
            deadZoneNbt.put("DeadZoneData", entry.getValue().toNbt());
            deadZoneList.add(deadZoneNbt);
        }
        nbt.put("DeadZones", deadZoneList);

        return nbt;
    }

    public static AetherWorldState fromNbt(CompoundTag nbt) {
        AetherWorldState state = new AetherWorldState();

        // Load chunk data
        if (nbt.contains("ChunkData", Tag.TAG_LIST)) {
            ListTag chunkDataList = nbt.getList("ChunkData", Tag.TAG_COMPOUND);
            for (int i = 0; i < chunkDataList.size(); i++) {
                CompoundTag chunkNbt = chunkDataList.getCompound(i);
                ChunkPos pos = new ChunkPos(chunkNbt.getLong("Pos"));
                AetherChunkData data = AetherChunkData.fromNbt(chunkNbt.getCompound("Data"));
                state.chunkData.put(pos, data);
            }
        }

        // Load dead zones
        if (nbt.contains("DeadZones", Tag.TAG_LIST)) {
            ListTag deadZoneList = nbt.getList("DeadZones", Tag.TAG_COMPOUND);
            for (int i = 0; i < deadZoneList.size(); i++) {
                CompoundTag deadZoneNbt = deadZoneList.getCompound(i);
                ChunkPos pos = new ChunkPos(deadZoneNbt.getLong("Pos"));
                DeadZoneData data = DeadZoneData.fromNbt(deadZoneNbt.getCompound("DeadZoneData"));
                state.deadZones.put(pos, data);
            }
        }

        return state;
    }
}