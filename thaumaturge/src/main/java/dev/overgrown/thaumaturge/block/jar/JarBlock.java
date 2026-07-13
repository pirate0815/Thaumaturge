package dev.overgrown.thaumaturge.block.jar;

import dev.overgrown.thaumaturge.util.Corruption;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class JarBlock extends BaseEntityBlock {

    public static final VoxelShape SHAPE = Shapes.or(
    box(1, 0, 1, 15, 14,15),
    box(3, 14, 3, 13, 16, 13));


    public JarBlock(Properties settings) {
        super(settings);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new JarBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        if (world != null) {
            BlockEntity entity = world.getBlockEntity(pos);
            return entity instanceof JarBlockEntity jarBlockEntity ? jarBlockEntity.comparatorLevel() : 0;
        }
        return 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }


    // If the block is destroyed add aspects as corruption to the world
    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            if (world instanceof ServerLevel serverWorld) {
                BlockEntity entity = world.getBlockEntity(pos);
                if (entity instanceof JarBlockEntity jarBlockEntity) {
                    Corruption.addCorruption(serverWorld, pos, jarBlockEntity.getAspectLevel());
                }
            }
            super.onRemove(state,world,pos,newState,moved);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof JarBlockEntity jarBlockEntity) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() == Items.SLIME_BALL) {
                if (jarBlockEntity.seal()) {
                    if (!world.isClientSide) {
                        if (!player.isCreative()) {
                            stack.shrink(1);
                            if (stack.getCount() == 0) {
                                player.setItemInHand(hand, ItemStack.EMPTY);
                            }
                        }
                    }
                    return InteractionResult.CONSUME;
                }
            }
            else if (stack.isEmpty()) {
                if (jarBlockEntity.unseal()) {
                    if (!world.isClientSide) {
                        if (!player.isCreative()) {
                            player.setItemInHand(hand, new ItemStack(Items.SLIME_BALL));
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }
}
