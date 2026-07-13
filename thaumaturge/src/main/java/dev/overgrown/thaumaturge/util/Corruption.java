package dev.overgrown.thaumaturge.util;

import dev.overgrown.aspectslib.AspectsLib;
import dev.overgrown.aspectslib.aether.AetherChunkData;
import dev.overgrown.aspectslib.aether.AetherManager;
import dev.overgrown.thaumaturge.data_generator.ModBlockTags;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

public class Corruption {

    private static final float SCALE = 0.5f;
    public static final ResourceLocation VITIUM_ID = AspectsLib.identifier("vitium");

    private static final int VITIUM_START_RUBIO_SPREAD = 100;
    private static final int VITIUM_PER_BLOCK = 20;


    public static void addCorruption(ServerLevel world, BlockPos pos, int amount) {
        AetherChunkData aetherChunkData = AetherManager.getAetherData(world, new ChunkPos(pos));
        int vititumLevel = aetherChunkData.getCurrentAether(VITIUM_ID) + (int) (amount * SCALE);

        RandomSource random = world.getRandom();
        while (vititumLevel > VITIUM_START_RUBIO_SPREAD) {
            vititumLevel = vititumLevel - 1;

            BlockPos target = new BlockPos(
                    pos.getX() + random.nextInt(-3, 3),
                    pos.getY() + random.nextInt(-3, 3),
                    pos.getZ() + random.nextInt(-3, 3));

            if (world.areEntitiesLoaded(new ChunkPos(target).toLong()) && (world.getMinBuildHeight() <= pos.getY() && pos.getY() <= world.getMaxBuildHeight())) {
                BlockState currentState = world.getBlockState(target);
                Optional<BlockState> futureState = getCorruptedVersion(currentState);
                if (futureState.isPresent()) {
                    world.setBlockAndUpdate(target, futureState.get());
                    vititumLevel = vititumLevel - VITIUM_PER_BLOCK;
                }
            }

        }
        aetherChunkData.setAspectLevel(VITIUM_ID, vititumLevel);
    }

    public static Optional<BlockState> getCorruptedVersion(BlockState state) {
        if (state.is(ModBlockTags.RUBICO_ROCK_REPLACABLE)) return Optional.ofNullable(ModBlocks.RUBICO_ROCK.defaultBlockState());
        if (state.is(ModBlockTags.RUBICO_SAND_REPLACABLE)) return Optional.ofNullable(ModBlocks.RUBICO_SAND.defaultBlockState());

        return Optional.empty();
    }
}