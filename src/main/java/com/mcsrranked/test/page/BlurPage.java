package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import net.minecraft.text.LiteralText;

public class BlurPage extends TestPage {

    private static final String[] NAMES = {"No blur", "Blur", "Stacked"};
    private static final int ROWS = 8;

    private final Label[] labels = new Label[NAMES.length];
    private final Button[][] behind = new Button[NAMES.length][ROWS];
    private final Panel[] panels = new Panel[NAMES.length];
    private final Button[] buttons = new Button[NAMES.length];
    private Button blurred;
    private Button between;
    private Panel over;
    private Panel inner;
    private Button innermost;

    public BlurPage() {
        super("Background blur");
    }

    @Override
    public void build() {
        for (int column = 0; column < NAMES.length; column++) {
            this.labels[column] = this.add(new Label(new LiteralText(NAMES[column])).setStyle(Label.Style.SECONDARY));
            for (int row = 0; row < ROWS; row++) {
                this.behind[column][row] = this.add(new Button(new LiteralText("Behind the panel " + (row + 1))));
            }
        }
        for (int column = 0; column < NAMES.length; column++) {
            this.panels[column] = this.add(new Panel().setTitle(new LiteralText("Panel")).setBorder(true).setBlur(column > 0));
            this.buttons[column] = this.panels[column].add(new Button(new LiteralText("In front")));
        }
        this.blurred = this.add(new Button(new LiteralText("Blurred button")).setBlur(true));
        this.between = this.add(new Button(new LiteralText("Between")));
        this.over = this.add(new Panel().setTitle(new LiteralText("Over it")).setBorder(true).setBlur(true));
        this.inner = this.over.add(new Panel().setBorder(true).setBlur(true));
        this.innermost = this.inner.add(new Button(new LiteralText("Inside")));
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int column = 0; column < NAMES.length; column++) {
            int columnX = x + column * 150;
            this.labels[column].setBounds(columnX, y, 140, 10);
            for (int row = 0; row < ROWS; row++) {
                this.behind[column][row].setBounds(columnX, y + 14 + row * 24, 140, 20);
            }
            this.panels[column].setBounds(columnX + 10, y + 50, column == 2 ? 100 : 120, column == 2 ? 80 : 112);
            this.buttons[column].setBounds(0, 0, column == 2 ? 88 : 108, 20);
        }
        this.blurred.setBounds(x + 10, y + 168, 120, 30);
        this.between.setBounds(x + 320, y + 100, 80, 20);
        this.over.setBounds(x + 340, y + 90, 100, 100);
        this.inner.setBounds(4, 8, 80, 60);
        this.innermost.setBounds(0, 0, 68, 20);
    }
}
