package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public class StatusMessage extends Container {

    private static final int BUTTON_GAP = 4;
    private static final int BUTTON_HEIGHT = 20;

    private final Label label = this.add(new Label(new LiteralText("")).setAlign(Label.Align.CENTER).setStyle(Label.Style.SECONDARY).setOverflow(Label.Overflow.WRAP));
    private final Button button = this.add(new Button(new LiteralText("")));

    public StatusMessage() {
        this.button.setVisible(false);
    }

    public StatusMessage setText(Supplier<Text> text) {
        this.label.setText(text);
        return this;
    }

    public StatusMessage setButton(Supplier<Text> text, Runnable onPress) {
        this.button.setText(text).setOnPress(pressed -> onPress.run());
        this.button.setVisible(true);
        return this;
    }

    public StatusMessage removeButton() {
        this.button.setVisible(false);
        return this;
    }

    public Button getButton() {
        return this.button;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float textHeight = this.label.getLineCount(this.width) * Label.LINE_HEIGHT;
        float buttonSpace = this.button.isVisible() ? BUTTON_GAP + BUTTON_HEIGHT : 0;
        float top = renderer.snap((this.height - textHeight - buttonSpace) / 2);
        this.label.setBounds(0.5F, top, this.width, textHeight);
        if (this.button.isVisible()) {
            float buttonWidth = Math.min(this.width, Math.max(60, this.button.getLabel().getTextWidth() + 16));
            this.button.setBounds(renderer.snap((this.width - buttonWidth) / 2), top + textHeight + BUTTON_GAP, buttonWidth, BUTTON_HEIGHT);
        }
        super.render(renderer, mouseX, mouseY, delta);
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
    }
}
