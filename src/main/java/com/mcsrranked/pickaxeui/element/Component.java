package com.mcsrranked.pickaxeui.element;

import com.mcsrranked.pickaxeui.render.AnimatedValue;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.Supplier;

public abstract class Component {

    protected float x;
    protected float y;
    protected float width;
    protected float height;
    private boolean visible = true;
    private boolean active = true;
    private boolean hovered;
    private boolean focused;
    private final AnimatedValue hover = new AnimatedValue(0);
    private Container parent;
    private Supplier<Text> tooltip;
    private Edge tooltipEdge;
    private Component tooltipAnchor;

    public void setBounds(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public Component setVisible(boolean visible) {
        this.visible = visible;
        return this;
    }

    public boolean isActive() {
        return this.active;
    }

    public Component setActive(boolean active) {
        this.active = active;
        return this;
    }

    public boolean isShowing() {
        return this.isVisible() && (this.parent == null || this.parent.isShowing());
    }

    public boolean isFocusable() {
        return false;
    }

    public boolean releasesFocusOnEscape() {
        return true;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public void collectFocusable(List<Component> focusable) {
        if (this.visible && this.active && this.isFocusable()) focusable.add(this);
    }

    public boolean isHovered() {
        return this.hovered;
    }

    public void updateHover(Component hovered) {
        boolean isHovered = this == hovered && this.active;
        if (this.hovered == isHovered) return;
        this.hovered = isHovered;
        this.hover.animateTo(isHovered ? 1 : 0, 50);
    }

    public float getHoverProgress() {
        return this.hover.get();
    }

    public Component setTooltip(Supplier<Text> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    public Text getTooltip() {
        return this.tooltip == null ? null : this.tooltip.get();
    }

    public Component setTooltipEdge(Edge tooltipEdge) {
        this.tooltipEdge = tooltipEdge;
        return this;
    }

    public Edge getTooltipEdge() {
        return this.tooltipEdge;
    }

    public Component setTooltipAnchor(Component tooltipAnchor) {
        this.tooltipAnchor = tooltipAnchor;
        return this;
    }

    public Component getTooltipAnchor() {
        return this.tooltipAnchor != null || this.parent == null ? this.tooltipAnchor : this.parent.getTooltipAnchor();
    }

    public Container getParent() {
        return this.parent;
    }

    void setParent(Container parent) {
        this.parent = parent;
    }

    public double toLocalX(double screenX) {
        return this.parent == null ? screenX : this.parent.toLocalX(screenX) - this.parent.getContentX();
    }

    public double toLocalY(double screenY) {
        return this.parent == null ? screenY : this.parent.toLocalY(screenY) - this.parent.getContentY();
    }

    public double toScreenX(double localX) {
        return this.parent == null ? localX : this.parent.toScreenX(localX + this.parent.getContentX());
    }

    public double toScreenY(double localY) {
        return this.parent == null ? localY : this.parent.toScreenY(localY + this.parent.getContentY());
    }

    protected static void playClickSound() {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
    }

    public Component componentAt(double mouseX, double mouseY) {
        return this.visible && this.contains(mouseX, mouseY) ? this : null;
    }

    public abstract void render(UIRenderer renderer, int mouseX, int mouseY, float delta);

    public void tick() {
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        return false;
    }
}
