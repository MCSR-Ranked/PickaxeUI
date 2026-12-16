package com.mcsrranked.pickaxeui.render;

public final class Colors {

    private Colors() {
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
