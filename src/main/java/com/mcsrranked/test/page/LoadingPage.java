package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.LoadingIndicator;
import com.mcsrranked.pickaxeui.element.components.ProgressBar;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import com.mcsrranked.pickaxeui.element.containers.StatusMessage;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public class LoadingPage extends TestPage {

    private final List<Label> labels = new ArrayList<>();
    private final List<Panel> panels = new ArrayList<>();
    private final List<Component> contents = new ArrayList<>();
    private final ProgressBar[] bars = {
            new ProgressBar(() -> loop(4000)),
            new ProgressBar(() -> Math.floor(loop(4000) * 5) / 4),
            new ProgressBar(() -> loop(4000)).setColor(Palette.YELLOW)
    };
    private int presses;

    public LoadingPage() {
        super("Loading");
    }

    private static double loop(int duration) {
        return (double) (Util.getMeasuringTimeMs() % duration) / duration;
    }

    @Override
    public void build() {
        this.addCell("Dots with text", new LoadingIndicator());
        this.addCell("Dots, no text", new LoadingIndicator().setText(null));
        this.addCell("Progress with text", new LoadingIndicator().setProgress(() -> loop(4000)));
        this.addCell("Dots, progress cycle", new LoadingIndicator().setProgress(() -> loop(6000) * 1.5 - 0.5));
        this.addCell("Retry", new StatusMessage()
                .setText(() -> Colors.text("Couldn't load, pressed " + this.presses + " times", Palette.DANGER))
                .setButton(() -> new LiteralText("Retry"), () -> this.presses++));
        Panel barPanel = this.addCell("Progress, no text", null);
        for (ProgressBar bar : this.bars) {
            barPanel.add(bar);
        }
    }

    private Panel addCell(String name, Component content) {
        this.labels.add(this.add(new Label(new LiteralText(name)).setStyle(Label.Style.SECONDARY)));
        Panel panel = this.add(new Panel());
        this.panels.add(panel);
        this.contents.add(content == null ? null : panel.add(content));
        return panel;
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < this.panels.size(); i++) {
            int cellX = x + i % 3 * 150;
            int cellY = y + i / 3 * 100;
            this.labels.get(i).setBounds(cellX, cellY, 140, 10);
            this.panels.get(i).setBounds(cellX, cellY + 12, 140, 80);
            if (this.contents.get(i) != null) this.contents.get(i).setBounds(0, 0, 128, 68);
        }
        this.bars[0].setBounds(0, 4, 128, 10);
        this.bars[1].setBounds(0, 22, 128, 6);
        this.bars[2].setBounds(0, 36, 50, 5);
    }
}
