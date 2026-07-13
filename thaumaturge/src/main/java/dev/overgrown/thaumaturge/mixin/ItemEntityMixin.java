package dev.overgrown.thaumaturge.mixin;

import dev.overgrown.thaumaturge.block.vessel.VesselBlock;
import dev.overgrown.thaumaturge.block.vessel.VesselBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {
    public ItemEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        Level world = this.level();
        if (!world.isClientSide && !this.isRemoved()) {
            // Check if the item is close to the ground
            if (this.getY() - this.getBlockY() < 0.1 || this.onGround()) {
                BlockPos pos = this.blockPosition();
                BlockState state = world.getBlockState(pos);

                if (state.getBlock() instanceof VesselBlock && state.getValue(VesselBlock.WATER_LEVEL) > 0) {
                    if (world.getBlockEntity(pos) instanceof VesselBlockEntity vessel && vessel.isBoiling()) {
                        ItemEntity self = (ItemEntity) (Object) this;
                        ItemStack remainder = vessel.addItem(self.getItem());
                        if (remainder == ItemStack.EMPTY) {
                            self.discard();
                        } else {
                            self.setItem(remainder);
                        }
                    }
                }
            }
        }
    }
}