package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import net.minecraft.text.LiteralText;

public class PanelPage extends TestPage {

    private static final String[][] NAMES = {
            {"Plain", "Header", "Header outline"},
            {"Border", "Border, header", "Both outlines"}
    };

    private final Label[][] labels = new Label[2][3];
    private final Panel[][] panels = new Panel[2][3];
    private final Button[][][] groups = new Button[2][3][];

    public PanelPage() {
        super("Panels");
    }

    @Override
    public void build() {
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                this.labels[row][column] = this.add(new Label(new LiteralText(NAMES[row][column])).setStyle(Label.Style.SECONDARY));
                Panel panel = this.add(new Panel().setBorder(row == 1));
                if (column > 0) panel.setTitle(new LiteralText("Room settings"));
                if (column == 2) panel.setHeaderOutline(true);
                Button[] group = createButtonGroup();
                selectable(group[1], true);
                selectable(group[3], false);
                for (Button button : group) {
                    panel.add(button);
                }
                this.panels[row][column] = panel;
                this.groups[row][column] = group;
            }
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                int panelX = x + column * 104;
                int panelY = y + 12 + row * 142;
                Panel panel = this.panels[row][column];
                this.labels[row][column].setBounds(panelX, panelY - 12, 100, 10);
                panel.setBounds(panelX, panelY, 96, 108 + panel.getHeaderHeight());
                layoutButtonGroup(this.groups[row][column], 0, 0);
            }
        }
    }
}
