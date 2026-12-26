package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import com.mcsrranked.pickaxeui.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class Slider extends Button {

    private static final float HANDLE_WIDTH = 3;
    private static final float HANDLE_HEIGHT = 5;

    private final DoubleSupplier value;
    private final DoubleConsumer onChange;
    private double min;
    private double max = 1;
    private double step;
    private DoubleFunction<Text> text = value -> new LiteralText(this.format(value));
    private Runnable onRelease = () -> {};
    private boolean dragging;
    private boolean focusedByMouse;

    public Slider(DoubleSupplier value, DoubleConsumer onChange) {
        super(LiteralText.EMPTY);
        this.value = value;
        this.onChange = onChange;
        this.setText(() -> this.text.apply(this.getValue()));
    }

    public static Slider ofInt(IntSupplier value, IntConsumer onChange) {
        return new Slider(value::getAsInt, newValue -> onChange.accept((int) Math.round(newValue))).setStep(1);
    }

    public Slider setRange(double min, double max) {
        this.min = min;
        this.max = max;
        return this;
    }

    public Slider setStep(double step) {
        this.step = step;
        return this;
    }

    public Slider setText(DoubleFunction<Text> text) {
        this.text = text;
        return this;
    }

    public Slider setOnRelease(Runnable onRelease) {
        this.onRelease = onRelease;
        return this;
    }

    @Override
    public Button setAnchor(Edge anchor) {
        return super.setAnchor(anchor == Edge.TOP ? Edge.TOP : Edge.BOTTOM);
    }

    public double getValue() {
        return Math.max(this.min, Math.min(this.max, this.value.getAsDouble()));
    }

    public void setValue(double value) {
        if (this.step > 0) value = this.min + Math.round((value - this.min) / this.step) * this.step;
        value = Math.max(this.min, Math.min(this.max, Math.round(value * 1e9) / 1e9));
        if (value != this.getValue()) this.onChange.accept(value);
    }

    private double getProgress() {
        return this.max > this.min ? (this.getValue() - this.min) / (this.max - this.min) : 0;
    }

    private void setFromMouse(double mouseX) {
        double progress = (mouseX - this.x - HANDLE_WIDTH / 2) / (this.width - HANDLE_WIDTH);
        this.setValue(this.min + Math.max(0, Math.min(1, progress)) * (this.max - this.min));
    }

    private String format(double value) {
        int decimals = 2;
        if (this.step > 0) {
            decimals = 0;
            while (decimals < 6 && Math.abs(this.step * Math.pow(10, decimals) - Math.round(this.step * Math.pow(10, decimals))) > 1e-6) decimals++;
        }
        return String.format("%." + decimals + "f", value);
    }

    private void release() {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        this.onRelease.run();
    }

    @Override
    public boolean isFocusable() {
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        this.focusedByMouse = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        this.dragging = true;
        this.focusedByMouse = true;
        this.setFromMouse(mouseX);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.dragging) return false;
        this.setFromMouse(mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.dragging) return false;
        this.dragging = false;
        this.release();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean left = keyCode == GLFW.GLFW_KEY_LEFT;
        if (!left && keyCode != GLFW.GLFW_KEY_RIGHT) return false;
        this.focusedByMouse = false;
        if (Screen.hasControlDown()) {
            this.setValue(left ? this.min : this.max);
        } else {
            double amount = this.step > 0 ? this.step : (this.max - this.min) / (this.width - HANDLE_WIDTH);
            this.setValue(this.getValue() + (left ? -amount : amount));
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode != GLFW.GLFW_KEY_LEFT && keyCode != GLFW.GLFW_KEY_RIGHT) return false;
        this.release();
        return true;
    }

    @Override
    protected float getOutlineAlpha() {
        return this.isActive() && (this.dragging || this.isFocused() && !this.focusedByMouse) ? 1 : super.getOutlineAlpha();
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        boolean active = this.isActive();
        float progress = (float) this.getProgress();
        int filled = Theme.getCurrent().getBarColor(this, active ? Palette.SHINY_GREEN : Colors.withAlpha(Palette.SHINY_GREEN, 0.5F));
        int empty = Colors.withAlpha(Palette.SMOKE, active ? 0.5F : 0.25F);

        this.renderFill(renderer);
        this.renderOutline(renderer, this.getOutlineAlpha(), progress > 0 ? filled : empty, progress >= 1 ? filled : empty);

        boolean top = this.getAnchor() == Edge.TOP;
        float right = this.x + this.width;
        float barTop = top ? this.y : this.y + this.height - BAR_SIZE;
        float handleX = renderer.snap(this.x + progress * (this.width - HANDLE_WIDTH));
        renderer.fill(this.x, barTop, handleX + HANDLE_WIDTH / 2, barTop + BAR_SIZE, filled);
        renderer.fill(handleX + HANDLE_WIDTH / 2, barTop, right, barTop + BAR_SIZE, empty);
        float handleTop = top ? this.y : this.y + this.height - HANDLE_HEIGHT;
        Theme.getCurrent().renderBar(renderer, this, this.getAnchor());
        if (!Theme.getCurrent().renderSliderHandle(renderer, this, handleX + HANDLE_WIDTH / 2)) {
            renderer.fill(handleX, handleTop, handleX + HANDLE_WIDTH, handleTop + HANDLE_HEIGHT, active ? Palette.WHITE : Colors.withAlpha(Palette.SMOKE, 0.45F));
        }

        this.renderLabel(renderer, mouseX, mouseY, delta);
    }
}
