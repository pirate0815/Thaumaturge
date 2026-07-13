package dev.overgrown.thaumaturge.block.faucet;

import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FaucetBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private final static VoxelShape SHAPE_NORTH = Block.box(6, 6, 0, 10, 10, 5);
    private final static VoxelShape SHAPE_SOUTH = Block.box(6, 6, 11, 10, 10, 16);
    private final static VoxelShape SHAPE_WEST = Block.box(0, 6, 6, 5, 10, 10);
    private final static VoxelShape SHAPE_EAST = Block.box(11, 6, 6, 16, 10, 10);

    public FaucetBlock(Properties settings) {
        super(settings);
        registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
    }


    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {builder.add(FACING);}

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FaucetBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return world.isClientSide ? null : createTickerHelper(type, ModBlocks.FAUCET_BLOCK_ENTITY, FaucetBlockEntity::serverTick);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        switch (state.getValue(FACING)) {
            case SOUTH -> {return SHAPE_SOUTH;}
            case WEST -> {return SHAPE_WEST;}
            case EAST -> {return SHAPE_EAST;}
            default -> {return SHAPE_NORTH;}
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        for(Direction direction : ctx.getNearestLookingDirections()) {
            BlockState blockState = this.defaultBlockState();
            if (direction.getAxis() != Direction.Axis.Y) {
                if (canPlaceAt(ctx.getLevel(), ctx.getClickedPos(), direction)) {
                    return blockState.setValue(FACING, direction);
                }
            }

        }
        return null;
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        super.neighborChanged(state, world, pos, sourceBlock, sourcePos, notify);
        if (!canSurvive(state, world, pos) && (!world.isClientSide)) {
            world.destroyBlock(pos, true);

        }
    }

    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return canPlaceAt(world, pos, state.getValue(FACING));
    }

    public static boolean canPlaceAt(LevelReader world, BlockPos pos, Direction direction) {
        BlockEntity entity = world.getBlockEntity(pos.relative(direction));
        return entity instanceof AspectContainer aspectContainer && aspectContainer.canReduceAspectLevels();
    }

    public static Vec3 nozzlePos(BlockPos pos, BlockState state) {
        switch (state.getValue(FACING)) {
            case SOUTH -> {return new Vec3(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.75);}
            case WEST -> {return new Vec3(pos.getX() + 0.25, pos.getY() + 0.25, pos.getZ() + 0.5);}
            case EAST -> {return new Vec3(pos.getX() + 0.75, pos.getY() + 0.25, pos.getZ() + 0.5);}
            default -> {return new Vec3(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.25);}
        }
    }
}
