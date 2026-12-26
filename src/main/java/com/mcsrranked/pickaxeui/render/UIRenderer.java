package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector4f;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.function.DoubleConsumer;

public class UIRenderer {

    private final MatrixStack matrices;
    private final TextRenderer textRenderer;
    private final double pixelScale;
    private final Deque<int[]> clips = new ArrayDeque<>();
    private float alpha = 1;

    public UIRenderer(MatrixStack matrices, TextRenderer textRenderer, double pixelScale) {
        this.matrices = matrices;
        this.textRenderer = textRenderer;
        this.pixelScale = pixelScale;
    }

    public MatrixStack getMatrices() {
        return this.matrices;
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }

    public double getPixelScale() {
        return this.pixelScale;
    }

    public float getAlpha() {
        return this.alpha;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public float snap(double value) {
        return (float) (Math.floor(value * this.pixelScale) / this.pixelScale);
    }

    public void pushClip(float x, float y, float width, float height) {
        int[] clip = this.toPixels(x, y, x + width, y + height);
        int[] outer = this.clips.peek();
        if (outer != null) clip = intersect(clip, outer);
        this.clips.push(clip);
        applyClip(clip);
    }

    public void popClip() {
        this.clips.pop();
        int[] outer = this.clips.peek();
        if (outer == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            applyClip(outer);
        }
    }

    public void fadeSides(float x, float y, float width, float height, int left, int right, DoubleConsumer drawWithAlpha) {
        this.pushClip(x, y, width, height);
        drawWithAlpha.accept(1);
        this.popClip();
        for (int i = 1; i <= left; i++) {
            this.pushClip(x - i, y, 1, height);
            drawWithAlpha.accept(1 - i / (left + 1.0));
            this.popClip();
        }
        for (int i = 1; i <= right; i++) {
            this.pushClip(x + width + i - 1, y, 1, height);
            drawWithAlpha.accept(1 - i / (right + 1.0));
            this.popClip();
        }
    }

    private int[] toPixels(float x1, float y1, float x2, float y2) {
        int framebufferHeight = MinecraftClient.getInstance().getWindow().getFramebufferHeight();
        Vector4f topLeft = new Vector4f(x1, y1, 0, 1);
        Vector4f bottomRight = new Vector4f(x2, y2, 0, 1);
        topLeft.transform(this.matrices.peek().getModel());
        bottomRight.transform(this.matrices.peek().getModel());
        return new int[]{
                (int) Math.round(topLeft.getX() * this.pixelScale),
                framebufferHeight - (int) Math.round(bottomRight.getY() * this.pixelScale),
                (int) Math.round(bottomRight.getX() * this.pixelScale),
                framebufferHeight - (int) Math.round(topLeft.getY() * this.pixelScale)
        };
    }

    private static int[] intersect(int[] a, int[] b) {
        return new int[]{Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.min(a[2], b[2]), Math.min(a[3], b[3])};
    }

    private static void applyClip(int[] clip) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(clip[0], clip[1], Math.max(0, clip[2] - clip[0]), Math.max(0, clip[3] - clip[1]));
    }

    public boolean blur(float x1, float y1, float x2, float y2) {
        Window window = MinecraftClient.getInstance().getWindow();
        int[] area = this.toPixels(x1, y1, x2, y2);
        int[] visible = intersect(area, new int[]{0, 0, window.getFramebufferWidth(), window.getFramebufferHeight()});
        int[] clip = this.clips.peek();
        if (clip != null) visible = intersect(visible, clip);
        if (visible[0] >= visible[2] || visible[1] >= visible[3]) return true;

        if (clip != null) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        boolean captured = BackgroundBlur.capture(visible, this.pixelScale);
        if (clip != null) applyClip(clip);
        if (captured) BackgroundBlur.draw(this.matrices.peek().getModel(), x1, y1, x2, y2, area);
        return captured;
    }

    public void fill(float x1, float y1, float x2, float y2, int color) {
        this.quad(x1, y1, x2, y2, color, color, color, color);
    }

    public void horizontalGradient(float x1, float y1, float x2, float y2, int left, int right) {
        this.quad(x1, y1, x2, y2, left, right, right, left);
    }

    public void verticalGradient(float x1, float y1, float x2, float y2, int top, int bottom) {
        this.quad(x1, y1, x2, y2, top, top, bottom, bottom);
    }

    public void line(float x1, float y1, float x2, float y2, float thickness, int color) {
        if (x2 < x1) {
            this.line(x2, y2, x1, y1, thickness, color);
            return;
        }
        double length = Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
        if (length == 0) return;
        float offsetX = (float) ((y1 - y2) / length * thickness / 2);
        float offsetY = (float) ((x2 - x1) / length * thickness / 2);
        this.quad(x1 + offsetX, y1 + offsetY, x2 + offsetX, y2 + offsetY, x2 - offsetX, y2 - offsetY, x1 - offsetX, y1 - offsetY, color, color, color, color);
    }

    public Outline outline(float x1, float y1, float x2, float y2) {
        return new Outline(x1, y1, x2, y2);
    }

    private void fadeSteps(float x, float y, int dx, int dy, int steps, int from, int to) {
        for (int i = 0; i < steps; i++) {
            float stepX = x + dx * i;
            float stepY = y + dy * i;
            this.fill(stepX, stepY, stepX + 1, stepY + 1, Colors.lerp(from, to, (i + 1) / (steps + 1F)));
        }
    }

    public void text(StringRenderable text, float x, float y, int color) {
        color = Colors.withAlpha(color, this.alpha);
        if ((color >>> 24) < 4) return;
        this.textRenderer.draw(this.matrices, text, x, y, color);
    }

