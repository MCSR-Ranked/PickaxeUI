package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.*;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import com.mcsrranked.pickaxeui.element.containers.StatusMessage;
import com.mcsrranked.pickaxeui.render.*;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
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
    private final SpriteAnimation animation = new SpriteAnimation().addFrame(Icon.CLOCK.withSize(14, 14), 500).addSheet(new Identifier("textures/block/campfire_fire.png"), 16, 128, 16, 16, 100).addFrame(Icon.CHECK.withSize(16, 12), 0).setScale(3);
    private final Button play = new Button(new LiteralText("Play")).setOnPress(button -> this.animation.start());
    private final RollingLabel[] numbers = {new RollingLabel(new LiteralText("15")).setScale(2), new RollingLabel(new LiteralText("31")).setScale(2)};
    private final Button roll = new Button(new LiteralText("Roll")).setOnPress(button -> this.roll());
    private final IconLabel fading = new IconLabel(Icon.SETTINGS.withSize(16, 14));
    private int rolls;
    private int presses;

    public LoadingPage() {
        super("Loading");
    }

    private void roll() {
        String[][] values = {{"15", "9"}, {"31", "15"}};
        this.rolls++;
        for (int i = 0; i < this.numbers.length; i++) {
            this.numbers[i].rollTo(Colors.text(values[i][this.rolls % 2], this.rolls % 2 == 0 ? Palette.WHITE : Palette.YELLOW), 800);
        }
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
        Panel animationPanel = this.addCell("Sprite animation", null);
        animationPanel.add(this.animation);
        animationPanel.add(this.play);
        Panel rollingPanel = this.addCell("Rolling numbers", null);
        for (RollingLabel number : this.numbers) {
            rollingPanel.add(number);
        }
        rollingPanel.add(this.roll);
        this.addCell("Fading", null).add(this.fading);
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
        this.animation.setBounds(0, 0, 80, 68);
        this.play.setBounds(84, 24, 44, 20);
        this.numbers[0].setBounds(0, 4, 36, 60);
        this.numbers[1].setBounds(40, 4, 36, 60);
        this.roll.setBounds(84, 24, 44, 20);
        this.fading.setBounds(0, 0, 128, 68);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.fading.setAlpha((float) Math.abs(loop(4000) * 2 - 1));
        super.render(renderer, mouseX, mouseY, delta);
    }
}
