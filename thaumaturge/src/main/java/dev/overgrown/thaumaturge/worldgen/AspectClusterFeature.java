package dev.overgrown.thaumaturge.worldgen;

import com.mojang.serialization.Codec;
import dev.overgrown.thaumaturge.block.aspect_clusters.AspectClusterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;

public class AspectClusterFeature extends Feature<AspectClusterFeatureConfig> {
    private static final Direction[] DIRECTIONS = Direction.values();

    public AspectClusterFeature(Codec<AspectClusterFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<AspectClusterFeatureConfig> context) {
        AspectClusterFeatureConfig config = context.config();
        WorldGenLevel world = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        BlockState clusterState = config.state();
        int placed = 0;

        for (int i = 0; i < config.tries(); i++) {
            BlockPos pos = origin.offset(
                    random.nextInt(config.spreadXZ() * 2 + 1) - config.spreadXZ(),
                    random.nextInt(config.spreadY() * 2 + 1) - config.spreadY(),
                    random.nextInt(config.spreadXZ() * 2 + 1) - config.spreadXZ()
            );

            // The position must be air (or water for waterlogged placement)
            BlockState existing = world.getBlockState(pos);
            if (!existing.isAir() && !existing.getFluidState().is(Fluids.WATER)) {
                continue;
            }

            // Shuffle directions for variety, then find a solid face to attach to
            Direction[] dirs = shuffleDirections(random);
            for (Direction dir : dirs) {
                // Check if the block in this direction is a solid full face
                BlockPos supportPos = pos.relative(dir);
                BlockState supportState = world.getBlockState(supportPos);
                Direction facing = dir.getOpposite(); // cluster faces away from support

                if (supportState.isFaceSturdy(world, supportPos, facing)) {
                    boolean waterlogged = world.getFluidState(pos).is(Fluids.WATER);
                    BlockState toPlace = clusterState
                            .setValue(AspectClusterBlock.FACING, facing)
                            .setValue(AspectClusterBlock.WATERLOGGED, waterlogged);
                    world.setBlock(pos, toPlace, 2);
                    placed++;
                    break;
                }
            }
        }

        return placed > 0;
    }

    private static Direction[] shuffleDirections(RandomSource random) {
        Direction[] dirs = DIRECTIONS.clone();
        for (int i = dirs.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Direction temp = dirs[i];
            dirs[i] = dirs[j];
            dirs[j] = temp;
        }
        return dirs;
    }
}
