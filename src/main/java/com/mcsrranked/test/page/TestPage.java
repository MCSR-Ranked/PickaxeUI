package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.List;

public abstract class TestPage {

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
        boolean[] selected = {false, true, false, false};
        Button[] group = {
                new Button(new LiteralText("Play"))
                        .setAnchor(Edge.LEFT)
                        .setSelected(() -> selected[0])
                        .setOnPress(button -> selected[0] = !selected[0]),
                new Button(new LiteralText("Settings"))
                        .setAnchor(Edge.LEFT)
                        .setSelected(() -> selected[1])
                        .setOnPress(button -> selected[1] = !selected[1]),
                new Button(new LiteralText("Stats"))
                        .setAnchor(Edge.LEFT),
                new Button(new LiteralText("Ready"))
                        .setSelected(() -> selected[2])
                        .setOnPress(button -> selected[2] = !selected[2]),
                new Button(new LiteralText("Leave"))
                        .setSelected(() -> selected[3])
                        .setOnPress(button -> selected[3] = !selected[3])
        };
        group[2].setActive(false);
        return group;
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
