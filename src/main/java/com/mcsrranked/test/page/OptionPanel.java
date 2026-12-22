package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Dropdown;
import com.mcsrranked.pickaxeui.element.components.Header;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.Slider;
import com.mcsrranked.pickaxeui.element.components.Toggle;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class OptionPanel extends ScrollPanel {

    private static final int OPTIONS = 4;
    private static final List<String> CHOICES = Arrays.asList("Choice 1", "Choice 2", "Choice 3");

    private final String[] categories;
    private final Header[] headers;
    private final String[][] names;
    private final Label[][] labels;
    private final Component[][] elements;

    public OptionPanel(int categories) {
        this.setPadding(0);
        this.categories = new String[categories];
        this.headers = new Header[categories];
        this.names = new String[categories][OPTIONS];
        this.labels = new Label[categories][OPTIONS];
        this.elements = new Component[categories][OPTIONS];
        for (int category = 0; category < categories; category++) {
            this.categories[category] = "Category " + (category + 1);
            this.headers[category] = this.add(new Header(new LiteralText(this.categories[category])));
            for (int option = 0; option < OPTIONS; option++) {
                String name = "Option " + (category + 1) + "-" + (option + 1);
                Text tooltip = new LiteralText("Tooltip for " + name);
                this.names[category][option] = name;
                this.labels[category][option] = this.add(new Label(new LiteralText(name)));
                this.labels[category][option].setTooltip(() -> tooltip);
                this.elements[category][option] = this.add(option == OPTIONS - 1 ? dropdown() : option == OPTIONS - 2 ? slider() : toggle());
            }
        }
    }

    private static Component toggle() {
        boolean[] value = {false};
        return new Toggle(() -> value[0], on -> value[0] = on);
    }

    private static Component slider() {
        int[] value = {1};
        return Slider.ofInt(() -> value[0], newValue -> value[0] = newValue).setRange(0, 3)
                .setText(seconds -> new LiteralText(seconds == 0 ? "Off" : (int) seconds + " seconds"));
    }

    private static Component dropdown() {
        String[] value = {CHOICES.get(0)};
        return new Dropdown<>(CHOICES, () -> value[0], choice -> value[0] = choice);
    }

    public void filter(String search) {
        String keyword = search.trim().toLowerCase(Locale.ROOT);
        for (int category = 0; category < this.categories.length; category++) {
            boolean categoryMatches = this.categories[category].toLowerCase(Locale.ROOT).contains(keyword);
            boolean any = false;
            for (int option = 0; option < OPTIONS; option++) {
                boolean matches = categoryMatches || this.names[category][option].toLowerCase(Locale.ROOT).contains(keyword);
                this.labels[category][option].setVisible(matches);
                this.elements[category][option].setVisible(matches);
                any |= matches;
            }
            this.headers[category].setVisible(any);
        }
        this.layoutRows();
        this.setScroll(0);
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutRows();
    }

    private void layoutRows() {
        float rowWidth = this.getContentWidth();
        float rowY = 4;
        for (int category = 0; category < this.categories.length; category++) {
            if (!this.headers[category].isVisible()) continue;
            this.headers[category].setBounds(0, rowY, rowWidth, 16);
            rowY += 16;
            for (int option = 0; option < OPTIONS; option++) {
                Component element = this.elements[category][option];
                if (!element.isVisible()) continue;
                int elementWidth = element instanceof Toggle ? 40 : 80;
                this.labels[category][option].setBounds(10, rowY, rowWidth - elementWidth - 20, 24);
                element.setBounds(rowWidth - elementWidth - 2, rowY + 2, elementWidth, 20);
                rowY += 24;
            }
        }
    }
}
