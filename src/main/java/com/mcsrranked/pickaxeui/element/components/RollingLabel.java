package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class RollingLabel extends Component {

    private Label previous;
    private Label label;
    private int scale = 1;
    private long startedAt;
    private int duration;

    public RollingLabel(Text text) {
        this.label = new Label(text);
    }

    public RollingLabel setScale(int scale) {
        this.scale = scale;
        this.label.setScale(scale);
        return this;
    }

    public RollingLabel setText(Text text) {
        this.previous = null;
        this.label = new Label(text).setScale(this.scale);
        return this;
    }

    public void rollTo(Text text, int durationMs) {
        this.previous = this.label;
        this.label = new Label(text).setScale(this.scale);
        this.startedAt = Util.getMeasuringTimeMs();
        this.duration = durationMs;
    }

    public boolean isRolling() {
        return this.previous != null && Util.getMeasuringTimeMs() - this.startedAt < this.duration;
    }

    private float getProgress() {
        if (!this.isRolling()) return 1;
        float left = 1 - (Util.getMeasuringTimeMs() - this.startedAt) / (float) this.duration;
        return 1 - left * left * left;
    }

    public float getTextWidth() {
        float width = this.label.getTextWidth();
        return this.isRolling() ? this.previous.getTextWidth() + (width - this.previous.getTextWidth()) * this.getProgress() : width;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (!this.isRolling()) {
            this.draw(renderer, this.label, 0, 1);
            return;
        }
        float progress = this.getProgress();
        float distance = this.height / 2 + 5 * this.scale;
        float clipWidth = Math.max(this.width, Math.max(this.previous.getTextWidth(), this.label.getTextWidth()) + this.scale * 2);
        renderer.pushClip(this.x + (this.width - clipWidth) / 2, this.y, clipWidth, this.height);
        this.draw(renderer, this.previous, distance * progress, 1 - progress);
        this.draw(renderer, this.label, distance * (progress - 1), progress);
        renderer.popClip();
    }

    private void draw(UIRenderer renderer, Label label, float offset, float alpha) {
        int textWidth = label.getTextWidth();
        float outerAlpha = renderer.getAlpha();
        renderer.setAlpha(outerAlpha * alpha);
        label.setBounds(renderer.snap(this.x + (this.width - textWidth) / 2), this.y + offset, textWidth, this.height);
        label.render(renderer, 0, 0, 0);
        renderer.setAlpha(outerAlpha);
    }
}
