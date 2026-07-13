package dev.overgrown.thaumaturge.block.faucet;

import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.networking.FaucetTransferVisualisation;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FaucetBlockEntity extends BlockEntity {

    private static class DummyRaycastEntity extends Entity {

        public static final DummyRaycastEntity INSTANCE = new DummyRaycastEntity();

        public DummyRaycastEntity() {
            super(EntityType.MARKER, null);
            this.setPosRaw(0.0,-Double.MAX_VALUE,0.0);
        }

        @Override
        public boolean isDescending() {
            return false;
        }

        @Override
        protected void defineSynchedData() {
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag nbt) {
            throw new AssertionError();
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag nbt) {
            throw new AssertionError();
        }
    }

    private static final int MAX_TRANSFER_AMOUNT = 4;
    private BlockPos target;
    private int updateTick;


    public FaucetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.FAUCET_BLOCK_ENTITY, pos, state);
        updateTick = this.level == null ? 0 : level.getRandom().nextInt(25);
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, FaucetBlockEntity blockEntity) {
        if (world.getBestNeighborSignal(pos) > 0) {return;}

        if (world.getGameTime() % 25 == blockEntity.updateTick) {
            blockEntity.updateTick = Math.toIntExact((world.getGameTime() + world.getRandom().nextInt(25)) % 25);
            if (blockEntity.target != null) {
                BlockEntity targetEntity = world.getBlockEntity(blockEntity.target);
                if (targetEntity instanceof AspectContainer target) {
                    BlockEntity sourceEntity = world.getBlockEntity(pos.relative(state.getValue(FaucetBlock.FACING)));
                    if (sourceEntity instanceof AspectContainer source && source.canReduceAspectLevels()) {
                        ClipContext context = new ClipContext(FaucetBlock.nozzlePos(pos, state), convert(blockEntity.target), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, DummyRaycastEntity.INSTANCE);
                        BlockHitResult blockHitResult = world.clip(context);

                        if (blockHitResult.getType() == HitResult.Type.ENTITY) {
                            return;
                        }

                        if (blockHitResult.getType() == HitResult.Type.BLOCK) {
                            if (!blockHitResult.getBlockPos().equals(blockEntity.target)) {
                                return;
                            }
                        }

                        Set<ResourceLocation> aspectSet = source.getAspects();
                        if (aspectSet.isEmpty()) {
                            return;
                        }

                        List<ResourceLocation> aspects = new ArrayList<>(aspectSet);
                        Collections.shuffle(aspects);

                        for (ResourceLocation aspect : aspects) {
                            int amount = Math.min(source.getReducibleAspectLevel(aspect), MAX_TRANSFER_AMOUNT);
                            amount = target.increaseAspectLevel(aspect, amount);
                            if (amount > 0) {
                                source.reduceAspectLevel(aspect, amount);
                                FaucetTransferVisualisation.sendToPlayer((ServerLevel) world, pos, blockEntity.target);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }



    private static Vec3 convert(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public void setTarget(BlockPos target) {
        this.target = target;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        if (target != null) {
            nbt.putLong("target", target.asLong());
        }
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        if (nbt.contains("target")) {
            target = BlockPos.of(nbt.getLong("target"));
        }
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
}
