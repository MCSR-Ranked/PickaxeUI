package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class DropArea<T> extends Container {

    private final DragGroup<T> group;
    private final Consumer<List<T>> onDrop;

    public DropArea(DragGroup<T> group, Consumer<List<T>> onDrop) {
        this.group = group;
        this.onDrop = onDrop;
    }

    DragGroup<T> getGroup() {
        return this.group;
    }

    void drop(List<T> items) {
        this.onDrop.accept(items);
    }

    List<T> getNewItems(Collection<T> items) {
        List<T> newItems = new ArrayList<>(items);
        for (Component child : this.getChildren()) {
            if (child instanceof ItemList) newItems.removeAll(((ItemList<?>) child).getItems());
        }
        return newItems;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !this.group.dropSelected(this)) return false;
        playClickSound();
        return true;
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        super.render(renderer, mouseX, mouseY, delta);
        if (this.group.isTarget(this)) renderer.outline(this.x, this.y, this.x + this.width, this.y + this.height).color(Palette.WHITE).draw();
    }
}
