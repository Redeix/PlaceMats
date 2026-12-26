package net.placemats.compat.jade.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.ui.Element;

/**
 * Custom element for Jade to render resource location textures in text.
 */
public class SpriteElement extends Element {
    private final TextureAtlasSprite sprite;
    private final int width;
    private final int height;

    public SpriteElement(ResourceLocation textureLocation, int width, int height) {
        this.sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(textureLocation);
        this.width = width;
        this.height = height;
    }

    @Override
    public Vec2 getSize() {
        return new Vec2(this.width, this.height);
    }

    @Override
    public void render(GuiGraphics guiGraphics, float x, float y, float maxX, float maxY) {
        if (this.sprite != null) {
            guiGraphics.blit((int) x, (int) y, 0, this.width, this.height, this.sprite);
        }
    }
}
