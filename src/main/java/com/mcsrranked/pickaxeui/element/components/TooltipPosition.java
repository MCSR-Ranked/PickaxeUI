package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Edge;

public class TooltipPosition {

    private final Edge side;
    private final boolean inside;
    private final float customX;
    private final float customY;
    private Align align = Align.CENTER;
    private boolean fullWidth;
    private Component target;

    private TooltipPosition(Edge side, boolean inside, float customX, float customY) {
        this.side = side;
        this.inside = inside;
        this.customX = customX;
        this.customY = customY;
    }

    public static TooltipPosition outside(Edge side) {
        return new TooltipPosition(side, false, 0, 0);
    }

    public static TooltipPosition inside(Edge side) {
        return new TooltipPosition(side, true, 0, 0);
    }

    public static TooltipPosition custom(float x, float y) {
        return new TooltipPosition(null, false, x, y);
    }

    public TooltipPosition setAlign(Align align) {
        this.align = align;
        return this;
    }

    public TooltipPosition setFullWidth(boolean fullWidth) {
        this.fullWidth = fullWidth;
        return this;
    }

    public TooltipPosition setTarget(Component target) {
        this.target = target;
        return this;
    }

    Edge getSide() {
        return this.side;
    }

    boolean isInside() {
        return this.inside;
    }

    float getCustomX() {
        return this.customX;
    }

    float getCustomY() {
        return this.customY;
    }

    Align getAlign() {
        return this.align;
    }

    boolean isFullWidth() {
        return this.fullWidth;
    }

    Component getTarget() {
        return this.target;
    }

    public enum Align { START, CENTER, END }
}
