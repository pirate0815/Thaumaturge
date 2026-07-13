package dev.overgrown.thaumaturge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.overgrown.thaumaturge.block.vessel.VesselBlock;
import dev.overgrown.thaumaturge.block.vessel.VesselBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class VesselBlockEntityRenderer implements BlockEntityRenderer<VesselBlockEntity> {

    private static final float START_XZ = 3f / 16f;
    private static final  float END_XZ = 1f - START_XZ;
    private static final float FLOOR_Y = 2f / 16;
    private static final float Y_STEP = 4f / 16f;


    private static final TextureAtlasSprite waterSprite = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.WATER.defaultBlockState());



    public VesselBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }


    @Override
    public void render(VesselBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
        if (entity == null ) {return;}
        int water_height = entity.getBlockState().getValue(VesselBlock.WATER_LEVEL);
        if (water_height == 0) {return;}
        Level world = entity.getLevel();
        if (world == null) {return;}
        int sludgeAmount = entity.getSludgeAmount();

        float endY = FLOOR_Y + water_height * Y_STEP;

        int waterColor = BiomeColors.getAverageWaterColor(world, entity.getBlockPos());
        float share = Math.min(sludgeAmount / ((float) VesselBlockEntity.MAX_SLUDGE_AMOUNT), 1f);
        float reverse_share = 1f - share;
        float waterColor_r = (float) ((waterColor << 8) >>> 24);
        float waterColor_g = (float) ((waterColor << 16) >>> 24);
        float waterColor_b = (float) ((waterColor << 24) >>> 24);
        float sludge_r = 87;
        float sludge_g = 58;
        float sludge_b = 70;
        int r = (int) (reverse_share * waterColor_r + share * sludge_r);
        int g = (int) (reverse_share * waterColor_g + share * sludge_g);
        int b = (int) (reverse_share * waterColor_b + share * sludge_b);


        matrices.pushPose();
        matrices.translate(0,0,0);

        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(ModRenderLayers.solid());
        Matrix4f matrix = matrices.last().pose();
        
        float minU = waterSprite.getU0();
        float maxU = waterSprite.getU1();
        float minV = waterSprite.getV0();
        float maxV = waterSprite.getV1();

        // Top Surface
        vertexConsumer.vertex(matrix, START_XZ, endY, END_XZ).color(r,g,b,255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vertexConsumer.vertex(matrix, END_XZ, endY, END_XZ).color(r,g,b,255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vertexConsumer.vertex(matrix, END_XZ, endY, START_XZ).color(r,g,b,255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vertexConsumer.vertex(matrix, START_XZ, endY, START_XZ).color(r,g,b,255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();

        matrices.popPose();
    }


}