    public void text(StringRenderable text, float x, float y, int color, int shadowColor) {
        this.text(withoutColor(text), x + 1, y + 1, shadowColor);
        this.text(text, x, y, color);
    }

    private static StringRenderable withoutColor(StringRenderable text) {
        MutableText plain = new LiteralText("");
        text.visit((style, part) -> {
            plain.append(new LiteralText(part).setStyle(style.withColor((TextColor) null)));
            return Optional.empty();
        }, Style.EMPTY);
        return plain;
    }

    private void quad(float x1, float y1, float x2, float y2, int topLeft, int topRight, int bottomRight, int bottomLeft) {
        this.quad(x1, y2, x2, y2, x2, y1, x1, y1, bottomLeft, bottomRight, topRight, topLeft);
    }

    private void quad(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, int color1, int color2, int color3, int color4) {
        Matrix4f model = this.matrices.peek().getModel();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        //need to disable alpha test or GL will delete some outlines?
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
        vertex(buffer, model, x1, y1, Colors.withAlpha(color1, this.alpha));
        vertex(buffer, model, x2, y2, Colors.withAlpha(color2, this.alpha));
        vertex(buffer, model, x3, y3, Colors.withAlpha(color3, this.alpha));
        vertex(buffer, model, x4, y4, Colors.withAlpha(color4, this.alpha));
        buffer.end();
        BufferRenderer.draw(buffer);
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public void texture(Identifier texture, float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int color) {
        color = Colors.withAlpha(color, this.alpha);
        Matrix4f model = this.matrices.peek().getModel();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        MinecraftClient.getInstance().getTextureManager().bindTexture(texture);
        RenderSystem.enableBlend();
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR_TEXTURE);
        vertex(buffer, model, x1, y2, u1, v2, color);
        vertex(buffer, model, x2, y2, u2, v2, color);
        vertex(buffer, model, x2, y1, u2, v1, color);
        vertex(buffer, model, x1, y1, u1, v1, color);
        buffer.end();
        BufferRenderer.draw(buffer);
        RenderSystem.disableBlend();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f model, float x, float y, float u, float v, int argb) {
        buffer.vertex(model, x, y, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).texture(u, v).next();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f model, float x, float y, int argb) {
        buffer.vertex(model, x, y, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).next();
    }

    public class Outline {

        private final float x1;
        private final float y1;
        private final float x2;
        private final float y2;
        private int from;
        private int to;
        private Edge open;
        private int fadeStart;
        private int fadeEnd;
        private int fade;

        private Outline(float x1, float y1, float x2, float y2) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
        }

        public Outline color(int color) {
            return this.gradient(color, color);
        }

        public Outline gradient(int from, int to) {
            this.from = from;
            this.to = to;
            return this;
        }

        public Outline open(Edge open) {
            this.open = open;
            return this;
        }

        public Outline fadeInto(int color, int length) {
            return this.fadeInto(color, color, length);
        }

        public Outline fadeInto(int start, int end, int length) {
            this.fadeStart = start;
            this.fadeEnd = end;
            this.fade = length;
            return this;
        }

        public void draw() {
            float x1 = this.x1;
            float y1 = this.y1;
            float x2 = this.x2;
            float y2 = this.y2;
            int from = this.from;
            int to = this.to;
            Edge open = this.open;
            int fade = open == null ? 0 : this.fade;
            float span = (x2 - x1) + (y2 - y1);
            int topRight = Colors.lerp(from, to, (x2 - x1) / span);
            int bottomLeft = Colors.lerp(from, to, (y2 - y1) / span);
            float left = x1 + (open == Edge.LEFT ? fade : 0);
            float right = x2 - (open == Edge.RIGHT ? fade : 0);
            float sideTop = y1 + (open == Edge.TOP ? fade : 1);
            float sideBottom = y2 - (open == Edge.BOTTOM ? fade : 1);
            if (open != Edge.TOP) {
                UIRenderer.this.horizontalGradient(left, y1, right, y1 + 1, from, topRight);
            }
            if (open != Edge.BOTTOM) {
                UIRenderer.this.horizontalGradient(left, y2 - 1, right, y2, bottomLeft, to);
            }
            if (open != Edge.LEFT) {
                UIRenderer.this.verticalGradient(x1, sideTop, x1 + 1, sideBottom, from, bottomLeft);
            }
            if (open != Edge.RIGHT) {
                UIRenderer.this.verticalGradient(x2 - 1, sideTop, x2, sideBottom, topRight, to);
            }
            if (fade <= 0) return;
            switch (open) {
                case TOP:
                    UIRenderer.this.fadeSteps(x1, sideTop - 1, 0, -1, fade, from, this.fadeStart);
                    UIRenderer.this.fadeSteps(x2 - 1, sideTop - 1, 0, -1, fade, topRight, this.fadeEnd);
                    break;
                case BOTTOM:
                    UIRenderer.this.fadeSteps(x1, sideBottom, 0, 1, fade, bottomLeft, this.fadeStart);
                    UIRenderer.this.fadeSteps(x2 - 1, sideBottom, 0, 1, fade, to, this.fadeEnd);
                    break;
                case LEFT:
                    UIRenderer.this.fadeSteps(left - 1, y1, -1, 0, fade, from, this.fadeStart);
                    UIRenderer.this.fadeSteps(left - 1, y2 - 1, -1, 0, fade, bottomLeft, this.fadeEnd);
                    break;
                case RIGHT:
                    UIRenderer.this.fadeSteps(right, y1, 1, 0, fade, topRight, this.fadeStart);
                    UIRenderer.this.fadeSteps(right, y2 - 1, 1, 0, fade, to, this.fadeEnd);
                    break;
            }
        }
    }
}
