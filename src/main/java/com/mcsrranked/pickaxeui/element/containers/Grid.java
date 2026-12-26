package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.UIRenderer;

public class Grid extends Container {

    private final float cellWidth;
    private final float cellHeight;
    private int gap = 4;

    public Grid(float cellWidth, float cellHeight) {
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
    }

    public Grid setGap(int gap) {
        this.gap = gap;
        return this;
    }

    public float getContentHeight(float width) {
        int count = this.getVisibleCount();
        if (count == 0) return 0;
        int columns = this.getColumns(width, count);
        int rows = (count + columns - 1) / columns;
        return rows * (this.cellHeight + this.gap) - this.gap;
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutCells();
    }

    private int getVisibleCount() {
        return (int) this.getChildren().stream().filter(Component::isVisible).count();
    }

    private int getColumns(float width, int count) {
        return Math.max(1, Math.min(count, (int) ((width + this.gap) / (this.cellWidth + this.gap))));
    }

    private void layoutCells() {
        int columns = this.getColumns(this.width, this.getVisibleCount());
        float left = (this.width - columns * (this.cellWidth + this.gap) + this.gap) / 2;
        int index = 0;
        for (Component child : this.getChildren()) {
            if (!child.isVisible()) continue;
            child.setBounds(left + index % columns * (this.cellWidth + this.gap), index / columns * (this.cellHeight + this.gap), this.cellWidth, this.cellHeight);
            index++;
        }
    }

    @Override
    protected boolean isInView(Component child) {
        for (Container parent = this.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof ScrollPanel) return ((ScrollPanel) parent).isInView(child);
        }
        return true;
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.layoutCells();
    }
}
