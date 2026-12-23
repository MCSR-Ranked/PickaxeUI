package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.AnimatedValue;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.util.Util;

import java.util.function.DoubleSupplier;

public class ProgressBar extends Component {

    private static final int GLIDE_MS = 150;
    private static final int HIDDEN_MS = 250;

    private final DoubleSupplier progress;
    private final AnimatedValue shown = new AnimatedValue(0);
    private int color = Palette.SHINY_GREEN;
    private long lastRender;

    public ProgressBar(DoubleSupplier progress) {
        this.progress = progress;
    }

    public ProgressBar setColor(int color) {
        this.color = color;
        return this;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        double value = this.progress.getAsDouble();
        float target = value > 0 ? (float) Math.min(1, value) : 0;
        long now = Util.getMeasuringTimeMs();
        boolean reappeared = now - this.lastRender > HIDDEN_MS;
        this.shown.animateTo(target, reappeared || target < this.shown.get() ? 0 : GLIDE_MS);
        this.lastRender = now;

        float right = this.x + this.width;
        float bottom = this.y + this.height;
        renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.DARK, 0.6F));
        renderer.outline(this.x, this.y, right, bottom).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        renderer.fill(this.x + 1, this.y + 1, renderer.snap(this.x + 1 + (this.width - 2) * this.shown.get()), bottom - 1, this.color);
    }
}
