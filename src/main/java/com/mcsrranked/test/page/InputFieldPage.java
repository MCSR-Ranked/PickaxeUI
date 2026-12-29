package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.InputField;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.NumberField;
import com.mcsrranked.pickaxeui.element.components.TimeField;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;

public class InputFieldPage extends TestPage {

    private static final String[] NAMES = {
            "Placeholder", "Prefilled", "Numbers only",
            "3 to 16 characters", "Long text", "Disabled",
            "In a panel, hidden", "Highlight text"
    };

    private static final String[] NUMBER_NAMES = {"Number, 0 to 100", "Number, 10 to 50", "Time, 0:10 to 60:00", "Time, can be empty", "Time with millis"};

    private final Label[] labels = new Label[NAMES.length];
    private final InputField[] fields = new InputField[NAMES.length];
    private final Label[] numberLabels = new Label[NUMBER_NAMES.length];
    private final NumberField[] numberFields = new NumberField[NUMBER_NAMES.length];
    private final Label[] valueLabels = new Label[NUMBER_NAMES.length];
    private Panel panel;

    public InputFieldPage() {
        super("Input fields");
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(NAMES[i])).setStyle(Label.Style.SECONDARY));
        }

        this.fields[0] = this.add(new InputField().setPlaceholder(new LiteralText("Room name")));
        this.fields[1] = this.add(new InputField().setText("Speedrun room"));
        this.fields[2] = this.add(new InputField()
                .setPlaceholder(new LiteralText("Seed"))
                .setMaxLength(19)
                .setFilter(value -> value.matches("-?\\d*")));
        this.fields[3] = this.add(new InputField()
                .setPlaceholder(new LiteralText("Name"))
                .setMaxLength(16)
                .setValidator(value -> value.length() >= 3));
        this.fields[4] = this.add(new InputField().setText("A long piece of text for testing purposes, no other reason"));
        this.fields[5] = this.add(new InputField().setText("Can't edit this"));
        this.fields[5].setActive(false);

        this.panel = this.add(new Panel().setTitle(new LiteralText("Room")));
        this.panel.setBorder(true);
        this.fields[6] = this.panel.add(new InputField().setPlaceholder(new LiteralText("Code")).setMasked(true));

        this.fields[7] = this.add(new InputField().setText("gg @steve").setTextOverlay(InputFieldPage::highlightMentions));

        int[] values = {5, 25, 600, 0, 754321};
        for (int i = 0; i < NUMBER_NAMES.length; i++) {
            int index = i;
            this.numberLabels[i] = this.add(new Label(new LiteralText(NUMBER_NAMES[i])).setStyle(Label.Style.SECONDARY));
            this.valueLabels[i] = this.add(new Label(new LiteralText("")).setStyle(Label.Style.SECONDARY).setText(() -> new LiteralText("Value: " + values[index])));
        }
        this.numberFields[0] = this.add(new NumberField(() -> values[0], value -> values[0] = value).setRange(0, 100));
        this.numberFields[1] = this.add(new NumberField(() -> values[1], value -> values[1] = value).setRange(10, 50).setStep(5));
        this.numberFields[2] = this.add(new TimeField(() -> values[2], value -> values[2] = value).setRange(10, 3600));
        this.numberFields[3] = this.add(new TimeField(() -> values[3], value -> values[3] = value).setRange(10, 3600).setEmptyValue(0));
        this.numberFields[4] = this.add(TimeField.ofMillis(() -> values[4], value -> values[4] = value));
        this.numberFields[3].setPlaceholder(new LiteralText("No limit"));
    }

    private static void highlightMentions(UIRenderer renderer, String text, float x, float y) {
        for (int start = text.indexOf("@steve"); start >= 0; start = text.indexOf("@steve", start + 1)) {
            float left = x + renderer.getTextRenderer().getWidth(text.substring(0, start));
            renderer.fill(left - 1, y - 1, left + renderer.getTextRenderer().getWidth("@steve"), y + 9, 0x5A5A8CFF);
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < 6; i++) {
            int cellX = x + (i % 3) * 120;
            int cellY = y + (i / 3) * 50;
            this.labels[i].setBounds(cellX, cellY, 100, 10);
            this.fields[i].setBounds(cellX, cellY + 12, 100, 20);
        }
        this.labels[6].setBounds(x, y + 100, 100, 10);
        this.panel.setBounds(x, y + 112, 112, 46);
        this.fields[6].setBounds(0, 0, 100, 20);
        this.labels[7].setBounds(x + 120, y + 100, 150, 10);
        this.fields[7].setBounds(x + 120, y + 112, 150, 20);
        for (int i = 0; i < NUMBER_NAMES.length; i++) {
            int cellX = i == 4 ? x + 290 : x + i * 116;
            int cellY = i == 4 ? y + 100 : y + 174;
            this.numberLabels[i].setBounds(cellX, cellY, 108, 10);
            this.numberFields[i].setBounds(cellX, cellY + 12, i == 4 ? 80 : 60, 20);
            this.valueLabels[i].setBounds(cellX, cellY + 36, 108, 10);
        }
    }
}
