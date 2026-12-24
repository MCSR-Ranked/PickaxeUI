package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public final class Icon {

    private static final Identifier SHEET = new Identifier("pickaxeui", "textures/icons.png");

    public static final Icon BACK = ofSheet(0, 0, 7, 7);
    public static final Icon CLOSE = ofSheet(1, 0, 7, 7);
    public static final Icon CHECK = ofSheet(2, 0, 8, 6);
    public static final Icon SEARCH = ofSheet(3, 0, 8, 8);
    public static final Icon EDIT = ofSheet(4, 0, 8, 8);
    public static final Icon CLOCK = ofSheet(5, 0, 7, 7);
    public static final Icon PLUS = ofSheet(0, 1, 8, 8);
    public static final Icon ARROW_LEFT = ofSheet(1, 1, 4, 7);
    public static final Icon ARROW_RIGHT = ofSheet(2, 1, 4, 7);
    public static final Icon ARROW_UP = ofSheet(3, 1, 7, 4);
    public static final Icon ARROW_DOWN = ofSheet(4, 1, 7, 4);
    public static final Icon HELP = ofSheet(5, 1, 6, 7);
    public static final Icon ALERT = ofSheet(0, 2, 2, 7);
    public static final Icon STOP = ofSheet(1, 2, 6, 6);
    public static final Icon SETTINGS = ofSheet(2, 2, 8, 7);
    public static final Icon COPY = ofSheet(3, 2, 8, 8);
    public static final Icon DOWNLOAD = ofSheet(4, 2, 8, 8);
    public static final Icon TRASH = ofSheet(5, 2, 8, 8);

    private final float width;
    private final float height;
    private final Painter painter;
    private final boolean shadow;

    private Icon(float width, float height, Painter painter, boolean shadow) {
        this.width = width;
        this.height = height;
        this.painter = painter;
        this.shadow = shadow;
    }

    public static Icon of(float width, float height, Painter painter) {
        return new Icon(width, height, painter, false);
    }

    public static Icon texture(Identifier texture, int u, int v, int width, int height, int sheetWidth, int sheetHeight) {
        return of(width, height, (renderer, x, y, drawWidth, drawHeight, color) ->
                renderer.texture(texture, x, y, x + drawWidth, y + drawHeight, (float) u / sheetWidth, (float) v / sheetHeight, (float) (u + width) / sheetWidth, (float) (v + height) / sheetHeight, color));
    }

    private static Icon ofSheet(int column, int row, int width, int height) {
        Icon texture = texture(SHEET, column * 10 + (10 - width) / 2, row * 10 + (10 - height) / 2, width, height, 60, 30);
        return of(width, height, (renderer, x, y, drawWidth, drawHeight, color) -> {
            loadSheet();
            texture.withSize(drawWidth, drawHeight).draw(renderer, x, y, color);
        }).withShadow();
    }

    private static void loadSheet() {
        TextureManager textures = MinecraftClient.getInstance().getTextureManager();
        if (textures.getTexture(SHEET) != null) return;
        try (InputStream image = Icon.class.getResourceAsStream("/assets/pickaxeui/textures/icons.png")) {
            textures.registerTexture(SHEET, new NativeImageBackedTexture(NativeImage.read(image)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Icon item(ItemStack stack) {
        return of(16, 16, (renderer, x, y, width, height, color) -> {
            ItemRenderer itemRenderer = MinecraftClient.getInstance().getItemRenderer();
            RenderSystem.pushMatrix();
            RenderSystem.multMatrix(renderer.getMatrices().peek().getModel());
            RenderSystem.translatef(x, y, 0);
            RenderSystem.scalef(width / 16, height / 16, 1);
            itemRenderer.zOffset -= 130;
            itemRenderer.renderInGui(stack, 0, 0);
            itemRenderer.zOffset += 130;
            RenderSystem.popMatrix();
        });
    }

    public Icon withSize(float width, float height) {
        return new Icon(width, height, this.painter, this.shadow);
    }

    public Icon withShadow() {
        return new Icon(this.width, this.height, this.painter, true);
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public void draw(UIRenderer renderer, float x, float y, int color) {
        this.painter.draw(renderer, x, y, this.width, this.height, color);
    }

    public void draw(UIRenderer renderer, float x, float y, int color, int shadowColor) {
        if (this.shadow) this.draw(renderer, x + 1, y + 1, shadowColor);
        this.draw(renderer, x, y, color);
    }

    public interface Painter {

        void draw(UIRenderer renderer, float x, float y, float width, float height, int color);
    }
}
