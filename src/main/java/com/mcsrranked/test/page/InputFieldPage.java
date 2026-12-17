package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.InputField;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import net.minecraft.text.LiteralText;

public class InputFieldPage extends TestPage {

    private static final String[] NAMES = {
            "Placeholder", "Prefilled", "Numbers only",
            "3 to 16 characters", "Long text", "Disabled",
            "In a panel"
    };

    private final Label[] labels = new Label[NAMES.length];
    private final InputField[] fields = new InputField[NAMES.length];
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
        this.fields[6] = this.panel.add(new InputField().setPlaceholder(new LiteralText("Code")));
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
    }
}
