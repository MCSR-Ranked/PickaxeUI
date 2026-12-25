package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.theme.Theme;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class Toggle extends Button {

    private Text onText = new TranslatableText("options.on");
    private Text offText = new TranslatableText("options.off");
    private boolean coloredText;

    public Toggle(BooleanSupplier value, Consumer<Boolean> onChange) {
        super(LiteralText.EMPTY);
        this.setSelected(value);
        this.setText(this::createText);
        this.setOnPress(button -> onChange.accept(!value.getAsBoolean()));
    }

    public Toggle setOtherText(Text on, Text off) {
        this.onText = on;
        this.offText = off;
        return this;
    }

    public Toggle setColoredText(boolean coloredText) {
        this.coloredText = coloredText;
        return this;
    }

    private Text createText() {
        Text text = this.isSelected() ? this.onText : this.offText;
        if (!this.isActive() || !this.coloredText && !Theme.getCurrent().hasColoredToggles()) return text;
        return Colors.text(text.shallowCopy(), this.isSelected() ? Palette.SHINY_GREEN : Palette.DANGER);
    }

    @Override
    protected int getOffBarColor() {
        return Palette.DANGER;
    }
}
