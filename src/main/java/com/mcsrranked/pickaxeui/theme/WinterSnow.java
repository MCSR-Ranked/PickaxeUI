package com.mcsrranked.pickaxeui.theme;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;

final class WinterSnow {

    static final float FULL_TURN = 6.2831855F;
    static final Identifier WEATHER_SNOW = new Identifier("textures/environment/snow.png");
    private static final int[] FLAKE_U = {23, 55, 29};
    private static final int[] FLAKE_V = {19, 15, 44};

    private WinterSnow() {}

    static float random(float seed, int flake, int salt) {
        double value = Math.sin(seed * 12.9898 + flake * 78.233 + salt * 37.719) * 43758.5453;
        return (float) (value - Math.floor(value));
    }

    static float wave(float position, float phaseLong, float phaseMid, float phaseShort) {
        return 0.6F * MathHelper.sin(position + phaseLong)
                + 0.33F * MathHelper.sin(position * 2.3F + phaseMid)
                + 0.17F * MathHelper.sin(position * 0.45F + phaseShort);
    }

    static void addFlake(BufferBuilder buffer, Matrix4f matrix, float left, float top, float size, float typeRandom, float opacity) {
        int type = (int) (typeRandom * FLAKE_U.length);
        float u = FLAKE_U[type] / 64.0F;
        float v = FLAKE_V[type] / 256.0F;
        float uSize = 3.0F / 64.0F;
        float vSize = 3.0F / 256.0F;
        buffer.vertex(matrix, left, top + size, 0.0F).color(0.94F, 0.94F, 1.0F, opacity).texture(u, v + vSize).next();
        buffer.vertex(matrix, left + size, top + size, 0.0F).color(0.94F, 0.94F, 1.0F, opacity).texture(u + uSize, v + vSize).next();
        buffer.vertex(matrix, left + size, top, 0.0F).color(0.94F, 0.94F, 1.0F, opacity).texture(u + uSize, v).next();
        buffer.vertex(matrix, left, top, 0.0F).color(0.94F, 0.94F, 1.0F, opacity).texture(u, v).next();
    }

    static void addCapQuad(BufferBuilder buffer, Matrix4f matrix, float left, float right, float top, float bottom, float light, float opacity) {
        float blue = Math.min(1.0F, light * 1.08F);
        buffer.vertex(matrix, left, bottom, 0.0F).color(light, light, blue, opacity).next();
        buffer.vertex(matrix, right, bottom, 0.0F).color(light, light, blue, opacity).next();
        buffer.vertex(matrix, right, top, 0.0F).color(light, light, blue, opacity).next();
        buffer.vertex(matrix, left, top, 0.0F).color(light, light, blue, opacity).next();
    }
}
