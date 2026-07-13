package dev.overgrown.thaumaturge.block.vessel;

import dev.overgrown.aspectslib.aspects.api.AspectsAPI;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.thaumaturge.util.AspectMap;
import dev.overgrown.thaumaturge.util.Corruption;
import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.data_generator.ModItemTags;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import dev.overgrown.thaumaturge.recipe.VesselRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class VesselBlockEntity extends BlockEntity implements AspectContainer {
    public final static int MAX_SLUDGE_AMOUNT = 96;
    private final static float SLUDGE_CHANCE = 0.10f;

    private final AspectMap aspects = new AspectMap();
    private final AspectMap sludgeAspects = new AspectMap();

    // Temperature
    //  4 - Soul Fire
    //  3 - Lava
    //  2 - Fire
    //  1 - Torch
    //  0 - Ambient
    // -1 - Snow, Ice
    // -2 - Blue Ice
    private int temperature = 0;

    private int processTime = 0;
    private ItemStack processItems = ItemStack.EMPTY;
    private int tickOffset;

    public VesselBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.VESSEL_BLOCK_ENTITY, pos, state);
        tickOffset = Math.abs(pos.getX() + pos.getY() + pos.getZ()) % 20;
    }


    public static void serverTick(Level world, BlockPos pos, BlockState state, VesselBlockEntity blockEntity) {
        ServerLevel serverWorld = (ServerLevel) world;

        // Check if water level is 0 and there are aspects
        int waterLevel = state.getValue(VesselBlock.WATER_LEVEL);
        if (waterLevel == 0 && !blockEntity.aspects.isEmpty()) {
            blockEntity.convertAspectsToVitium(serverWorld, pos);
        }

        if (blockEntity.isBoiling() && waterLevel > 0) {
            if (world.getGameTime() % 10 == 0) {
                ((ServerLevel) world).sendParticles(ParticleTypes.BUBBLE_POP,
                        pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                        1, 0.1, 0.0, 0.1, 0.05);
            }

            blockEntity.processTime++;
            if (blockEntity.processTime >= 20) {
                blockEntity.processTime = 0;
                if (blockEntity.sludgeAspects.getTotalAspectLevel() < MAX_SLUDGE_AMOUNT) {
                    blockEntity.processItemForAspects(serverWorld);
                }
            }
        }

        // Process Aspect Reaction
        if (world.getGameTime() % 20 == blockEntity.tickOffset && waterLevel > 0) {
            blockEntity.aspectReaction(serverWorld);
        }
    }

    protected void convertAspectsToVitium(ServerLevel world, BlockPos pos) {
        // Calculate total aspects
        int totalAspects = this.aspects.getTotalAspectLevel() + sludgeAspects.getTotalAspectLevel();

        if (totalAspects == 0) {
            return;
        }

        Corruption.addCorruption(world, pos, totalAspects);

        // Clear aspects from vessel
        this.aspects.clear();
        this.sludgeAspects.clear();

        // Reset boiling state and process time
        this.processTime = 0;

        // Visual and sound effects
        world.sendParticles(ParticleTypes.SMOKE,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                10, 0.2, 0.2, 0.2, 0.0);
        world.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH,
                SoundSource.BLOCKS, 1.0f, 1.0f);

        setChanged();
        syncToClient();
    }

    public void processItemForAspects(ServerLevel world) {

        if (processItems == ItemStack.EMPTY) return;

        AspectData aspectData = AspectsAPI.getAspectData(processItems);
        if (!aspectData.isEmpty()) {
            boolean noSludge = processItems.is(ModItemTags.VESSEL_NO_SLUDGE);
            for (var entry : aspectData.getMap().object2IntEntrySet()) {
                int totalAmount = entry.getIntValue();
                if (noSludge) {
                    aspects.modifyAspectLevel(entry.getKey(), totalAmount);
                } else {
                    float sludgeAmountFloat = totalAmount * SLUDGE_CHANCE;
                    int sludgeAmountInteger = (int) sludgeAmountFloat;
                    if (world.getRandom().nextFloat() < (sludgeAmountFloat - (float) sludgeAmountInteger)) {
                        sludgeAmountInteger = sludgeAmountInteger + 1;
                    }
                    int aspectAmountInteger = totalAmount - sludgeAmountInteger;
                    aspects.modifyAspectLevel(entry.getKey(), aspectAmountInteger);
                    sludgeAspects.modifyAspectLevel(entry.getKey(), sludgeAmountInteger);
                }
            }
            if (processItems.getCount() <= 1) {
                processItems = ItemStack.EMPTY;
            } else {
                processItems.shrink(1);
            }
        } else {
            ItemEntity itemEntity = new ItemEntity(world, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, processItems.copy());
            world.addFreshEntity(itemEntity);
            processItems = ItemStack.EMPTY;
        }
        setChanged();
        syncToClient();
    }

    public ItemStack addItem(ItemStack stack) {
        Level world = getLevel();
        if (world == null) return stack;

        boolean isCatalyst = world.getRecipeManager()
                .getAllRecipesFor(VesselRecipe.Type.INSTANCE)
                .stream()
                .anyMatch(recipe -> ItemStack.isSameItem(recipe.getCatalyst(), stack));

        if (isCatalyst) {
            boolean recipeMatched = tryCraftWithCatalystDropped(stack);
            if (recipeMatched) {
                if (stack.getCount() < 1) {
                    return ItemStack.EMPTY;
                } else {
                    return stack.copyWithCount(stack.getCount()-1);
                }
            }
        }

        if (ItemStack.isSameItemSameTags(stack, processItems)) {
            int sizeChange = Math.min(processItems.getMaxStackSize() - processItems.getCount(), stack.getCount());
            if (sizeChange > 0) {
                processItems.grow(sizeChange);
                int newSizeStack = stack.getCount() - sizeChange;
                return newSizeStack > 0 ? stack.copyWithCount(newSizeStack) : ItemStack.EMPTY;
            }
        } else if (processItems == ItemStack.EMPTY) {
            processItems = stack.copy();
            return ItemStack.EMPTY;
        }
        return stack;
    }



    public boolean tryCraftWithCatalystDropped(ItemStack catalystStack) {
        Level world = getLevel();
        if (world == null) return false;
        if (sludgeAspects.getTotalAspectLevel() >= MAX_SLUDGE_AMOUNT) {return false;}

        boolean shouldConsume = tryCraftWithCatalyst(catalystStack);
        if (!shouldConsume && world.getRecipeManager()
                .getAllRecipesFor(VesselRecipe.Type.INSTANCE)
                .stream()
                .anyMatch(recipe -> ItemStack.isSameItem(recipe.getCatalyst(), catalystStack) &&
                        recipe.getAspects().entrySet().stream()
                                .allMatch(entry -> aspects.getAspectLevel(entry.getKey()) >= entry.getValue()))) {
            ItemEntity catalystEntity = new ItemEntity(world, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, catalystStack.copy());
            world.addFreshEntity(catalystEntity);
            return true;
        }
        return shouldConsume;
    }

    public boolean tryCraftWithCatalyst(ItemStack catalystStack) {
        Level world = getLevel();
        if (world == null) return false;
        if (sludgeAspects.getTotalAspectLevel() >= MAX_SLUDGE_AMOUNT) {return false;}

        Optional<VesselRecipe> match = world.getRecipeManager()
                .getAllRecipesFor(VesselRecipe.Type.INSTANCE)
                .stream()
                .filter(recipe -> ItemStack.isSameItem(recipe.getCatalyst(), catalystStack))
                .filter(recipe -> recipe.getAspects().entrySet().stream()
                        .allMatch(entry -> aspects.getAspectLevel(entry.getKey()) >= entry.getValue()))
                .findFirst();

        if (match.isPresent()) {
            VesselRecipe recipe = match.get();

            recipe.getAspects().forEach((aspect, amount) -> {
                aspects.modifyAspectLevel(aspect, -amount);
            });

            ItemStack output = recipe.getResultItem(world.registryAccess()).copy();
            ItemEntity result = new ItemEntity(world, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, output);
            world.addFreshEntity(result);

            BlockState state = world.getBlockState(worldPosition);
            if (state.getBlock() instanceof VesselBlock && world.random.nextFloat() < 0.3f) {
                int waterLevel = state.getValue(VesselBlock.WATER_LEVEL);
                if (waterLevel > 0) {
                    world.setBlockAndUpdate(worldPosition, state.setValue(VesselBlock.WATER_LEVEL, waterLevel - 1));
                }
            }

            setChanged();
            syncToClient();
            return recipe.consumesCatalyst();
        }
        return false;
    }

    protected void aspectReaction(ServerLevel world) {

        List<AspectReaction> reactions = ((AspectReactionHolder.Provider) world.getServer()).
                thaumaturge$getAspectReactionHolder().getPossibleReactions(temperature, aspects);

        if (reactions.isEmpty()) return;

        var reaction = reactions.get(world.getRandom().nextInt(reactions.size()));

        for (var input : reaction.input) {
            aspects.modifyAspectLevel(input, -1);
        }
        for (var output : reaction.output) {
            aspects.modifyAspectLevel(output, 1);
        }
        setChanged();
        syncToClient();
    }


    @Override
    public Set<ResourceLocation> getAspects() {
        return aspects.getAspects();
    }

    @Override
    public int getAspectLevel(@NotNull ResourceLocation aspect) {
        return aspects.getAspectLevel(aspect);
    }

    @Override
    public @Nullable Integer getDesiredAspectLeve(@NotNull ResourceLocation aspect) {
        return null;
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
        aspects.modifyAspectLevel(aspect, -amount);
        setChanged();
        syncToClient();
    }

    @Override
    public int increaseAspectLevel(@NotNull ResourceLocation aspect, int amount) {
        aspects.modifyAspectLevel(aspect, amount);
        setChanged();
        syncToClient();
        return amount;

    }

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
        setChanged();
    }

    public int getTemperature() {
        return temperature;
    }

    public boolean isBoiling() {
        return temperature > 1;
    }

    @Override
    public void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);

        nbt.put("ProcessItems", processItems.save(new CompoundTag()));

        CompoundTag aspectsNbt = aspects.toCompound();
        nbt.put("Aspects", aspectsNbt);
        CompoundTag sludgeAspectsNbt = sludgeAspects.toCompound();
        nbt.put("SludgeAspects", sludgeAspectsNbt);
        nbt.putInt("Temperature", temperature);
        nbt.putInt("ProcessTime", processTime);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        processItems = nbt.contains("ProcessItems") ? ItemStack.of(nbt.getCompound("ProcessItems")) : ItemStack.EMPTY;

        CompoundTag aspectsNbt = nbt.getCompound("Aspects");
        aspects.fromNbt(aspectsNbt);

        CompoundTag sludgeAspectsNbt = nbt.getCompound("SludgeAspects");
        sludgeAspects.fromNbt(sludgeAspectsNbt);

        temperature = nbt.getInt("Temperature");
        processTime = nbt.getInt("ProcessTime");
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

    public int getSludgeAmount() {
        return sludgeAspects.getTotalAspectLevel();
    }

    public Optional<ItemStack> removeItemStack() {
        if (processItems == ItemStack.EMPTY) return Optional.empty();
        ItemStack itemStack = processItems;
        processItems = ItemStack.EMPTY;
        setChanged();
        syncToClient();
        return Optional.ofNullable(itemStack);
    }

    public AspectMap removeSludge() {
        AspectMap map = new AspectMap();
        for (ResourceLocation aspect : aspects.getAspects()) {
            int amount = sludgeAspects.getAspectLevel(aspect);
            int delta = amount / 3;
            map.setAspectLevel(aspect, amount);
            sludgeAspects.modifyAspectLevel(aspect, -delta);
        }
        setChanged();
        syncToClient();
        return map;
    }
}