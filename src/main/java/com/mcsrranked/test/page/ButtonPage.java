package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import net.minecraft.text.LiteralText;

public class ButtonPage extends TestPage {

    private static final Button.Fill[] FILLS = {Button.Fill.DARK, Button.Fill.RAISED, Button.Fill.NONE};
    private static final String[] FILL_NAMES = {"Dark", "Raised", "No fill"};
    private static final boolean[] REST_OUTLINES = {true, false};

    private final Label[][] labels = new Label[REST_OUTLINES.length][FILLS.length];
    private final Button[][][] groups = new Button[REST_OUTLINES.length][FILLS.length][];

    public ButtonPage() {
        super("Buttons");
    }

    @Override
    public void build() {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                this.labels[row][column] = this.add(new Label(new LiteralText(FILL_NAMES[column] + (REST_OUTLINES[row] ? "" : ", no outline"))).setStyle(Label.Style.SECONDARY));
                Button[] group = createButtonGroup();
                for (Button button : group) {
                    this.add(button.setFill(FILLS[column]).setRestOutline(REST_OUTLINES[row]));
                }
                this.groups[row][column] = group;
            }
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                int groupX = x + column * 104;
                int groupY = y + 12 + row * 128;
                this.labels[row][column].setBounds(groupX, groupY - 12, 100, 10);
                layoutButtonGroup(this.groups[row][column], groupX + 6, groupY + 6);
            }
        }
    }
}
