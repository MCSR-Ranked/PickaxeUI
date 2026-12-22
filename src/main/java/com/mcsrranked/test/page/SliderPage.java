package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.Slider;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class SliderPage extends TestPage {

    private static final String[] NAMES = {
            "Normal", "Steps + Off", "Percent",
            "Decimal steps", "Set on release", "Disabled",
            "Text + value", "Reset button"
    };

    private final Label[] labels = new Label[NAMES.length];
    private final Slider[] sliders = new Slider[NAMES.length];
    private static final Edge[] BARS = {Edge.BOTTOM, Edge.TOP};
    private static final String[] BAR_NAMES = {"Fills", "Bar on Top"};

    private final Label[] fillsLabels = new Label[BARS.length];
    private final Slider[][][] fills = new Slider[BARS.length][REST_OUTLINES.length][FILLS.length];
    private Button reset;

    public SliderPage() {
        super("Sliders");
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(NAMES[i])).setStyle(Label.Style.SECONDARY));
        }

        this.sliders[0] = this.add(slider(0.5));
        this.sliders[1] = this.add(intSlider(1).setRange(0, 3)
                .setText(seconds -> new LiteralText(seconds == 0 ? "Off" : (int) seconds + " seconds")));
        this.sliders[2] = this.add(slider(0.75).setText(value -> new LiteralText(Math.round(value * 100) + "%")));
        this.sliders[3] = this.add(slider(1).setRange(0.5, 3).setStep(0.1));

        int[] releases = {0};
        this.sliders[4] = this.add(intSlider(5).setRange(0, 10).setOnRelease(() -> releases[0]++));
        this.labels[4].setText(() -> new LiteralText("On release: " + releases[0]));

        this.sliders[5] = this.add(slider(0.3));
        this.sliders[5].setActive(false);

        Text tooltip = new LiteralText("A tooltip on a slider");
        this.sliders[6] = this.add(slider(0.5).setText(value -> new LiteralText("Ghost opacity: " + Math.round(value * 100) + "%")));
        this.sliders[6].setTooltip(() -> tooltip);

        double[] outside = {0.8};
        this.sliders[7] = this.add(new Slider(() -> outside[0], value -> outside[0] = value).setStep(0.05));
        this.reset = this.add(new Button(new LiteralText("Reset")).setOnPress(button -> outside[0] = 0.2));

        for (int bar = 0; bar < BARS.length; bar++) {
            this.fillsLabels[bar] = this.add(new Label(new LiteralText(BAR_NAMES[bar])).setStyle(Label.Style.SECONDARY));
            for (int row = 0; row < REST_OUTLINES.length; row++) {
                for (int column = 0; column < FILLS.length; column++) {
                    Text name = new LiteralText(FILL_NAMES[column] + (REST_OUTLINES[row] ? "" : ", no outline"));
                    Slider slider = this.add(slider(0.5).setText(value -> name));
                    slider.setFill(FILLS[column]).setRestOutline(REST_OUTLINES[row]).setAnchor(BARS[bar]);
                    this.fills[bar][row][column] = slider;
                }
            }
        }
    }

    private static Slider slider(double initial) {
        double[] value = {initial};
        return new Slider(() -> value[0], newValue -> value[0] = newValue);
    }

    private static Slider intSlider(int initial) {
        int[] value = {initial};
        return Slider.ofInt(() -> value[0], newValue -> value[0] = newValue);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < 6; i++) {
            int cellX = x + (i % 3) * 120;
            int cellY = y + (i / 3) * 50;
            this.labels[i].setBounds(cellX, cellY, 100, 10);
            this.sliders[i].setBounds(cellX, cellY + 12, 100, 20);
        }
        this.labels[6].setBounds(x, y + 100, 200, 10);
        this.sliders[6].setBounds(x, y + 112, 200, 20);
        this.labels[7].setBounds(x + 240, y + 100, 154, 10);
        this.sliders[7].setBounds(x + 240, y + 112, 100, 20);
        this.reset.setBounds(x + 344, y + 112, 50, 20);

        for (int bar = 0; bar < BARS.length; bar++) {
            int barY = y + 150 + bar * 64;
            this.fillsLabels[bar].setBounds(x, barY, 100, 10);
            for (int row = 0; row < REST_OUTLINES.length; row++) {
                for (int column = 0; column < FILLS.length; column++) {
                    this.fills[bar][row][column].setBounds(x + column * 120, barY + 12 + row * 24, 100, 20);
                }
            }
        }
    }
}
