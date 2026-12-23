package com.mcsrranked.pickaxeui.render;

import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;

public final class Colors {

    private Colors() {
    }

    public static MutableText text(String text, int color) {
        return text(new LiteralText(text), color);
    }

    public static MutableText text(MutableText text, int color) {
        return text.styled(style -> style.withColor(TextColor.fromRgb(color & 0xFFFFFF)));
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.round((argb >>> 24) * Math.max(0, Math.min(1, alpha)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int lerp(int from, int to, float progress) {
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int start = from >>> shift & 0xFF;
            int end = to >>> shift & 0xFF;
            color |= Math.round(start + (end - start) * progress) << shift;
        }
        return color;
    }
}
