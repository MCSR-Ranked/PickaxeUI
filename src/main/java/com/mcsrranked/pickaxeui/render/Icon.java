package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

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
    private final BooleanSupplier loading;

    private Icon(float width, float height, Painter painter, boolean shadow, BooleanSupplier loading) {
        this.width = width;
        this.height = height;
        this.painter = painter;
        this.shadow = shadow;
        this.loading = loading;
    }

    public static Icon of(float width, float height, Painter painter) {
        return new Icon(width, height, painter, false, () -> false);
    }

    public static Icon texture(Identifier texture, int u, int v, int width, int height, int sheetWidth, int sheetHeight) {
        return of(width, height, (renderer, x, y, drawWidth, drawHeight, color) ->
                renderer.texture(texture, x, y, x + drawWidth, y + drawHeight, (float) u / sheetWidth, (float) v / sheetHeight, (float) (u + width) / sheetWidth, (float) (v + height) / sheetHeight, color));
    }

    private static Icon ofSheet(int column, int row, int width, int height) {
        return texture(SHEET, column * 10 + (10 - width) / 2, row * 10 + (10 - height) / 2, width, height, 60, 30).withShadow();
    }

    public static Icon fromUrl(String url, float width, float height) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextureManager textures = client.getTextureManager();
        Identifier texture = new Identifier("pickaxeui", "url/" + DigestUtils.md5Hex(url));
        boolean[] failed = {false};
        if (textures.getTexture(texture) == null) {
            CompletableFuture.runAsync(() -> {
                try (InputStream stream = new URL(url).openStream()) {
                    NativeImage image = NativeImage.read(stream);
                    client.execute(() -> textures.registerTexture(texture, new NativeImageBackedTexture(image)));
                } catch (IOException exception) {
                    LogManager.getLogger("PickaxeUI").error("Failed to load the image {}", url, exception);
                    client.execute(() -> failed[0] = true);
                }
            });
        }
        return new Icon(width, height, (renderer, x, y, drawWidth, drawHeight, color) -> {
            if (textures.getTexture(texture) != null) renderer.texture(texture, x, y, x + drawWidth, y + drawHeight, 0, 0, 1, 1, color);
        }, false, () -> textures.getTexture(texture) == null && !failed[0]);
    }

    public static Icon playerHead(Supplier<Identifier> skin) {
        return of(8, 8, (renderer, x, y, width, height, color) -> {
            Identifier texture = skin.get();
            renderer.texture(texture, x, y, x + width, y + height, 8 / 64F, 8 / 64F, 16 / 64F, 16 / 64F, color);
            renderer.texture(texture, x, y, x + width, y + height, 40 / 64F, 8 / 64F, 48 / 64F, 16 / 64F, color);
        });
    }

    public static Icon sprite(Supplier<Sprite> sprite, float width, float height) {
        return of(width, height, (renderer, x, y, drawWidth, drawHeight, color) -> {
            Sprite current = sprite.get();
            renderer.texture(current.getAtlas().getId(), x, y, x + drawWidth, y + drawHeight, current.getMinU(), current.getMinV(), current.getMaxU(), current.getMaxV(), color);
        });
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
        return new Icon(width, height, this.painter, this.shadow, this.loading);
    }

    public Icon withShadow() {
        return new Icon(this.width, this.height, this.painter, true, this.loading);
    }

    public boolean isLoading() {
        return this.loading.getAsBoolean();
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
