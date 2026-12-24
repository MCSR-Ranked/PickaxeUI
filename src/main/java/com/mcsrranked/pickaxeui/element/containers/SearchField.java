package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.InputField;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

import java.util.function.Consumer;

public class SearchField extends Container {

    private final InputField field = this.add(new InputField().setIcon(Icon.SEARCH));
    private final Button clear = this.add(new Button(LiteralText.EMPTY).setIcon(Icon.CLOSE));
    private final Consumer<String> onChange;

    public SearchField(Consumer<String> onChange) {
        this.onChange = onChange;
        this.field.setPlaceholder(new TranslatableText("gui.recipebook.search_hint")).setOnChange(text -> this.changed());
        this.clear.setVisible(false);
        this.clear.setOnPress(button -> {
            this.setText("");
            PickaxeUIScreen screen = PickaxeUIScreen.current();
            if (screen != null) screen.focus(this.field);
        });
    }

    public InputField getField() {
        return this.field;
    }

    public String getText() {
        return this.field.getText();
    }

    public void setText(String text) {
        if (text.equals(this.getText())) return;
        this.field.setText(text);
        this.changed();
    }

    private void changed() {
        this.layoutField();
        this.onChange.accept(this.getText());
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutField();
    }

    private void layoutField() {
        boolean clearable = !this.getText().isEmpty();
        this.clear.setVisible(clearable);
        this.field.setBounds(0, 0, this.width - (clearable ? this.height + 2 : 0), this.height);
        this.clear.setBounds(this.width - this.height, 0, this.height, this.height);
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
    }
}
