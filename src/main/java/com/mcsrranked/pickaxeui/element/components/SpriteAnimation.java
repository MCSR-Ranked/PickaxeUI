package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public class SpriteAnimation extends Component {

    private final List<Frame> frames = new ArrayList<>();
    private int duration;
    private float scale = 1;
    private long startedAt;
    private boolean started;

    public SpriteAnimation addFrame(Icon icon, int durationMs) {
        this.duration += durationMs;
        this.frames.add(new Frame(icon, this.duration));
        return this;
    }

    public SpriteAnimation addSheet(Identifier texture, int sheetWidth, int sheetHeight, int frameWidth, int frameHeight, int frameMs) {
        for (int y = 0; y + frameHeight <= sheetHeight; y += frameHeight) {
            for (int x = 0; x + frameWidth <= sheetWidth; x += frameWidth) {
                this.addFrame(Icon.texture(texture, x, y, frameWidth, frameHeight, sheetWidth, sheetHeight), frameMs);
            }
        }
        return this;
    }

    public SpriteAnimation setScale(float scale) {
        this.scale = scale;
        return this;
    }

    public void start() {
        this.started = true;
        this.startedAt = Util.getMeasuringTimeMs();
    }

    public boolean isStarted() {
        return this.started;
    }

    public long getElapsed() {
        return this.started ? Util.getMeasuringTimeMs() - this.startedAt : 0;
    }

    public int getDuration() {
        return this.duration;
    }

    public boolean isFinished() {
        return this.started && this.getElapsed() >= this.duration;
    }

    private Icon getIcon() {
        long elapsed = this.getElapsed();
        for (Frame frame : this.frames) {
            if (elapsed < frame.end) return frame.icon;
        }
        return this.frames.get(this.frames.size() - 1).icon;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (!this.started || this.frames.isEmpty()) return;
        Icon icon = this.getIcon();
        MatrixStack matrices = renderer.getMatrices();
        matrices.push();
        matrices.translate(renderer.snap(this.x + (this.width - icon.getWidth() * this.scale) / 2), renderer.snap(this.y + (this.height - icon.getHeight() * this.scale) / 2), 0);
        matrices.scale(this.scale, this.scale, 1);
        icon.draw(renderer, 0, 0, Palette.WHITE);
        matrices.pop();
    }

    private static class Frame {

        private final Icon icon;
        private final int end;

        private Frame(Icon icon, int end) {
            this.icon = icon;
            this.end = end;
        }
    }
}
