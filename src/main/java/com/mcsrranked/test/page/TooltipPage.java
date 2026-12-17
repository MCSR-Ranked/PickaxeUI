package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Dropdown;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.function.Supplier;

public class TooltipPage extends TestPage {

    private static final String[] NAMES = {
            "Short", "Long text", "Multiple lines",
            "Anchored below", "Anchored above", "Anchored right",
            "Disabled", "Label", "Dropdown"
    };

    private final Label[] labels = new Label[NAMES.length];
    private final Component[] targets = new Component[NAMES.length];
    private Button nearEdge;

    public TooltipPage() {
        super("Tooltips");
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(NAMES[i])).setStyle(Label.Style.SECONDARY));
        }

        this.targets[0] = this.button("Hover me", "A short tooltip", null);
        this.targets[1] = this.button("Hover me", "This tooltip is long enough that it has to wrap onto more than one line to stay readable", null);
        this.targets[2] = this.button("Hover me", "First line\nSecond line\nThird line", null);
        this.targets[3] = this.button("Hover me", "Anchored below the button", Edge.BOTTOM);
        this.targets[4] = this.button("Hover me", "Anchored above the button", Edge.TOP);
        this.targets[5] = this.button("Hover me", "Anchored to the right", Edge.RIGHT);
        this.targets[6] = this.button("Disabled", "Explains why this is disabled", null);
        this.targets[6].setActive(false);

        Label label = this.add(new Label(new LiteralText("Hover this label")));
        label.setTooltip(tooltip("Labels can have tooltips too"));
        this.targets[7] = label;

        String[] value = {"Ranked"};
        Dropdown<String> dropdown = this.add(new Dropdown<>(Arrays.asList("Ranked", "Casual", "Private"), () -> value[0], option -> value[0] = option));
        dropdown.setTooltip(tooltip("Hidden while the list is open"));
        this.targets[8] = dropdown;

        this.nearEdge = this.button("A comically large button", "Flips near the edge", null);
    }

    private Button button(String text, String tooltip, Edge edge) {
        Button button = this.add(new Button(new LiteralText(text)));
        button.setTooltip(tooltip(tooltip));
        button.setTooltipEdge(edge);
        return button;
    }

    private static Supplier<Text> tooltip(String text) {
        Text value = new LiteralText(text);
        return () -> value;
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < NAMES.length; i++) {
            int cellX = x + (i % 3) * 120;
            int cellY = y + (i / 3) * 50;
            this.labels[i].setBounds(cellX, cellY, 100, 10);
            this.targets[i].setBounds(cellX, cellY + 12, 100, 20);
        }
        this.nearEdge.setBounds(x + width - 240, y + height - 20, 240, 20);
    }
}
