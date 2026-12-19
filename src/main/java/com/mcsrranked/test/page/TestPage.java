package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.List;

public abstract class TestPage {

    protected static final Button.Fill[] FILLS = {Button.Fill.DARK, Button.Fill.RAISED, Button.Fill.NONE};
    protected static final String[] FILL_NAMES = {"Dark", "Raised", "No fill"};
    protected static final boolean[] REST_OUTLINES = {true, false};

    private final String name;
    private final List<Component> components = new ArrayList<>();

    protected TestPage(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public List<Component> getComponents() {
        return this.components;
    }

    public void setVisible(boolean visible) {
        this.components.forEach(component -> component.setVisible(visible));
    }

    protected <T extends Component> T add(T component) {
        this.components.add(component);
        return component;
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
