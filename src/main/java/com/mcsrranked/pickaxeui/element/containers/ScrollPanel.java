package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.AnimatedValue;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;

public class ScrollPanel extends Panel {

    public static final int BAR_SPACE = 6;
    private static final int GLIDE_MS = 80;
    private static final int FADE = 10;

    private final AnimatedValue scroll = new AnimatedValue(0);
    private final AnimatedValue barHover = new AnimatedValue(0);
    private float target;
    private float offset;
    private float drawnTop;
    private float drawnBottom;
    private Component centered;
    private boolean dragging;
    private double grab;

    public float getScroll() {
        return this.target;
    }

    public void setScroll(float scroll) {
        this.centered = null;
        this.moveTo(scroll, 0);
    }

    public void scrollTo(Component component) {
        this.centered = component;
    }

    public void reveal(Component component) {
        float top = this.topOf(component);
        float bottom = top + component.getHeight();
        if (top - this.target < this.getViewTop()) {
            this.moveTo(top - this.getViewTop(), GLIDE_MS);
        } else if (bottom - this.target > this.getViewBottom()) {
            this.moveTo(bottom - this.getViewBottom(), GLIDE_MS);
        }
    }

    private void moveTo(float target, int duration) {
        this.target = Math.max(0, target);
        this.scroll.animateTo(this.target, duration);
    }

    private float topOf(Component component) {
        float top = this.getContentStart() + component.getY();
        for (Container parent = component.getParent(); parent != null && parent != this; parent = parent.getParent()) {
            top += parent.getContentY();
        }
        return top;
    }

    private float getContentStart() {
        return super.getContentY() - this.y;
    }

    private float getViewTop() {
        return Math.max(this.getHeaderHeight(), this.getInset());
    }

    private float getViewBottom() {
        return this.height - this.getInset();
    }

    private float getMaxScroll() {
        float bottom = 0;
        for (Component child : this.getChildren()) {
            if (child.isVisible()) bottom = Math.max(bottom, child.getY() + child.getHeight());
        }
        return Math.max(0, this.getContentStart() + bottom + this.getPadding() - this.height);
    }

    public boolean isScrollable() {
        return this.getMaxScroll() > 0;
    }

    private float getHandleHeight(float maxScroll) {
        float view = this.getViewBottom() - this.getViewTop();
        return Math.max(Math.min(16, view), view * view / (view + maxScroll));
    }

    private float getHandleY(float maxScroll) {
        float travel = this.getViewBottom() - this.getViewTop() - this.getHandleHeight(maxScroll);
        return this.y + this.getViewTop() + travel * this.offset / maxScroll;
    }

    private boolean isMouseInView(double mouseY) {
        return mouseY >= this.y + this.getViewTop() && mouseY < this.y + this.getViewBottom();
    }

    private boolean isOverBar(double mouseX, double mouseY) {
        return mouseX >= this.x + this.width - BAR_SPACE && this.isMouseInView(mouseY) && this.isScrollable();
    }

    private void update(double pixelScale) {
        if (this.centered != null) {
            float middle = this.topOf(this.centered) + this.centered.getHeight() / 2;
            this.setScroll(middle - (this.getViewTop() + this.getViewBottom()) / 2);
        }
        float maxScroll = this.getMaxScroll();
        if (this.target > maxScroll) this.moveTo(maxScroll, 0);
        this.offset = (float) (Math.round(Math.min(maxScroll, this.scroll.get()) * pixelScale) / pixelScale);
    }

    @Override
    public float getContentY() {
        return super.getContentY() - this.offset;
    }

    @Override
    public float getContentWidth() {
        return super.getContentWidth() - Math.max(0, BAR_SPACE - this.getPadding());
    }

    @Override
    protected boolean isInView(Component child) {
        float top = this.getContentStart() + child.getY() - this.offset;
        return top + child.getHeight() > this.drawnTop && top < this.drawnBottom;
    }

    @Override
    public Component componentAt(double mouseX, double mouseY) {
        Component hit = super.componentAt(mouseX, mouseY);
        return hit != null && (this.isOverBar(mouseX, mouseY) || !this.isMouseInView(mouseY)) ? this : hit;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        float next = Math.max(0, Math.min(this.getMaxScroll(), this.target - (float) amount * 24));
        if (next == this.target) return false;
        this.moveTo(next, GLIDE_MS);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !this.isOverBar(mouseX, mouseY)) return false;
        float maxScroll = this.getMaxScroll();
        float handleY = this.getHandleY(maxScroll);
        float handleHeight = this.getHandleHeight(maxScroll);
        this.grab = mouseY >= handleY && mouseY < handleY + handleHeight ? mouseY - handleY : handleHeight / 2;
        this.dragging = true;
        this.scrollToMouse(mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.dragging) return false;
        this.scrollToMouse(mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.dragging) return false;
        this.dragging = false;
        return true;
    }

    private void scrollToMouse(double mouseY) {
        float maxScroll = this.getMaxScroll();
        float travel = this.getViewBottom() - this.getViewTop() - this.getHandleHeight(maxScroll);
        if (travel <= 0) return;
        double progress = (mouseY - this.grab - this.y - this.getViewTop()) / travel;
        this.setScroll((float) Math.max(0, Math.min(1, progress)) * maxScroll);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.update(renderer.getPixelScale());
        super.render(renderer, mouseX, mouseY, delta);
    }

    private void renderRows(UIRenderer renderer, int mouseX, int mouseY, float delta, float top, float bottom, float alpha) {
        float outerAlpha = renderer.getAlpha();
        this.drawnTop = top;
        this.drawnBottom = bottom;
        renderer.pushClip(this.x + this.getInset(), this.y + top, this.width - this.getInset() * 2, bottom - top);
        renderer.setAlpha(outerAlpha * alpha);
        super.renderChildren(renderer, mouseX, mouseY, delta);
        renderer.setAlpha(outerAlpha);
        renderer.popClip();
    }

    @Override
    protected void renderChildren(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float top = this.y + this.getViewTop();
        float bottom = this.y + this.getViewBottom();
        float maxScroll = this.getMaxScroll();
        float above = Math.min(1, this.offset / FADE);
        float below = Math.min(1, (maxScroll - this.offset) / FADE);
        this.renderRows(renderer, mouseX, mouseY, delta, this.getViewTop() + (above > 0 ? FADE : 0), this.getViewBottom() - (below > 0 ? FADE : 0), 1);
        for (int i = 0; i < FADE; i++) {
            float progress = (i + 1) / (FADE + 1F);
            float hidden = 1 - progress * progress;
            float stripTop = this.getViewTop() + i;
            float stripBottom = this.getViewBottom() - i;
            if (above > 0) this.renderRows(renderer, mouseX, mouseY, delta, stripTop, stripTop + 1, 1 - above * hidden);
            if (below > 0) this.renderRows(renderer, mouseX, mouseY, delta, stripBottom - 1, stripBottom, 1 - below * hidden);
        }

        if (maxScroll <= 0) return;
        this.barHover.animateTo(this.dragging || this.isHovered() && this.isOverBar(mouseX, mouseY) ? 1 : 0, 50);
        float barX = this.x + this.width - 4;
        float handleY = renderer.snap(this.getHandleY(maxScroll));
        renderer.fill(barX, top, barX + 2, bottom, Colors.withAlpha(Palette.SMOKE, 0.15F));
        renderer.fill(barX, handleY, barX + 2, handleY + this.getHandleHeight(maxScroll), Colors.lerp(Colors.withAlpha(Palette.SMOKE, 0.5F), Palette.WHITE, this.barHover.get()));
    }
}
