package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Dropdown;
import com.mcsrranked.pickaxeui.element.components.InputField;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.Slider;
import com.mcsrranked.pickaxeui.element.components.Toggle;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.List;

public class ScrollPage extends TestPage {

    private static final int ROWS = 30;
    private static final String[] NAMES = {"Long list", "Title and border", "Fits, no scrollbar", "Long dropdown"};

    private final Label[] labels = new Label[NAMES.length];
    private final ScrollPanel longList = this.add(new ScrollPanel());
    private final Label[] rowLabels = new Label[ROWS];
    private final Toggle[] rowToggles = new Toggle[ROWS];
    private final ScrollPanel titled = this.add(new ScrollPanel());
    private final List<Component> titledRows = new ArrayList<>();
    private final ScrollPanel shortList = this.add(new ScrollPanel());
    private final Label[] shortRows = new Label[3];
    private Dropdown<String> dropdown;
    private Button top;
    private Button middle;

    public ScrollPage() {
        super("Scroll panels");
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(NAMES[i])).setStyle(Label.Style.SECONDARY));
        }

        this.longList.setPadding(4);
        for (int i = 0; i < ROWS; i++) {
            boolean[] value = {false};
            this.rowLabels[i] = this.longList.add(new Label(new LiteralText("Row " + (i + 1))));
            this.rowToggles[i] = this.longList.add(new Toggle(() -> value[0], on -> value[0] = on));
        }

        this.titled.setTitle(new LiteralText("Title")).setBorder(true);
        List<String> choices = new ArrayList<>();
        for (int i = 1; i <= ROWS; i++) {
            choices.add("Choice " + i);
        }
        for (int i = 0; i < 4; i++) {
            double[] value = {0.5};
            this.titledRows.add(this.titled.add(new Button(new LiteralText("Button " + (i + 1)))));
            this.titledRows.add(this.titled.add(new Slider(() -> value[0], newValue -> value[0] = newValue)));
            this.titledRows.add(this.titled.add(new InputField().setText(i % 2 == 0 ? "Short" : "Long enough that it scrolls sideways")));
            this.titledRows.add(this.titled.add(dropdown(choices)));
        }

        for (int i = 0; i < this.shortRows.length; i++) {
            this.shortRows[i] = this.shortList.add(new Label(new LiteralText("Row " + (i + 1))));
        }
        this.dropdown = this.add(dropdown(choices));
        this.top = this.add(new Button(new LiteralText("Top")).setOnPress(button -> this.longList.setScroll(0)));
        this.middle = this.add(new Button(new LiteralText("Go to row 15")).setOnPress(button -> this.longList.scrollTo(this.rowLabels[14])));
    }

    private static Dropdown<String> dropdown(List<String> choices) {
        String[] value = {choices.get(14)};
        return new Dropdown<>(choices, () -> value[0], choice -> value[0] = choice);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        int[][] spots = {{x, y}, {x + 150, y}, {x + 300, y}, {x + 300, y + 90}};
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i].setBounds(spots[i][0], spots[i][1], 140, 10);
        }

        this.longList.setBounds(x, y + 12, 140, height - 36);
        float rowWidth = this.longList.getContentWidth();
        for (int i = 0; i < ROWS; i++) {
            this.rowLabels[i].setBounds(0, i * 24, rowWidth - 44, 20);
            this.rowToggles[i].setBounds(rowWidth - 40, i * 24, 40, 20);
        }
        this.top.setBounds(x, y + height - 20, 40, 20);
        this.middle.setBounds(x + 44, y + height - 20, 96, 20);

        this.titled.setBounds(x + 150, y + 12, 140, height - 12);
        for (int i = 0; i < this.titledRows.size(); i++) {
            this.titledRows.get(i).setBounds(0, i * 24, this.titled.getContentWidth(), 20);
        }

        this.shortList.setBounds(x + 300, y + 12, 140, 64);
        for (int i = 0; i < this.shortRows.length; i++) {
            this.shortRows[i].setBounds(0, i * 16, this.shortList.getContentWidth(), 16);
        }
        this.dropdown.setBounds(x + 300, y + 102, 140, 20);
    }
}
