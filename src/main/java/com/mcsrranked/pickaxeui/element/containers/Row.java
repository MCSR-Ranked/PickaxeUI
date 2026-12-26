package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;

import java.util.HashMap;
import java.util.Map;

public class Row extends Container {

    private final Map<Component, Float> sizes = new HashMap<>();
    private int gap = 6;
    private int inset;
    private boolean topLine;

    public Row addCell(Component component, float size) {
        this.sizes.put(this.add(component), size);
        return this;
    }

    public Row addCell(Component component) {
        this.add(component);
        return this;
    }

    public Row setGap(int gap) {
        this.gap = gap;
        return this;
    }

    public Row setInset(int inset) {
        this.inset = inset;
        return this;
    }

    public Row setTopLine(boolean topLine) {
        this.topLine = topLine;
        return this;
    }

    @Override
    public void remove(Component child) {
        super.remove(child);
        this.sizes.remove(child);
    }

    @Override
    public void clear() {
        super.clear();
        this.sizes.clear();
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        float length = this.getLength();
        int count = this.getChildren().size();
        float used = Math.max(0, count - 1) * this.gap;
        for (float size : this.sizes.values()) used += size;
        int flexible = count - this.sizes.size();
        float share = flexible == 0 ? 0 : Math.max(0, length - used) / flexible;
        float start = this.getStart(flexible == 0 ? length - used : 0);
        for (Component child : this.getChildren()) {
            float size = this.sizes.getOrDefault(child, share);
            this.placeCell(child, start, size, this.inset);
            start += size + this.gap;
        }
    }

    protected float getLength() {
        return this.width;
    }

    protected float getStart(float unused) {
        return 0;
    }

    protected void placeCell(Component child, float start, float size, int inset) {
        child.setBounds(start, inset, size, this.height - inset * 2);
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (this.topLine) renderer.fill(this.x, this.y, this.x + this.width, this.y + 1, Colors.withAlpha(Palette.SMOKE, 0.15F));
    }
}
