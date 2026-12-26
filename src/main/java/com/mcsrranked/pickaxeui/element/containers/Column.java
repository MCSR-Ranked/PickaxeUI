package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;

public class Column extends Row {

    @Override
    protected float getLength() {
        return this.height;
    }

    @Override
    protected float getStart(float unused) {
        return Math.max(0, Math.round(unused / 2));
    }

    @Override
    protected void placeCell(Component child, float start, float size, int inset) {
        child.setBounds(inset, start, this.width - inset * 2, size);
    }
}
