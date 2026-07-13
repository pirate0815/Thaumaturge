package dev.overgrown.thaumaturge.block.jar;

import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class JarBlockEntity extends BlockEntity implements AspectContainer {

    private static final int MAX_ASPECT_LEVEL = 250;

    private @Nullable ResourceLocation aspect;
    private int currentLevel;
    private boolean sealed;

    public JarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.JAR_BLOCK_ENTITY, pos, state);
        aspect = null;
        currentLevel = 0;
        sealed = false;
    }


    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        if (aspect != null) {
            nbt.putString("Aspect", aspect.toString());
        }
        nbt.putInt("Level", currentLevel);
        nbt.putBoolean("Sealed", sealed);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        aspect = nbt.contains("Aspect") ? ResourceLocation.tryParse(nbt.getString("Aspect")) : null;
        currentLevel = nbt.getInt("Level");
        sealed = nbt.getBoolean("Sealed");
    }

    private boolean matchesAspect(ResourceLocation aspect) {
        if (this.aspect != null) {
            return this.aspect.equals(aspect);
        }
        return false;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag nbt = new CompoundTag();
        this.saveAdditional(nbt);
        return nbt;
    }


    @Override
    public Set<ResourceLocation> getAspects() {
        return aspect != null ? Set.of(aspect) : Set.of();
    }

    @Override
    public int getAspectLevel(@NotNull ResourceLocation aspect) {
        if (matchesAspect(aspect)) {
            return currentLevel;
        }
        return 0;
    }

    @Override
    public @Nullable Integer getDesiredAspectLeve(@NotNull ResourceLocation aspect) {
        return matchesAspect(aspect) ? MAX_ASPECT_LEVEL : 0;
    }

    @Override
    public boolean canReduceAspectLevels() {
        return true;
    }

    @Override
    public int getReducibleAspectLevel(@NotNull ResourceLocation aspect) {
        return getAspectLevel(aspect);
    }

    @Override
    public void reduceAspectLevel(@NotNull ResourceLocation aspect, int amount) {
        if (matchesAspect(aspect)) {
            currentLevel = currentLevel - amount;
            if (currentLevel <= 0 && !sealed) {
                currentLevel = 0;
                this.aspect = null;
            }
            syncToClient();
            setChanged();
        }
    }

    @Override
    public int increaseAspectLevel(@NotNull ResourceLocation aspect, int amount) {
        if(this.aspect == null) {
            this.aspect = aspect;
            this.currentLevel = Math.min(amount, MAX_ASPECT_LEVEL);
            syncToClient();
            setChanged();
            return this.currentLevel;
        } else {
            if (this.aspect.equals(aspect)) {
                int newLevel = Math.min(this.currentLevel + amount, MAX_ASPECT_LEVEL);
                int change = newLevel - this.currentLevel;
                this.currentLevel = newLevel;
                syncToClient();
                setChanged();
                return change;
            }
        }
        return 0;
    }

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public int comparatorLevel() {
        return (currentLevel *15) / MAX_ASPECT_LEVEL;
    }

    public int getAspectLevel() {
        return currentLevel;
    }

    public int getAspectMaxLevel() {
        return MAX_ASPECT_LEVEL;
    }

    public boolean seal() {
        if (!sealed && aspect != null) {
            sealed = true;
            setChanged();
            syncToClient();
            return true;
        }
        return false;
    }

    public boolean unseal() {
        if (sealed) {
            sealed = false;
            if (currentLevel == 0) {
                aspect = null;
            }
            setChanged();
            syncToClient();
            return true;
        }
        return false;
    }

    public @Nullable ResourceLocation getAspect() {
        return aspect;
    }

    public boolean isSealed() {
        return sealed;
    }
}
