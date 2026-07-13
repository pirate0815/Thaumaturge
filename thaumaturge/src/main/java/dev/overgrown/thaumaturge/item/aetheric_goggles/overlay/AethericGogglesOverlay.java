package dev.overgrown.thaumaturge.item.aetheric_goggles.overlay;

import dev.overgrown.aspectslib.aspects.api.IAspectAffinityEntity;
import dev.overgrown.aspectslib.aspects.data.Aspect;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.ModRegistries;
import dev.overgrown.aspectslib.entity.aura_node.AuraNodeEntity;
import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.item.aetheric_goggles.AethericGogglesItem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.Set;

public class AethericGogglesOverlay implements HudRenderCallback {
    private static final int ASPECT_ICON_SIZE = 16;
    private static final int ASPECT_TEXT_OFFSET = 18;
    private static final int ASPECT_SPACING = 4;
    private static final int CROSSHAIR_OFFSET_Y = -30;
    private static final int TEXT_Y_OFFSET = 5;

    @Override
    public void onHudRender(GuiGraphics drawContext, float tickDelta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        // Only render if wearing goggles
        if (!AethericGogglesItem.isWearingGoggles(client.player)) return;

        HitResult hit = client.hitResult;
        if (hit == null || hit.getType() == HitResult.Type.MISS) return;

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int x = screenWidth / 2;
        int y = screenHeight / 2 + CROSSHAIR_OFFSET_Y;

        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = client.level.getBlockState(pos);

            if (client.level.getBlockEntity(pos) instanceof AspectContainer container) {
                if (!container.getAspects().isEmpty()) {
                    renderBlockEntityAspects(drawContext, container, x, y);
                    return;
                }
            }
        } else if (hit.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hit;
            Entity entity = entityHit.getEntity();

            // Handle Aura Node entities specifically
            if (entity instanceof AuraNodeEntity auraNode) {
                renderAuraNodeAspects(drawContext, auraNode, x, y);
                return;
            }
        }

