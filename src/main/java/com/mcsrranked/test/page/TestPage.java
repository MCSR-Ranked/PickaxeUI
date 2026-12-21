package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;

public abstract class TestPage extends Container {

    protected static final Button.Fill[] FILLS = {Button.Fill.DARK, Button.Fill.RAISED, Button.Fill.NONE};
    protected static final String[] FILL_NAMES = {"Dark", "Raised", "No fill"};
    protected static final boolean[] REST_OUTLINES = {true, false};

    private final String name;

    protected TestPage(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layout(0, 20, (int) width - 10, (int) height - 40);
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
    }

    protected static Button[] createButtonGroup() {
        Button[] group = {
                new Button(new LiteralText("Play")).setAnchor(Edge.LEFT),
                new Button(new LiteralText("Settings")).setAnchor(Edge.LEFT),
                new Button(new LiteralText("Stats")).setAnchor(Edge.LEFT),
                new Button(new LiteralText("Ready")),
                new Button(new LiteralText("Leave"))
        };
        group[2].setActive(false);
        return group;
    }

    protected static Button selectable(Button button, boolean selected) {
        boolean[] state = {selected};
        return button.setSelected(() -> state[0]).setOnPress(pressed -> state[0] = !state[0]);
    }

    protected static void layoutButtonGroup(Button[] group, int x, int y) {
        for (int i = 0; i < 3; i++) {
            group[i].setBounds(x, y + i * 24, 84, 20);
        }
        group[3].setBounds(x, y + 76, 40, 20);
        group[4].setBounds(x + 44, y + 76, 40, 20);
    }

    public abstract void build();

    public abstract void layout(int x, int y, int width, int height);
}
