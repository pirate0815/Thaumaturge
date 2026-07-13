package dev.overgrown.aspectslib.aether;

import net.minecraft.nbt.CompoundTag;

public class DeadZoneData {
    private final boolean permanent;
    private final long creationTime;

    public DeadZoneData(boolean permanent, long creationTime) {
        this.permanent = permanent;
        this.creationTime = creationTime;
    }

    public boolean isPermanent() {
        return permanent;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putBoolean("Permanent", permanent);
        nbt.putLong("CreationTime", creationTime);
        return nbt;
    }

    public static DeadZoneData fromNbt(CompoundTag nbt) {
        return new DeadZoneData(
                nbt.getBoolean("Permanent"),
                nbt.getLong("CreationTime")
        );
    }
}