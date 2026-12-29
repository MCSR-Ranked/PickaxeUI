package com.mcsrranked.pickaxeui.element.components;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class TimeField extends NumberField {

    private final boolean millis;

    public TimeField(IntSupplier seconds, IntConsumer onChange) {
        this(seconds, onChange, false);
    }

    private TimeField(IntSupplier value, IntConsumer onChange, boolean millis) {
        super(value, onChange);
        this.millis = millis;
        this.setRange(0, millis ? 36000000 - 1 : 999 * 60 + 59);
        this.setStep(millis ? 1000 : 10);
    }

    public static TimeField ofMillis(IntSupplier millis, IntConsumer onChange) {
        return new TimeField(millis, onChange, true);
    }

    @Override
    protected boolean canType(String text) {
        return text.matches(this.millis ? "(\\d{1,2}:)?\\d{0,3}(:([0-5]\\d?)?)?|(\\d{1,2}:)?\\d{0,3}:[0-5]\\d\\.\\d{0,3}" : "\\d{0,3}(:([0-5]\\d?)?)?");
    }

    @Override
    protected Integer parse(String text) {
        if (!text.matches(".*\\d.*")) return null;
        String[] fraction = text.split("\\.", -1);
        String[] parts = fraction[0].split(":", -1);
        int seconds = 0;
        for (String part : parts) seconds = seconds * 60 + (part.isEmpty() ? 0 : Integer.parseInt(part));
        if (parts.length == 1) seconds *= 60;
        if (!this.millis) return seconds;
        return seconds * 1000 + (fraction.length == 1 ? 0 : Integer.parseInt((fraction[1] + "000").substring(0, 3)));
    }

    @Override
    protected String format(int value) {
        if (!this.millis) return String.format("%d:%02d", value / 60, value % 60);
        String seconds = String.format("%02d.%03d", value / 1000 % 60, value % 1000);
        int minutes = value / 60000;
        return minutes >= 60 ? String.format("%d:%02d:%s", minutes / 60, minutes % 60, seconds) : minutes + ":" + seconds;
    }

    @Override
    protected String getSuggestion() {
        String text = this.getText();
        if (!this.isFocused() || text.isEmpty()) return "";
        String end = this.millis ? ".000" : "";
        if (text.endsWith(":")) return "00" + end;
        if (!text.contains(":")) return ":00" + end;
        return text.matches(".*:\\d\\d") ? end : "";
    }
}
