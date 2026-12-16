package com.mcsrranked.pickaxeui.render;

import net.minecraft.util.Util;

public class AnimatedValue {

    private float from;
    private float to;
    private long start;
    private long duration;

    public AnimatedValue(float value) {
        this.from = value;
        this.to = value;
    }

    public void animateTo(float target, long durationMs) {
        if (target == this.to) return;
        this.from = this.get();
        this.to = target;
        this.start = Util.getMeasuringTimeMs();
        this.duration = durationMs;
    }

    public float get() {
        if (this.duration <= 0) return this.to;
        float progress = (Util.getMeasuringTimeMs() - this.start) / (float) this.duration;
        if (progress >= 1) return this.to;
        return this.from + (this.to - this.from) * progress;
    }
}
