package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class LoadingIndicator extends Component {

    private static final int DOTS = 3;
    private static final int DOT_SIZE = 4;
    private static final int DOT_STEP = 7;
    private static final int BAR_HEIGHT = 6;
    private static final int TEXT_GAP = 5;

    private final Label label = new Label(new LiteralText("")).setAlign(Label.Align.CENTER).setStyle(Label.Style.SECONDARY);
    private Supplier<Text> text = () -> new LiteralText("Loading...");
    private DoubleSupplier progress = () -> -1;
    private ProgressBar bar = new ProgressBar(this.progress);

    public LoadingIndicator setText(Supplier<Text> text) {
        this.text = text;
        return this;
    }

    public LoadingIndicator setProgress(DoubleSupplier progress) {
        this.progress = progress;
        this.bar = new ProgressBar(progress);
        return this;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        double value = this.progress.getAsDouble();
        boolean known = value >= 0;
        boolean hasText = this.text != null || known;
        float top = renderer.snap(this.y + (this.height - BAR_HEIGHT - (hasText ? TEXT_GAP + Label.LINE_HEIGHT : 0)) / 2);
        if (known) {
            float barWidth = Math.min(100, this.width);
            this.bar.setBounds(renderer.snap(this.x + (this.width - barWidth) / 2), top, barWidth, BAR_HEIGHT);
            this.bar.render(renderer, mouseX, mouseY, delta);
        } else {
            this.renderDots(renderer, top + 1);
        }

        if (!hasText) return;
        Text percent = new LiteralText(Math.round(Math.min(1, value) * 100) + "%");
        Text shown = !known ? this.text.get() : this.text == null ? percent : this.text.get().shallowCopy().append(" ").append(percent);
        this.label.setText(() -> shown);
        this.label.setBounds(this.x + 0.5F, top + BAR_HEIGHT + TEXT_GAP, this.width, Label.LINE_HEIGHT);
        this.label.render(renderer, mouseX, mouseY, delta);
    }

    private void renderDots(UIRenderer renderer, float dotY) {
        float dotX = renderer.snap(this.x + (this.width - (DOTS - 1) * DOT_STEP - DOT_SIZE) / 2);
        long lit = Util.getMeasuringTimeMs() / 500 % DOTS;
        for (int i = 0; i < DOTS; i++) {
            float left = dotX + i * DOT_STEP;
            renderer.fill(left, dotY, left + DOT_SIZE, dotY + DOT_SIZE, i == lit ? Palette.SHINY_GREEN : Colors.withAlpha(Palette.SMOKE, 0.3F));
        }
    }
}
