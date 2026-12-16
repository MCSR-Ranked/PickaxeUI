package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

public class AnchorPage extends TestPage {

    private static final String[] STATES = {"Normal", "Selected", "Disabled"};
    private static final String[] LABELS = {"Settings", "Ready", "Stats", "Leave"};

    private final Label[] stateLabels = new Label[STATES.length];
    private final Label[] edgeLabels = new Label[Edge.values().length];
    private final Button[][] buttons = new Button[Edge.values().length][STATES.length];

    public AnchorPage() {
        super("Anchors");
    }

    @Override
    public void build() {
        for (int state = 0; state < STATES.length; state++) {
            this.stateLabels[state] = this.add(new Label(new LiteralText(STATES[state])).setStyle(Label.Style.SECONDARY));
        }
        Edge[] edges = Edge.values();
        for (int row = 0; row < edges.length; row++) {
            Edge edge = edges[row];
            String name = edge.name().charAt(0) + edge.name().substring(1).toLowerCase();
            this.edgeLabels[row] = this.add(new Label(new LiteralText(name + " bar")).setStyle(Label.Style.SECONDARY));

            boolean[] selected = {false, true};
            this.buttons[row][0] = this.add(new Button(new LiteralText(LABELS[row]))
                    .setAnchor(edge)
                    .setSelected(() -> selected[0])
                    .setOnPress(button -> selected[0] = !selected[0]));
            this.buttons[row][1] = this.add(new Button(new LiteralText(LABELS[row]))
                    .setAnchor(edge)
                    .setSelected(() -> selected[1])
                    .setOnPress(button -> selected[1] = !selected[1]));
            this.buttons[row][2] = this.add(new Button(new LiteralText(LABELS[row]))
                    .setAnchor(edge));
            this.buttons[row][2].setActive(false);
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        int columnX = x + 60;
        for (int state = 0; state < STATES.length; state++) {
            this.stateLabels[state].setBounds(columnX + state * 90, y, 76, 10);
        }
        for (int row = 0; row < this.buttons.length; row++) {
            int rowY = y + 16 + row * 34;
            this.edgeLabels[row].setBounds(x, rowY + 6, 56, 10);
            for (int state = 0; state < STATES.length; state++) {
                this.buttons[row][state].setBounds(columnX + state * 90, rowY, 76, 20);
            }
        }
    }
}
