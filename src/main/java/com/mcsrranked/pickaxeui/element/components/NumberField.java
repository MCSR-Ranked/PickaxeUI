package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.UIRenderer;
import org.lwjgl.glfw.GLFW;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class NumberField extends InputField {

    private final IntSupplier value;
    private final IntConsumer onChange;
    private int min = Integer.MIN_VALUE;
    private int max = Integer.MAX_VALUE;
    private int step = 1;
    private Integer emptyValue;

    public NumberField(IntSupplier value, IntConsumer onChange) {
        this.value = value;
        this.onChange = onChange;
        this.setMaxLength(11);
        this.setFilter(this::canType);
        this.setValidator(this::isInRange);
        this.setOnChange(this::typed);
    }

    public NumberField setRange(int min, int max) {
        this.min = min;
        this.max = max;
        this.setMaxLength(Math.max(this.format(min).length(), this.format(max).length()));
        return this;
    }

    public NumberField setStep(int step) {
        this.step = step;
        return this;
    }

    public NumberField setEmptyValue(int emptyValue) {
        this.emptyValue = emptyValue;
        return this;
    }

    protected boolean canType(String text) {
        return text.matches(this.min < 0 ? "-?\\d*" : "\\d*");
    }

    protected Integer parse(String text) {
        try {
            return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, Long.parseLong(text)));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected String format(int value) {
        return String.valueOf(value);
    }

    private boolean isInRange(String text) {
        if (text.isEmpty()) return true;
        Integer typed = this.parse(text);
        return typed != null && typed >= this.min && typed <= this.max;
    }

    private void typed(String text) {
        if (text.isEmpty()) {
            if (this.emptyValue != null) this.change(this.emptyValue);
        } else if (this.isInRange(text)) {
            this.change(this.parse(text));
        }
    }

    private void change(int newValue) {
        if (newValue != this.value.getAsInt()) this.onChange.accept(newValue);
    }

    private void commit() {
        Integer typed = this.parse(this.getText());
        if (typed != null) this.change(Math.max(this.min, Math.min(this.max, typed)));
        this.showValue();
    }

    private void showValue() {
        int current = this.value.getAsInt();
        String text = this.emptyValue != null && current == this.emptyValue ? "" : this.format(current);
        if (!text.equals(this.getText())) this.setText(text);
    }

    private void stepBy(int amount) {
        Integer typed = this.parse(this.getText());
        long next = (long) (typed == null ? this.value.getAsInt() : typed) + amount;
        this.change((int) Math.max(this.min, Math.min(this.max, next)));
        this.showValue();
    }

    @Override
    public void setFocused(boolean focused) {
        if (this.isFocused() && !focused) this.commit();
        super.setFocused(focused);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_UP:
                this.stepBy(this.step);
                return true;
            case GLFW.GLFW_KEY_DOWN:
                this.stepBy(-this.step);
                return true;
            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_KP_ENTER:
                this.commit();
                break;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!this.isFocused()) return false;
        this.stepBy(amount > 0 ? this.step : -this.step);
        return true;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (!this.isFocused()) this.showValue();
        super.render(renderer, mouseX, mouseY, delta);
    }
}
