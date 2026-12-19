package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector4f;
import net.minecraft.text.StringRenderable;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

public class UIRenderer {

    private final MatrixStack matrices;
    private final TextRenderer textRenderer;
    private final double pixelScale;
    private final Deque<int[]> clips = new ArrayDeque<>();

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

    public float snap(double value) {
        return (float) (Math.floor(value * this.pixelScale) / this.pixelScale);
    }

    public void pushClip(float x, float y, float width, float height) {
        int framebufferHeight = MinecraftClient.getInstance().getWindow().getFramebufferHeight();
        Vector4f topLeft = new Vector4f(x, y, 0, 1);
        Vector4f bottomRight = new Vector4f(x + width, y + height, 0, 1);
        topLeft.transform(this.matrices.peek().getModel());
        bottomRight.transform(this.matrices.peek().getModel());
        int left = (int) Math.round(topLeft.getX() * this.pixelScale);
        int right = (int) Math.round(bottomRight.getX() * this.pixelScale);
        int top = framebufferHeight - (int) Math.round(topLeft.getY() * this.pixelScale);
        int bottom = framebufferHeight - (int) Math.round(bottomRight.getY() * this.pixelScale);

        int[] outer = this.clips.peek();
        int[] clip = outer == null
                ? new int[]{left, bottom, right, top}
                : new int[]{Math.max(left, outer[0]), Math.max(bottom, outer[1]), Math.min(right, outer[2]), Math.min(top, outer[3])};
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

    private static void applyClip(int[] clip) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(clip[0], clip[1], Math.max(0, clip[2] - clip[0]), Math.max(0, clip[3] - clip[1]));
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

    public void outline(float x1, float y1, float x2, float y2, int color) {
        this.fill(x1, y1, x2, y1 + 1, color);
        this.fill(x1, y2 - 1, x2, y2, color);
        this.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
        this.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
    }

    public void gradientOutline(float x1, float y1, float x2, float y2, int from, int to, Edge open) {
        this.gradientOutline(x1, y1, x2, y2, from, to, open, 0, 0);
    }

    public void gradientOutline(float x1, float y1, float x2, float y2, int from, int to, Edge open, int openColor, int fade) {
        float span = (x2 - x1) + (y2 - y1);
        int topRight = Colors.lerp(from, to, (x2 - x1) / span);
        int bottomLeft = Colors.lerp(from, to, (y2 - y1) / span);
        float left = x1 + (open == Edge.LEFT ? fade : 0);
        float right = x2 - (open == Edge.RIGHT ? fade : 0);
        float sideTop = y1 + (open == Edge.TOP ? fade : 1);
        float sideBottom = y2 - (open == Edge.BOTTOM ? fade : 1);
        if (open != Edge.TOP) {
            this.horizontalGradient(left, y1, right, y1 + 1, from, topRight);
        }
        if (open != Edge.BOTTOM) {
            this.horizontalGradient(left, y2 - 1, right, y2, bottomLeft, to);
        }
        if (open != Edge.LEFT) {
            this.verticalGradient(x1, sideTop, x1 + 1, sideBottom, from, bottomLeft);
        }
        if (open != Edge.RIGHT) {
            this.verticalGradient(x2 - 1, sideTop, x2, sideBottom, topRight, to);
        }
        if (open == null || fade <= 0) return;
        switch (open) {
            case TOP:
                this.fadeSteps(x1, sideTop - 1, 0, -1, fade, from, openColor);
                this.fadeSteps(x2 - 1, sideTop - 1, 0, -1, fade, topRight, openColor);
                break;
            case BOTTOM:
                this.fadeSteps(x1, sideBottom, 0, 1, fade, bottomLeft, openColor);
                this.fadeSteps(x2 - 1, sideBottom, 0, 1, fade, to, openColor);
                break;
            case LEFT:
                this.fadeSteps(left - 1, y1, -1, 0, fade, from, openColor);
                this.fadeSteps(left - 1, y2 - 1, -1, 0, fade, bottomLeft, openColor);
                break;
            case RIGHT:
                this.fadeSteps(right, y1, 1, 0, fade, topRight, openColor);
                this.fadeSteps(right, y2 - 1, 1, 0, fade, to, openColor);
                break;
        }
    }

    private void fadeSteps(float x, float y, int dx, int dy, int steps, int from, int to) {
        for (int i = 0; i < steps; i++) {
            float stepX = x + dx * i;
            float stepY = y + dy * i;
            this.fill(stepX, stepY, stepX + 1, stepY + 1, Colors.lerp(from, to, (i + 1) / (steps + 1F)));
        }
    }

    public void text(StringRenderable text, float x, float y, int color) {
        if ((color >>> 24) < 4) return;
        this.textRenderer.draw(this.matrices, text, x, y, color);
    }

    public void text(StringRenderable text, float x, float y, int color, int shadowColor) {
        this.text(text, x + 1, y + 1, shadowColor);
        this.text(text, x, y, color);
    }

    private void quad(float x1, float y1, float x2, float y2, int topLeft, int topRight, int bottomRight, int bottomLeft) {
        Matrix4f model = this.matrices.peek().getModel();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        //need to disable alpha test or GL will delete some outlines?
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
        vertex(buffer, model, x1, y2, bottomLeft);
        vertex(buffer, model, x2, y2, bottomRight);
        vertex(buffer, model, x2, y1, topRight);
        vertex(buffer, model, x1, y1, topLeft);
        buffer.end();
        BufferRenderer.draw(buffer);
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f model, float x, float y, int argb) {
        buffer.vertex(model, x, y, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).next();
    }
}
