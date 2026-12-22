package com.mcsrranked.pickaxeui.render;

import com.mcsrranked.pickaxeui.mixin.GlBlendStateAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBlendState;
import net.minecraft.client.gl.PostProcessShader;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.math.Matrix4f;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

import java.io.IOException;

final class BackgroundBlur {

    private static Framebuffer target;
    private static Framebuffer swap;
    private static PostProcessShader horizontal;
    private static PostProcessShader vertical;
    private static boolean failed;

    private BackgroundBlur() {
    }

    static boolean capture(int[] area, double pixelScale) {
        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        if (!prepare((main.textureWidth + 1) / 2, (main.textureHeight + 1) / 2)) return false;

        int radius = (int) Math.round(1.5 * pixelScale);
        horizontal.getProgram().getUniformByNameOrDummy("Radius").set((float) radius);
        vertical.getProgram().getUniformByNameOrDummy("Radius").set((float) radius);

        int left = Math.max(0, area[0] / 2 - 1);
        int bottom = Math.max(0, area[1] / 2 - 1);
        int right = Math.min(target.textureWidth, (area[2] + 1) / 2 + 1);
        int top = Math.min(target.textureHeight, (area[3] + 1) / 2 + 1);
        int copyLeft = Math.max(0, left - radius);
        int copyBottom = Math.max(0, bottom - radius);
        int copyRight = Math.min(target.textureWidth, right + radius);
        int copyTop = Math.min(target.textureHeight, top + radius);

        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target.fbo);
        int evenRight = Math.min(copyRight, main.textureWidth / 2);
        int evenTop = Math.min(copyTop, main.textureHeight / 2);
        copyHalved(main, copyLeft, copyBottom, evenRight, evenTop);
        copyHalved(main, evenRight, copyBottom, copyRight, evenTop);
        copyHalved(main, copyLeft, evenTop, evenRight, copyTop);
        copyHalved(main, evenRight, evenTop, copyRight, copyTop);

        GlBlendState blendState = GlBlendStateAccessor.getActiveBlendState();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, copyBottom, right - left, copyTop - copyBottom);
        horizontal.render(0);
        GL11.glScissor(left, bottom, right - left, top - bottom);
        vertical.render(0);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlBlendStateAccessor.setActiveBlendState(blendState);
        main.beginWrite(true);
        return true;
    }

    private static void copyHalved(Framebuffer main, int left, int bottom, int right, int top) {
        if (left >= right || bottom >= top) return;
        GL30.glBlitFramebuffer(left * 2, bottom * 2, Math.min(main.textureWidth, right * 2), Math.min(main.textureHeight, top * 2),
                left, bottom, right, top, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
    }

    static void draw(Matrix4f model, float x1, float y1, float x2, float y2, int[] area) {
        float u1 = area[0] / 2F / target.textureWidth;
        float u2 = area[2] / 2F / target.textureWidth;
        float v1 = area[3] / 2F / target.textureHeight;
        float v2 = area[1] / 2F / target.textureHeight;
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.disableAlphaTest();
        RenderSystem.color4f(1, 1, 1, 1);
        RenderSystem.bindTexture(target.colorAttachment);
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE);
        buffer.vertex(model, x1, y2, 0).texture(u1, v2).next();
        buffer.vertex(model, x2, y2, 0).texture(u2, v2).next();
        buffer.vertex(model, x2, y1, 0).texture(u2, v1).next();
        buffer.vertex(model, x1, y1, 0).texture(u1, v1).next();
        buffer.end();
        BufferRenderer.draw(buffer);
        RenderSystem.defaultBlendFunc();
    }

    private static boolean prepare(int width, int height) {
        if (failed) return false;
        if (target != null && target.textureWidth == width && target.textureHeight == height) return true;

        boolean mac = MinecraftClient.IS_SYSTEM_MAC;
        if (target == null) {
            ResourceManager resources = MinecraftClient.getInstance().getResourceManager();
            target = new Framebuffer(width, height, false, mac);
            swap = new Framebuffer(width, height, false, mac);
            try {
                horizontal = new PostProcessShader(resources, "blur", target, swap);
                vertical = new PostProcessShader(resources, "blur", swap, target);
            } catch (IOException exception) {
                LogManager.getLogger("PickaxeUI").error("Failed to load the blur shader", exception);
                failed = true;
                MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
                return false;
            }
            horizontal.getProgram().getUniformByNameOrDummy("BlurDir").set(1F, 0F);
            vertical.getProgram().getUniformByNameOrDummy("BlurDir").set(0F, 1F);
        } else {
            target.resize(width, height, mac);
            swap.resize(width, height, mac);
        }

        target.setTexFilter(GL11.GL_LINEAR);
        RenderSystem.bindTexture(target.colorAttachment);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        Matrix4f projection = Matrix4f.projectionMatrix(width, height, 0.1F, 1000F);
        horizontal.setProjectionMatrix(projection);
        vertical.setProjectionMatrix(projection);
        MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
        return true;
    }
}
