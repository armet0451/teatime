package net.armet.teatime.screen.custom;

import com.mojang.blaze3d.systems.RenderSystem;


import net.armet.teatime.Teatime;
import net.armet.teatime.screen.custom.KettleMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class KettleScreen extends AbstractContainerScreen<KettleMenu> {
    private static final ResourceLocation GUI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Teatime.MOD_ID,"textures/gui/kettle/kettle_gui.png");
    private static final ResourceLocation ARROW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Teatime.MOD_ID,"textures/gui/arrow_progress.png");

    private static final ResourceLocation ARROW_MASK =
            ResourceLocation.fromNamespaceAndPath(Teatime.MOD_ID,"textures/gui/arrow_mask.png");


    public KettleScreen(KettleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float v, int i, int i1) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_TEXTURE);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        renderProgressArrow(guiGraphics, x, y);
    }

    private void renderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
        if(menu.isCrafting()) {
            guiGraphics.blit(ARROW_TEXTURE,x + 98, y + 8, 0, 0, 7, menu.getScaledArrowProgress(), 7, 40);
           // guiGraphics.blit(ARROW_MASK,x + 86, y + 14, 0, 0, 32, 24, 32, 24);
        }
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }
}