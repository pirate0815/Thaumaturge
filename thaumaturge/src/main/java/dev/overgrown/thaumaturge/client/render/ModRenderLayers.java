package dev.overgrown.thaumaturge.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.overgrown.thaumaturge.Thaumaturge;
import net.minecraft.client.renderer.RenderType;

public class ModRenderLayers extends RenderType {

    public ModRenderLayers(String name, VertexFormat vertexFormat, VertexFormat.Mode drawMode, int expectedBufferSize, boolean hasCrumbling, boolean translucent, Runnable startAction, Runnable endAction) {
        super(name, vertexFormat, drawMode, expectedBufferSize, hasCrumbling, translucent, startAction, endAction);
    }

    public static final RenderType LASER = create(Thaumaturge.MOD_ID + ":laser", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
            .setTextureState(NO_TEXTURE)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .setLightmapState(LIGHTMAP)
            .setTransparencyState(LIGHTNING_TRANSPARENCY)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .createCompositeState(true));

    public static final RenderType LASER_NORMAL_TRANSPARENCY = create(Thaumaturge.MOD_ID + ":laser_normal_transparency  ", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
            .setTextureState(NO_TEXTURE)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .setLightmapState(LIGHTMAP)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .createCompositeState(true));
}
