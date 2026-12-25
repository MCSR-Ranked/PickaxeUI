package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.Toggle;
import net.minecraft.text.LiteralText;

public class TogglePage extends TestPage {

    private static final String[][] CUSTOM_TEXTS = {{"Show", "Hide"}, {"Yes", "No"}, {"✔", "X"}};

    private final Label[][] labels = new Label[REST_OUTLINES.length][FILLS.length];
    private final Toggle[][][] toggles = new Toggle[REST_OUTLINES.length][FILLS.length][4];
    private final Toggle[][] customToggles = new Toggle[CUSTOM_TEXTS.length][2];
    private final Toggle[] coloredToggles = new Toggle[4];
    private Label customLabel;
    private Label coloredLabel;

    public TogglePage() {
        super("Toggles");
    }

    @Override
    public void build() {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                this.labels[row][column] = this.add(new Label(new LiteralText(FILL_NAMES[column] + (REST_OUTLINES[row] ? "" : ", no outline"))).setStyle(Label.Style.SECONDARY));
                for (int i = 0; i < 4; i++) {
                    boolean[] value = {i % 2 == 1};
                    Toggle toggle = new Toggle(() -> value[0], on -> value[0] = on);
                    toggle.setFill(FILLS[column]).setRestOutline(REST_OUTLINES[row]);
                    toggle.setActive(i < 2);
                    this.toggles[row][column][i] = this.add(toggle);
                }
            }
        }
        this.customLabel = this.add(new Label(new LiteralText("Custom text")).setStyle(Label.Style.SECONDARY));
        for (int column = 0; column < CUSTOM_TEXTS.length; column++) {
            for (int i = 0; i < 2; i++) {
                boolean[] value = {i == 1};
                this.customToggles[column][i] = this.add(new Toggle(() -> value[0], on -> value[0] = on)
                        .setOtherText(new LiteralText(CUSTOM_TEXTS[column][0]), new LiteralText(CUSTOM_TEXTS[column][1])));
            }
        }
        this.coloredLabel = this.add(new Label(new LiteralText("Colored text")).setStyle(Label.Style.SECONDARY));
        for (int i = 0; i < this.coloredToggles.length; i++) {
            boolean[] value = {i % 2 == 1};
            this.coloredToggles[i] = this.add(new Toggle(() -> value[0], on -> value[0] = on).setColoredText(true));
            this.coloredToggles[i].setActive(i < 2);
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                int cellX = x + column * 104;
                int cellY = y + 12 + row * 72;
                this.labels[row][column].setBounds(cellX, cellY - 12, 100, 10);
                for (int i = 0; i < 4; i++) {
                    this.toggles[row][column][i].setBounds(cellX + 6 + i % 2 * 44, cellY + 6 + i / 2 * 24, 40, 20);
                }
            }
        }
        this.customLabel.setBounds(x, y + 144, 100, 10);
        for (int column = 0; column < CUSTOM_TEXTS.length; column++) {
            for (int i = 0; i < 2; i++) {
                this.customToggles[column][i].setBounds(x + 6 + column * 104 + i * 44, y + 162, 40, 20);
            }
        }
        this.coloredLabel.setBounds(x, y + 192, 100, 10);
        for (int i = 0; i < this.coloredToggles.length; i++) {
            this.coloredToggles[i].setBounds(x + 6 + i * 44, y + 210, 40, 20);
        }
    }
}
