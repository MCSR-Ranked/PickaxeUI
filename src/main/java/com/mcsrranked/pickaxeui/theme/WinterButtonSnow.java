package com.mcsrranked.pickaxeui.theme;

import com.mcsrranked.pickaxeui.render.Edge;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

final class WinterButtonSnow {

    private static final long LONGEST_FALL = 2000L;

    private final float phaseLong;
    private final float phaseMid;
    private final float phaseShort;
    private final float dripLeft;
    private final float dripRight;
    private long fallStart = -1L;
    private long fallEnd = -1L;
    private int[] hiddenCycles = null;
    private List<Quad> quads = null;
    private int quadsWidth;
    private int quadsHeight;
    private float quadsStep;
    private Edge quadsBar;

    WinterButtonSnow(int x, int y, int width) {
        Random random = new Random(x * 341873128712L + y * 132897987541L + width);
        this.phaseLong = random.nextFloat() * WinterSnow.FULL_TURN;
        this.phaseMid = random.nextFloat() * WinterSnow.FULL_TURN;
        this.phaseShort = random.nextFloat() * WinterSnow.FULL_TURN;
        this.dripLeft = 2.5F + random.nextFloat() * 3.5F;
        this.dripRight = 2.5F + random.nextFloat() * 3.5F;
    }

    void renderFlakes(Matrix4f matrix, float x, float y, int width, int height, float alpha, boolean active, boolean hovered) {
        long now = Util.getMeasuringTimeMs();
        if (active && hovered) {
            if (this.fallStart < 0L) {
                this.fallStart = now;
                this.hiddenCycles = null;
            } else if (this.fallEnd >= 0L) {
                this.hideFlakesStartedWhileStopped(width, now - this.fallStart);
            }
            this.fallEnd = -1L;
        } else if (this.fallStart >= 0L) {
            if (this.fallEnd < 0L) this.fallEnd = now;
            if (now - this.fallEnd > LONGEST_FALL) this.fallStart = -1L;
        }
        if (this.fallStart >= 0L) this.drawFlakes(matrix, x, y, width, height, alpha, now - this.fallStart);
    }

