package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.Icon;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;

public class SlotGroup<T> {

    private final Function<T, Icon> icon;
    private final List<Slot<T>> slots = new ArrayList<>();
    private Function<T, Text> tooltip = item -> null;
    private BiPredicate<Slot<T>, Slot<T>> canSwap = (from, to) -> true;
    private BiConsumer<Slot<T>, Slot<T>> onSwap = (from, to) -> {};
    private Consumer<T> onPress;
    private boolean draggable = true;
    private Slot<T> dragged;
    private Slot<T> target;

    public SlotGroup(Function<T, Icon> icon) {
        this.icon = icon;
    }

    public SlotGroup<T> setTooltip(Function<T, Text> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    public SlotGroup<T> setCanSwap(BiPredicate<Slot<T>, Slot<T>> canSwap) {
        this.canSwap = canSwap;
        return this;
    }

    public SlotGroup<T> setOnSwap(BiConsumer<Slot<T>, Slot<T>> onSwap) {
        this.onSwap = onSwap;
        return this;
    }

    public SlotGroup<T> setOnPress(Consumer<T> onPress) {
        this.onPress = onPress;
        return this;
    }

    public SlotGroup<T> setDraggable(boolean draggable) {
        this.draggable = draggable;
        return this;
    }

    public Slot<T> createSlot(T item) {
        Slot<T> slot = new Slot<>(this, item);
        this.slots.add(slot);
        return slot;
    }

    Icon getIcon(T item) {
        return this.icon.apply(item);
    }

    Text getTooltip(T item) {
        return this.tooltip.apply(item);
    }

    boolean isDraggable() {
        return this.draggable && this.onPress == null;
    }

    boolean isPressable() {
        return this.onPress != null;
    }

    void press(T item) {
        this.onPress.accept(item);
    }

    boolean isTarget(Slot<T> slot) {
        return this.target == slot && this.dragged.isHeld();
    }

    void drag(Slot<T> slot, double screenX, double screenY) {
        this.slots.removeIf(other -> other.getParent() == null);
        this.dragged = slot;
        this.target = null;
        for (Slot<T> other : this.slots) {
            if (other != slot && other.isUnder(screenX, screenY) && this.canSwap.test(slot, other)) this.target = other;
        }
    }

    boolean drop() {
        Slot<T> from = this.dragged;
        Slot<T> to = this.target;
        this.cancel();
        if (from == null || to == null) return false;
        T item = from.getItem();
        from.setItem(to.getItem());
        to.setItem(item);
        this.onSwap.accept(from, to);
        return true;
    }

    void cancel() {
        this.dragged = null;
        this.target = null;
    }
}
