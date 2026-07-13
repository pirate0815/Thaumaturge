package dev.overgrown.aspectslib.aspects.client.tooltip;

import dev.overgrown.aspectslib.aspects.data.Aspect;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.ModRegistries;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders aspect information in item tooltips.
 * <p>
 * Features:
 * <li>Shows icons and amounts</li>
 * <li>Toggle between names/values with SHIFT</li>
 * <li>Dynamic sizing</li>
 */
public class AspectTooltipComponent implements ClientTooltipComponent {
    private final AspectData aspectData;

    public AspectTooltipComponent(AspectTooltipData data) {
        this.aspectData = data.aspectData();
    }

    /** Check if it should show aspect names */
    private boolean shouldShowNames() {
        Minecraft client = Minecraft.getInstance();
        return client.screen != null && Screen.hasShiftDown();
    }

    @Override
    public int getHeight() {
        return 18; // Fixed height per line
    }

    @Override
    public int getWidth(Font textRenderer) {
        boolean showNames = shouldShowNames();
        int width = 0;
        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            if (aspect == null) continue;

            int valueWidth = showNames ?
                    textRenderer.width(aspect.getTranslatedName()) :
                    textRenderer.width(String.valueOf(entry.getIntValue()));
            width += 16 + 2 + valueWidth + 4;
        }
        return width;
    }

    @Override
    public void renderImage(Font textRenderer, int x, int y, GuiGraphics context) {
        boolean showNames = shouldShowNames();
        int currentX = x;
        final int TEXT_COLOR = 0xFFFFFFFF;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            int value = entry.getIntValue();
            ResourceLocation aspectId = entry.getKey();

            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            if (aspect == null) continue;

            ResourceLocation texture = aspect.textureLocation();

            // Draw aspect icon
            RenderSystem.setShaderTexture(0, texture);
            context.blit(texture, currentX, y, 0, 0, 16, 16, 16, 16);

            int textY = y + 5;

            // Draw text (name or value)
            if (showNames) {
                Component aspectName = aspect.getTranslatedName().withStyle(ChatFormatting.WHITE);
                context.drawString(textRenderer, aspectName, currentX + 18, textY, TEXT_COLOR, false);
                currentX += 16 + textRenderer.width(aspectName) + 6;
            } else {
                String valueStr = String.valueOf(value);
                context.drawString(textRenderer, valueStr, currentX + 18, textY, TEXT_COLOR, false);
                currentX += 16 + textRenderer.width(valueStr) + 6;
            }
        }
    }
}