    void renderSnow(Matrix4f matrix, float x, float y, int width, int height, float step, Edge bar, float alpha, boolean active) {
        if (this.quads == null || this.quadsWidth != width || this.quadsHeight != height || this.quadsStep != step || this.quadsBar != bar) {
            this.quads = this.createQuads(width, height, step, bar);
            this.quadsWidth = width;
            this.quadsHeight = height;
            this.quadsStep = step;
            this.quadsBar = bar;
        }

        float snow = active ? 0.94F : 0.49F;
        float shade = active ? 0.84F : 0.42F;
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(7, VertexFormats.POSITION_COLOR);
        for (Quad quad : this.quads) {
            WinterSnow.addCapQuad(buffer, matrix, x + quad.left, x + quad.right, y + quad.top, y + quad.bottom, quad.shaded ? shade : snow, alpha);
        }
        Tessellator.getInstance().draw();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private List<Quad> createQuads(int width, int height, float step, Edge bar) {
        List<Quad> quads = new ArrayList<>();
        if (bar == Edge.LEFT || bar == Edge.RIGHT) {
            this.addSideQuads(quads, width, height, step, bar == Edge.RIGHT);
            return quads;
        }

        float[] depths = bar == Edge.BOTTOM ? this.pileHeights(width, step) : this.capDepths(width, height, step);
        for (int column = 0; column < depths.length; column++) {
            float left = column * step;
            float depth = depths[column];
            if (bar != null) depth = Math.max(Math.min(left, width - left) < 1.0F ? 5.5F : 2.0F, depth);
            if (depth <= 0.0F) continue;

            float top = bar == Edge.BOTTOM ? height - depth : 0;
            float split = top + Math.max(0.0F, depth - 0.9F);
            quads.add(new Quad(left, top, left + step, split, false));
            quads.add(new Quad(left, split, left + step, top + depth, true));
        }
        return quads;
    }

    private float[] pileHeights(int width, float step) {
        float lumps = Math.max(1.5F, width / 16.0F);
        float[] heights = new float[(int) (width / step)];
        for (int column = 0; column < heights.length; column++) {
            float offset = column * step;
            float edgeDistance = Math.min(offset, width - offset);
            float corner = (float) Math.exp(-edgeDistance / 2.2F);
            float drip = offset < width / 2.0F ? this.dripLeft : this.dripRight;
            float wave = WinterSnow.wave(WinterSnow.FULL_TURN * lumps * offset / width, this.phaseLong, this.phaseMid, this.phaseShort);
            heights[column] = 3.0F + 0.9F * wave + (0.8F + 0.57F * drip) * corner;
        }
        return heights;
    }

    private void addSideQuads(List<Quad> quads, int width, int height, float step, boolean mirrored) {
        int columns = (int) (Math.min(width, 12) / step);
        for (int row = 0; row < height / step; row++) {
            float y = row * step;
            int start = 0;
            for (int column = 0; column < columns; column = start) {
                int kind = this.sideKind(column * step, y, height);
                start = column + 1;
                while (start < columns && this.sideKind(start * step, y, height) == kind) start++;
                if (kind == 0) continue;
                float left = mirrored ? width - start * step : column * step;
                quads.add(new Quad(left, y, left + (start - column) * step, y + step, kind == 2));
            }
        }
    }

    private int sideKind(float distance, float y, int height) {
        if (!this.isSideSnow(distance, y, height)) return 0;
        boolean edge = !this.isSideSnow(distance + 0.9F, y, height) || y < height / 2.0F && !this.isSideSnow(distance, y + 0.9F, height);
        return edge ? 2 : 1;
    }

    private boolean isSideSnow(float distance, float y, int height) {
        float strip = Math.max(2.0F, 2.85F + 0.7F * WinterSnow.wave(y * 0.7F, this.phaseLong, this.phaseMid, this.phaseShort));
        if (distance < strip) return true;

        float overhang = distance / (4.1F + 0.57F * this.dripLeft);
        float overhangDepth = 3.0F + 0.35F * WinterSnow.wave(distance * 0.9F, this.phaseLong, this.phaseMid, this.phaseShort);
        if (overhang < 1 && y < overhangDepth * MathHelper.sqrt(1.0F - overhang * overhang)) return true;

        float pile = distance / (6.0F + 0.86F * this.dripRight);
        return pile < 1 && height - y < Math.min(5.5F, height * 0.27F) * 0.5F * (1.0F + MathHelper.cos(pile * WinterSnow.FULL_TURN / 2.0F));
    }

    private float[] capDepths(int width, int height, float step) {
        float size = MathHelper.clamp(Math.min(width, height) / 20.0F, 0.6F, 1.0F);
        float lumps = Math.max(1.5F, width / 16.0F);
        float dripLength = size * MathHelper.clamp(width / 100.0F, 0.35F, 1.0F);
        float dripPeak = 1.7F * size;
        float dripSpread = 1.25F * size;

        float[] depths = new float[(int) (width / step)];
        for (int column = 0; column < depths.length; column++) {
            float offset = column * step;
            float depth = size * (3.2F + WinterSnow.wave(WinterSnow.FULL_TURN * lumps * offset / width, this.phaseLong, this.phaseMid, this.phaseShort));
            float edgeDistance = Math.min(offset, width - offset);
            float fromPeak = (edgeDistance - dripPeak) / dripSpread;
            float drip = (float) Math.exp(-fromPeak * fromPeak) * (1.0F + 0.2F * MathHelper.sin(edgeDistance * 3.1F + this.phaseShort));
            depth += dripLength * (offset < width / 2.0F ? this.dripLeft : this.dripRight) * drip;
            float edge = 1.0F - Math.min(1.0F, edgeDistance / (1.6F * size));
            depths[column] = depth * MathHelper.sqrt(1.0F - edge * edge);
        }

        return depths;
    }

    private void drawFlakes(Matrix4f matrix, float x, float y, int width, int height, float alpha, long elapsed) {
        int flakes = flakeCount(width);
        long stoppedAt = this.fallEnd < 0L ? Long.MAX_VALUE : this.fallEnd - this.fallStart;

        MinecraftClient.getInstance().getTextureManager().bindTexture(WinterSnow.WEATHER_SNOW);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(7, VertexFormats.POSITION_COLOR_TEXTURE);
        for (int flake = 0; flake < flakes; flake++) {
            long period = this.flakePeriod(flake);
            long sinceStart = this.flakeSinceStart(flake, period, elapsed);
            if (sinceStart < 0L) continue;

            int cycle = (int) (sinceStart / period);
            if (elapsed - sinceStart + cycle * period > stoppedAt) continue;
            if (this.hiddenCycles != null && flake < this.hiddenCycles.length && this.hiddenCycles[flake] == cycle) continue;

            float progress = (sinceStart % period) / (float) period;
            float sway = MathHelper.sin(progress * WinterSnow.FULL_TURN + WinterSnow.random(this.phaseLong, flake,2) * WinterSnow.FULL_TURN);
            float left = x + 3.0F + WinterSnow.random(this.phaseLong, flake,cycle + 3) * (width - 9.0F) + sway;
            float top = y + 3.0F + progress * (height - 8.0F);
            float opacity = alpha * Math.min(1.0F, (1.0F - progress) / 0.2F);
            WinterSnow.addFlake(buffer, matrix, left, top, 3.0F, WinterSnow.random(this.phaseLong, flake,cycle + 4), opacity);
        }
        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }

    private void hideFlakesStartedWhileStopped(int width, long elapsed) {
        int flakes = flakeCount(width);
        if (this.hiddenCycles == null || this.hiddenCycles.length != flakes) {
            this.hiddenCycles = new int[flakes];
            Arrays.fill(this.hiddenCycles, -1);
        }

        long stoppedAt = this.fallEnd - this.fallStart;
        for (int flake = 0; flake < flakes; flake++) {
            long period = this.flakePeriod(flake);
            long sinceStart = this.flakeSinceStart(flake, period, elapsed);
            if (sinceStart < 0L) continue;

            int cycle = (int) (sinceStart / period);
            if (elapsed - sinceStart + cycle * period > stoppedAt) this.hiddenCycles[flake] = cycle;
        }
    }

    private static int flakeCount(int width) {
        return Math.max(2, width / 20);
    }

    private long flakePeriod(int flake) {
        return 1100L + (long) (WinterSnow.random(this.phaseLong, flake,0) * (LONGEST_FALL - 1100L));
    }

    private long flakeSinceStart(int flake, long period, long elapsed) {
        return elapsed - (long) (WinterSnow.random(this.phaseLong, flake,1) * period);
    }

    private static class Quad {

        private final float left;
        private final float top;
        private final float right;
        private final float bottom;
        private final boolean shaded;

        private Quad(float left, float top, float right, float bottom, boolean shaded) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.shaded = shaded;
        }
    }
}
