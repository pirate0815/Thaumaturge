package dev.overgrown.thaumaturge.block.rubico;

import dev.overgrown.aspectslib.aether.AetherChunkData;
import dev.overgrown.aspectslib.aether.AetherManager;
import dev.overgrown.thaumaturge.util.Corruption;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class RubicoBlock extends Block {
    public RubicoBlock(Properties settings) {
        super(settings);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {

        AetherChunkData aetherChunkData = AetherManager.getAetherData(world, new ChunkPos(pos));
        var list = aetherChunkData.getAspectIds().stream().toList();
        if (!list.isEmpty()) {
            int index = random.nextInt(list.size());
            ResourceLocation aspect = list.get(index);
            if (!aspect.equals(Corruption.VITIUM_ID)) {
                aetherChunkData.modifyAspectLevel(aspect, -1);
            }
        }

        if (random.nextInt(5) == 0) {
            BlockPos targetPos = pos.offset(random.nextInt(-2, 2), random.nextInt(-2, 2), random.nextInt(-2, 2));
            if (world.areEntitiesLoaded(new ChunkPos(targetPos).toLong())) {
                BlockState targetBlockState = world.getBlockState(targetPos);
                Optional<BlockState> futureBlockState = Corruption.getCorruptedVersion(targetBlockState);
                futureBlockState.ifPresent(blockState -> world.setBlockAndUpdate(targetPos, blockState));
            }
        }
    }
}
