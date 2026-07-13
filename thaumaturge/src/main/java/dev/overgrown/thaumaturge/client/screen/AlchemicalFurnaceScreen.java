package dev.overgrown.thaumaturge.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.overgrown.thaumaturge.block.alchemical_furnace.AlchemicalFurnaceBlockEntity;
import dev.overgrown.thaumaturge.screen.AlchemicalFurnaceScreenHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

@Environment(EnvType.CLIENT)
public class AlchemicalFurnaceScreen extends AbstractContainerScreen<AlchemicalFurnaceScreenHandler> {


    private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("thaumaturge:textures/gui/alchemical_furnace.png");


    public AlchemicalFurnaceScreen(AlchemicalFurnaceScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        int totalAspects = menu.getTotalAspectLevel();
        if (totalAspects > 0) {
            // Draw Aspect Level
            int tankX = 98;
            int tankY = 20;
            int tankHeight = 22;
            int tankWidth = 16;
            int fullTankX = 176;
            int fullTankY = 0;
            int tankFillHeight = Math.min((tankHeight * totalAspects) /AlchemicalFurnaceBlockEntity.MAX_ASPECT_COUNT, tankHeight);
            context.blit(TEXTURE, x+tankX, y+ tankY +tankHeight-tankFillHeight, fullTankX, fullTankY, tankWidth, tankFillHeight);
        }
        int itemBurnTime = menu.getItemBurnTime();
        if (itemBurnTime > 0) {
            int itemMaxBurnTime = menu.getItemMaxBurnTime();
            if (itemMaxBurnTime <= 0) {itemMaxBurnTime = 1;}

            // Draw Progress Arrow
            int arrowX = 81;
            int arrowY = 24;
            int arrowHeight = 8;
            int arrowWidth = 14;
            int fullArrowX = 176;
            int fullArrowY = 22;
            int arrowFillWidth = Math.min((arrowWidth*itemBurnTime)/itemMaxBurnTime,arrowWidth);
            context.blit(TEXTURE,x+arrowX,y+arrowY,fullArrowX, fullArrowY, arrowFillWidth, arrowHeight);
        }
        int fuelBurnTime = menu.getFuelBurnTime();
        if (fuelBurnTime > 0) {
            int fuelMaxBurnTime = menu.getFuelMaxBurnTime();
            int fireX = 63;
            int fireY = 37;
            int fireHeight = 13;
            int fireWidth = 14;
            int fullFireX = 176;
            int fullFireY = 30;
            int fireFillHeight = Math.min(((fuelBurnTime*fireHeight)/fuelMaxBurnTime+1),fireHeight);
            int fireNotFillHeight = fireHeight - fireFillHeight;
            context.blit(TEXTURE,x+fireX,y+fireY+fireNotFillHeight,fullFireX,fullFireY+fireNotFillHeight,fireWidth,fireFillHeight);
        }
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        renderTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
}
