package dev.overgrown.thaumaturge.block.pedestal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.overgrown.thaumaturge.block.pedestal.PedestalBlockEntity;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PedestalBlockEntityRenderer implements BlockEntityRenderer<PedestalBlockEntity> {

    private final ItemRenderer itemRenderer;
    public PedestalBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        itemRenderer = ctx.getItemRenderer();
    }
    @Override
    public void render(PedestalBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
            ItemStack stack = entity.getItem();
            if (!stack.isEmpty()) {
                matrices.pushPose();
                //entity.random.setSeed(j);
                BakedModel bakedModel = this.itemRenderer.getModel(stack, entity.getLevel(), null,0);
                float m = bakedModel.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y();
                matrices.translate(0.5F, 1 + 0.25F * m, 0.5F);
                float n = Util.getMillis()/1000f;
                matrices.mulPose(Axis.YP.rotation(n));
                matrices.pushPose();
                this.itemRenderer
                        .render(stack, ItemDisplayContext.GROUND, false, matrices, vertexConsumers, light, OverlayTexture.NO_OVERLAY, bakedModel);
                matrices.popPose();
                matrices.popPose();
            }
    }
}