        AspectData aspectData = getAspectDataForTarget(client, hit);
        if (aspectData != null && !aspectData.isEmpty()) {
            renderAspectData(drawContext, aspectData, x, y);
        }
    }

    private AspectData getAspectDataForTarget(Minecraft client, HitResult hit) {
        if (hit.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hit;
            Entity entity = entityHit.getEntity();

            if (entity instanceof LivingEntity livingEntity) {
                // Handle living entities
                if (livingEntity instanceof IAspectAffinityEntity aspectAffinity) {
                    return aspectAffinity.aspectslib$getAspectData();
                }
            } else if (entity instanceof ItemEntity itemEntity) {
                // Handle item entities
                ItemStack stack = itemEntity.getItem();
                return ((dev.overgrown.aspectslib.aspects.api.IAspectDataProvider) (Object) stack).aspectslib$getAspectData();
            }
        }
        return null;
    }

    private void renderAuraNodeAspects(GuiGraphics context, AuraNodeEntity auraNode, int centerX, int centerY) {
        Font textRenderer = Minecraft.getInstance().font;
        boolean showNames = Minecraft.getInstance().options.keyShift.isDown();

        // Get aspects from the aura node
        var aspects = auraNode.getAspects();
        if (aspects.isEmpty()) return;

        // Calculate total width for centering
        int totalWidth = 0;
        for (var entry : aspects.entrySet()) {
            Aspect aspect = ModRegistries.ASPECTS.get(entry.getKey());
            if (aspect == null) continue;

            int currentValue = entry.getValue().current;
            int textWidth = showNames ?
                    textRenderer.width(aspect.getTranslatedName()) :
                    textRenderer.width(currentValue + "/" + entry.getValue().original);

            totalWidth += ASPECT_ICON_SIZE + textWidth + ASPECT_SPACING;
        }

        // Start position for drawing
        int currentX = centerX - totalWidth / 2;

        for (var entry : aspects.entrySet()) {
            ResourceLocation aspectId = entry.getKey();
            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            if (aspect == null) continue;

            int currentValue = entry.getValue().current;
            int originalValue = entry.getValue().original;

            ResourceLocation texture = aspect.textureLocation();
            context.blit(texture, currentX, centerY, 0, 0,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE);

            if (showNames) {
                Component aspectText = aspect.getTranslatedName().withStyle(ChatFormatting.WHITE);
                context.drawString(textRenderer, aspectText,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(aspectText) + ASPECT_SPACING;
            } else {
                String value = currentValue + "/" + originalValue;
                context.drawString(textRenderer, value,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(value) + ASPECT_SPACING;
            }
        }
    }

    private void renderAspectData(GuiGraphics context, AspectData data, int centerX, int centerY) {
        Font textRenderer = Minecraft.getInstance().font;
        boolean showNames = Minecraft.getInstance().options.keyShift.isDown();

        // Calculate total width for centering
        int totalWidth = 0;
        for (var entry : data.getMap().object2IntEntrySet()) {
            Aspect aspect = ModRegistries.ASPECTS.get(entry.getKey());
            if (aspect == null) continue;

            int textWidth = showNames ?
                    textRenderer.width(aspect.getTranslatedName()) :
                    textRenderer.width(String.valueOf(entry.getIntValue()));

            totalWidth += ASPECT_ICON_SIZE + textWidth + ASPECT_SPACING;
        }

        // Start position for drawing
        int currentX = centerX - totalWidth / 2;

        for (var entry : data.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            if (aspect == null) continue;

            ResourceLocation texture = aspect.textureLocation();
            context.blit(texture, currentX, centerY, 0, 0,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE);

            if (showNames) {
                Component aspectText = aspect.getTranslatedName().withStyle(ChatFormatting.WHITE);
                context.drawString(textRenderer, aspectText,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(aspectText) + ASPECT_SPACING;
            } else {
                String value = String.valueOf(entry.getIntValue());
                context.drawString(textRenderer, value,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(value) + ASPECT_SPACING;
            }
        }
    }

    private void renderBlockEntityAspects(GuiGraphics context, AspectContainer container, int centerX, int centerY) {
        Font textRenderer = Minecraft.getInstance().font;
        boolean showNames = Minecraft.getInstance().options.keyShift.isDown();

        // Calculate total width for centering
        int totalWidth = 0;
        Set<ResourceLocation> aspects = container.getAspects();
        String[] displayStrings = new String[aspects.size()];

        for (ResourceLocation identifier : aspects) {
            Aspect aspect = ModRegistries.ASPECTS.get(identifier);
            if (aspect == null) continue;


            int textWidth;
            if (showNames) {
                textWidth = textRenderer.width(aspect.getTranslatedName());
            } else {
                int level = container.getAspectLevel(identifier);
                Integer desiredLevel = container.getDesiredAspectLeve(identifier);
                textWidth = textRenderer.width(desiredLevel == null ? String.valueOf(level) : level + "/" + desiredLevel);
            }
            totalWidth += ASPECT_ICON_SIZE + textWidth + ASPECT_SPACING;
        }

        // Start position for drawing
        int currentX = centerX - totalWidth / 2;

        for (ResourceLocation identifier : container.getAspects()) {
            Aspect aspect = ModRegistries.ASPECTS.get(identifier);
            if (aspect == null) continue;

            ResourceLocation texture = aspect.textureLocation();
            context.blit(texture, currentX, centerY, 0, 0,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE,
                    ASPECT_ICON_SIZE, ASPECT_ICON_SIZE);

            if (showNames) {
                Component aspectText = aspect.getTranslatedName().withStyle(ChatFormatting.WHITE);
                context.drawString(textRenderer, aspectText,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(aspectText) + ASPECT_SPACING;
            } else {
                int level = container.getAspectLevel(identifier);
                Integer desiredLevel = container.getDesiredAspectLeve(identifier);
                String value = desiredLevel == null ? String.valueOf(level) : level + "/" + desiredLevel;
                context.drawString(textRenderer, value,
                        currentX + ASPECT_TEXT_OFFSET,
                        centerY + TEXT_Y_OFFSET,
                        0xFFFFFF, false);
                currentX += ASPECT_ICON_SIZE + textRenderer.width(value) + ASPECT_SPACING;
            }
        }
    }
}