package com.mcsrranked.pickaxeui.theme;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;

import java.util.Random;

public final class FallingSnow {

    private static final float FLAKE_SIZE = 6.0F;
    private final long startTime = Util.getMeasuringTimeMs();
    private final float seed = new Random().nextFloat() * 1000.0F;

    public void render(MatrixStack matrices) {
        Window window = MinecraftClient.getInstance().getWindow();
        this.render(matrices, window.getScaledWidth(), window.getScaledHeight());
    }

    public void render(MatrixStack matrices, int width, int height) {
        Matrix4f matrix = matrices.peek().getModel();
        long elapsed = Util.getMeasuringTimeMs() - this.startTime;
        int flakes = Math.max(24, width * height / 2400);

        MinecraftClient.getInstance().getTextureManager().bindTexture(WinterSnow.WEATHER_SNOW);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(7, VertexFormats.POSITION_COLOR_TEXTURE);
        for (int flake = 0; flake < flakes; flake++) {
            long period = 3500L + (long) (WinterSnow.random(this.seed, flake, 0) * 3000L);
            long position = elapsed + (long) (WinterSnow.random(this.seed, flake, 1) * period);
            int cycle = (int) (position / period);
            float progress = (position % period) / (float) period;

            float sway = 6.0F * MathHelper.sin(progress * WinterSnow.FULL_TURN * 2.0F + WinterSnow.random(this.seed, flake, 2) * WinterSnow.FULL_TURN);
            float left = WinterSnow.random(this.seed, flake, cycle + 3) * width + sway;
            float top = progress * (height + FLAKE_SIZE) - FLAKE_SIZE;
            WinterSnow.addFlake(buffer, matrix, left, top, FLAKE_SIZE, WinterSnow.random(this.seed, flake, cycle + 4), 1.0F);
        }
        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }
}
