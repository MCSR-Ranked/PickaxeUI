package com.mcsrranked.pickaxeui.element.components;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class TimeField extends NumberField {

    public TimeField(IntSupplier seconds, IntConsumer onChange) {
        super(seconds, onChange);
        this.setRange(0, 999 * 60 + 59);
        this.setStep(10);
    }

    @Override
    protected boolean canType(String text) {
        return text.matches("\\d{0,3}(:([0-5]\\d?)?)?");
    }

    @Override
    protected Integer parse(String text) {
        String[] parts = text.split(":");
        if (parts.length == 0 || text.isEmpty()) return null;
        int minutes = parts[0].isEmpty() ? 0 : Integer.parseInt(parts[0]);
        return minutes * 60 + (parts.length == 1 ? 0 : Integer.parseInt(parts[1]));
    }

    @Override
    protected String format(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    protected String getSuggestion() {
        String text = this.getText();
        if (!this.isFocused() || text.isEmpty()) return "";
        return text.endsWith(":") ? "00" : text.contains(":") ? "" : ":00";
    }
}
