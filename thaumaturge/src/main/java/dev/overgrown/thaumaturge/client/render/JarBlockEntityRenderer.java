package dev.overgrown.thaumaturge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.overgrown.thaumaturge.block.jar.JarBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class JarBlockEntityRenderer implements BlockEntityRenderer<JarBlockEntity> {

    private static final float START_Y = (1f / 16f);
    private static final float START_XZ = (2f / 16f);
    private static final  float END_XZ = 1f - START_XZ;
    private static final float CONTAINER_HEIGHT = 1 - (4f/16f);

    private static final float TOP_Y = (14f / 16f) + 0.0001f;

    private static final int ALPHA = 250;
    private static final int RED = 14;
    private static final int GREEN = 102;
    private static final int BLUE = 204;

    private static final TextureAtlasSprite fluidSprite = Minecraft.getInstance()
            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(new ResourceLocation("thaumaturge", "block/jar_fluid"));
    private static final TextureAtlasSprite sealSprite = Minecraft.getInstance()
            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(new ResourceLocation("thaumaturge", "block/jar_seal"));



    public JarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}


    @Override
    public void render(JarBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
        if (entity == null ) {return;}
        int level = entity.getAspectLevel();

        matrices.pushPose();
        float endY = START_Y + (((float) level) / (float) entity.getAspectMaxLevel()) * CONTAINER_HEIGHT;
        matrices.translate(0,0,0);

        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(ModRenderLayers.translucent());
        Matrix4f matrix = matrices.last().pose();



        float minU;
        float maxU;
        float minV;
        float maxV;

        if (level > 0) {
            minU = fluidSprite.getU0();
            maxU = fluidSprite.getU1();
            minV = fluidSprite.getV0();
            maxV = fluidSprite.getV1();
            // Top Surface
            vertexConsumer.vertex(matrix, START_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();

            // Bottom Surface
            vertexConsumer.vertex(matrix, START_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, -1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, -1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, -1, 0).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, -1, 0).endVertex();

            // North Surface
            vertexConsumer.vertex(matrix, START_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();

            // South Surface
            vertexConsumer.vertex(matrix, START_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();

            // West Surface
            vertexConsumer.vertex(matrix, START_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();

            // East Surface
            vertexConsumer.vertex(matrix, END_XZ, START_Y, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, START_Y, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, START_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, endY, END_XZ).color(RED, GREEN, BLUE, ALPHA).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, -1).endVertex();
        }
        if (entity.isSealed()) {
            minU = sealSprite.getU0();
            maxU = sealSprite.getU1();
            minV = sealSprite.getV0();
            maxV = sealSprite.getV1();
            vertexConsumer.vertex(matrix, START_XZ, TOP_Y, END_XZ).color(255, 255, 255, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, TOP_Y, END_XZ).color(255, 255, 255, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, END_XZ, TOP_Y, START_XZ).color(255, 255, 255, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            vertexConsumer.vertex(matrix, START_XZ, TOP_Y, START_XZ).color(255, 255, 255, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        }
        matrices.popPose();
    }


}
