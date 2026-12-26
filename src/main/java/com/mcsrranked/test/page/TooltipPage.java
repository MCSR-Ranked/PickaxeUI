package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Dropdown;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.TooltipPosition;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class TooltipPage extends TestPage {

    private static final int COLUMNS = 3;

    private final List<Label> labels = new ArrayList<>();
    private final List<Component> targets = new ArrayList<>();
    private Button nearEdge;

    public TooltipPage() {
        super("Tooltips");
    }

    @Override
    public void build() {
        this.addButton("Short", "A short tooltip", null);
        this.addButton("Long text", "This tooltip is long enough that it has to wrap onto more than one line to stay readable", null);
        this.addButton("Multiple lines", "First line\nSecond line\nThird line", null);
        this.addButton("Above, start", "Above", TooltipPosition.outside(Edge.TOP).setAlign(TooltipPosition.Align.START));
        this.addButton("Above, center", "Above", TooltipPosition.outside(Edge.TOP));
        this.addButton("Above, end", "Above", TooltipPosition.outside(Edge.TOP).setAlign(TooltipPosition.Align.END));
        this.addButton("Below", "Below the button", TooltipPosition.outside(Edge.BOTTOM));
        this.addButton("Full width", "As wide as the button, so it wraps", TooltipPosition.outside(Edge.TOP).setFullWidth(true));
        this.addButton("Left", "Left", TooltipPosition.outside(Edge.LEFT));
        this.addButton("Right", "Right", TooltipPosition.outside(Edge.RIGHT));
        this.addButton("Inside", "Inside", TooltipPosition.inside(Edge.LEFT));
        this.addButton("Custom", "30 right, 30 down", TooltipPosition.custom(30, 30));
        this.addButton("Disabled", "Explains why this is disabled", null).setActive(false);

        Label label = new Label(new LiteralText("Hover this label"));
        label.setTooltip(tooltip("Labels can have tooltips too"));
        this.addTarget("Label", label);

        String[] value = {"Ranked"};
        Dropdown<String> dropdown = new Dropdown<>(Arrays.asList("Ranked", "Casual", "Private"), () -> value[0], option -> value[0] = option);
        dropdown.setTooltip(tooltip("Hidden while the list is open"));
        this.addTarget("Dropdown", dropdown);

        this.nearEdge = this.add(new Button(new LiteralText("A comically large button")));
        this.nearEdge.setTooltip(tooltip("Flips near the edge"));
    }

    private Button addButton(String name, String tooltip, TooltipPosition position) {
        Button button = new Button(new LiteralText("Hover me"));
        button.setTooltip(tooltip(tooltip)).setTooltipPosition(position);
        this.addTarget(name, button);
        return button;
    }

    private void addTarget(String name, Component target) {
        this.labels.add(this.add(new Label(new LiteralText(name)).setStyle(Label.Style.SECONDARY)));
        this.targets.add(this.add(target));
    }

    private static Supplier<Text> tooltip(String text) {
        Text value = new LiteralText(text);
        return () -> value;
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < this.targets.size(); i++) {
            int cellX = x + (i % COLUMNS) * 120;
            int cellY = y + (i / COLUMNS) * 46;
            this.labels.get(i).setBounds(cellX, cellY, 100, 10);
            this.targets.get(i).setBounds(cellX, cellY + 12, 100, 20);
        }
        this.nearEdge.setBounds(x + width - 240, y + height - 20, 240, 20);
    }
}
