package dev.overgrown.thaumaturge.block.vessel;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.item.alchemical_sludge_bottle.AlchemicalSludgeBottleItem;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Optional;

@SuppressWarnings("deprecation")
public class VesselBlock extends BaseEntityBlock {
    public static final IntegerProperty WATER_LEVEL = IntegerProperty.create("water_level", 0, 3);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    public VesselBlock(Properties settings) {
        super(settings);
        registerDefaultState(getStateDefinition().any().setValue(WATER_LEVEL, 0));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATER_LEVEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VesselBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return world.isClientSide ? null : createTickerHelper(type, ModBlocks.VESSEL_BLOCK_ENTITY, VesselBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (stack.is(Items.DEBUG_STICK) && !world.isClientSide) {
            ServerLevel serverWorld = (ServerLevel) world;
            AspectReactionHolder.Provider reactionProvider = (AspectReactionHolder.Provider) serverWorld.getServer();
            AspectReactionHolder reactionHolder = reactionProvider.thaumaturge$getAspectReactionHolder();
            Thaumaturge.LOGGER.info(reactionHolder.toString());
        }

        if (!(blockEntity instanceof VesselBlockEntity vessel)) {
            return InteractionResult.PASS;
        }

        if (stack.getItem() == Items.WATER_BUCKET && state.getValue(WATER_LEVEL) < 3) {
            if (!world.isClientSide) {
                world.setBlockAndUpdate(pos, state.setValue(WATER_LEVEL, 3));
                if (!player.isCreative()) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                updateBoilingState(world, pos, state.setValue(WATER_LEVEL, 3));
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() == Items.BUCKET && state.getValue(WATER_LEVEL) == 3) {
            if (!world.isClientSide) {
                world.setBlockAndUpdate(pos, state.setValue(WATER_LEVEL, 0));
                if (!player.isCreative()) {
                    stack.shrink(1);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, new ItemStack(Items.WATER_BUCKET));
                    } else {
                        player.getInventory().add(new ItemStack(Items.WATER_BUCKET));
                    }
                }
                updateBoilingState(world, pos, state.setValue(WATER_LEVEL, 0));
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() == Items.GLASS_BOTTLE && vessel.getSludgeAmount() > 0 && state.getValue(WATER_LEVEL) > 0) {
            if (!world.isClientSide) {
                world.setBlockAndUpdate(pos, state.setValue(WATER_LEVEL, state.getValue(WATER_LEVEL) - 1));
                stack.shrink(1);

                ItemStack sludgeBottle = AlchemicalSludgeBottleItem.fromAspectMap(vessel.removeSludge());
                if (stack.isEmpty())  {
                    player.setItemInHand(hand, sludgeBottle);
                } else {
                    player.getInventory().add(sludgeBottle);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && state.getValue(WATER_LEVEL) > 0) {
            if (!world.isClientSide) {
                boolean shouldConsume = vessel.tryCraftWithCatalyst(stack);
                if (shouldConsume) {
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
                
                if (vessel.isBoiling()) {
                    ItemStack remainder = vessel.addItem(stack);

                    player.setItemInHand(hand, remainder);
                    if (stack.isEmpty() || remainder != stack) {
                        return InteractionResult.SUCCESS;
                    }
                }
            }
            return InteractionResult.CONSUME;
        }
        if (stack.isEmpty()) {
            if (!world.isClientSide) {
                Optional<ItemStack> itemStack = vessel.removeItemStack();
                itemStack.ifPresent(value -> player.setItemInHand(hand, value));
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    public static int getTemperatureFromBelow(Level world, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = world.getBlockState(belowPos);
        if (belowState.is(Blocks.SOUL_FIRE) || belowState.is(Blocks.SOUL_CAMPFIRE)) {
            return 4;
        }  else if (belowState.is(Blocks.LAVA) || belowState.is(Blocks.LAVA_CAULDRON)) {
            return 3;
        }  else if (belowState.is(Blocks.FIRE) || belowState.is(Blocks.CAMPFIRE)) {
            return 2;
        } else if (belowState.is(Blocks.TORCH)) {
            return 1;
        } else if (belowState.is(Blocks.ICE) || belowState.is(Blocks.SNOW_BLOCK)) {
            return -1;
        } else if (belowState.is(Blocks.BLUE_ICE)) {
            return -2;
        } else {
            return 0;
        }
    }

    private void updateBoilingState(Level world, BlockPos pos, BlockState state) {
        if (world.getBlockEntity(pos) instanceof VesselBlockEntity vessel) {
            vessel.setTemperature(getTemperatureFromBelow(world, pos));
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
        if (world.getBlockEntity(pos) instanceof VesselBlockEntity vessel) {
            vessel.setTemperature(getTemperatureFromBelow(world, pos));
        }
        super.neighborChanged(state, world, pos, block, fromPos, notify);
    }

    // If the block is destroyed add aspects as corruption to the world
    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            if (world instanceof ServerLevel serverWorld) {
                BlockEntity blockEntity = world.getBlockEntity(pos);
                if (blockEntity instanceof VesselBlockEntity vesselBlockEntity) {
                    vesselBlockEntity.convertAspectsToVitium(serverWorld, pos);
                }
            }
            super.onRemove(state,world,pos,newState,moved);
        }
    }
}