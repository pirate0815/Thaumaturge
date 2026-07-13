package dev.overgrown.thaumaturge.item.bonewits_dust;

import dev.overgrown.thaumaturge.registry.ModBlocks;
import dev.overgrown.thaumaturge.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BonewitsDustItem extends Item {
    public BonewitsDustItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = world.getBlockState(pos);
        ItemStack stack = context.getItemInHand();

        // Check if we're transforming a bookshelf
        if (state.is(Blocks.BOOKSHELF)) {
            if (!world.isClientSide) {
                // Replace with air and drop Apophenia item
                world.destroyBlock(pos, false);
                ItemEntity itemEntity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        new ItemStack(ModItems.APOPHENIA));
                world.addFreshEntity(itemEntity);

                // Consume one dust
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }

        // Check if we're transforming a cauldron
        if (state.is(Blocks.CAULDRON)) {
            if (!world.isClientSide) {
                // Replace with Vessel block
                world.setBlockAndUpdate(pos, ModBlocks.VESSEL.defaultBlockState());

                // Consume one dust
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}