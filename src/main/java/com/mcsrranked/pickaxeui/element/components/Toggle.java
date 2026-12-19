package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.Palette;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class Toggle extends Button {

    private Text onText = new TranslatableText("options.on");
    private Text offText = new TranslatableText("options.off");

    public Toggle(BooleanSupplier value, Consumer<Boolean> onChange) {
        super(LiteralText.EMPTY);
        this.setSelected(value);
        this.setText(() -> value.getAsBoolean() ? this.onText : this.offText);
        this.setOnPress(button -> onChange.accept(!value.getAsBoolean()));
    }

    public Toggle setOtherText(Text on, Text off) {
        this.onText = on;
        this.offText = off;
        return this;
    }

    @Override
    protected int getOffBarColor() {
        return Palette.DANGER;
    }
}
