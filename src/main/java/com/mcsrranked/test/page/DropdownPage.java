package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Dropdown;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

import java.util.Arrays;
import java.util.List;

public class DropdownPage extends TestPage {

    private static final List<String> MODES = Arrays.asList("Ranked", "Casual", "Private", "Event");
    private static final List<String> SEEDS = Arrays.asList("Random", "Set seed", "Filtered");
    private static final List<String> LONG = Arrays.asList(
            "Random seed with a bastion and a village",
            "Filtered seed with a shipwreck",
            "Short");

    private final Label[] labels = new Label[6];
    private Dropdown<String> down;
    private Dropdown<String> longValues;
    private Dropdown<String> leftAnchor;
    private Dropdown<String> disabled;
    private Dropdown<String> up;
    private Panel panel;
    private Dropdown<String> inPanel;

    public DropdownPage() {
        super("Dropdowns");
    }

    @Override
    public void build() {
        String[] names = {"Opens down", "Long values", "In a panel", "Left anchor", "Disabled", "Opens up"};
        for (int i = 0; i < names.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(names[i])).setStyle(Label.Style.SECONDARY));
        }

        this.down = this.add(this.dropdown(MODES));
        this.longValues = this.add(this.dropdown(LONG));
        this.leftAnchor = this.add(this.dropdown(MODES));
        this.leftAnchor.setAnchor(Edge.LEFT);
        this.disabled = this.add(this.dropdown(MODES));
        this.disabled.setActive(false);
        this.up = this.add(this.dropdown(SEEDS));
        this.up.setAnchor(Edge.BOTTOM);

        this.panel = this.add(new Panel().setTitle(new LiteralText("Match")));
        this.inPanel = this.panel.add(this.dropdown(SEEDS));
    }

    private Dropdown<String> dropdown(List<String> options) {
        String[] value = {options.get(0)};
        return new Dropdown<>(options, () -> value[0], option -> value[0] = option);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        int[][] spots = {
                {x, y},
                {x + 120, y},
                {x + 240, y},
                {x, y + 50},
                {x + 120, y + 50},
                {x, y + height - 32}
        };
        for (int i = 0; i < spots.length; i++) {
            this.labels[i].setBounds(spots[i][0], spots[i][1], 100, 10);
        }
        this.down.setBounds(x, y + 12, 100, 20);
        this.longValues.setBounds(x + 120, y + 12, 100, 20);
        this.panel.setBounds(x + 240, y + 12, 112, 46);
        this.inPanel.setBounds(0, 0, 100, 20);
        this.leftAnchor.setBounds(x, y + 62, 100, 20);
        this.disabled.setBounds(x + 120, y + 62, 100, 20);
        this.up.setBounds(x, y + height - 20, 100, 20);
    }
}
