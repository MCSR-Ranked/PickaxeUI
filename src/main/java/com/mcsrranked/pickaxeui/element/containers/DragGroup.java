package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.IconLabel;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public class DragGroup<T> {

    private static final int HOLD_MS = 250;
    private static final int MOVE_DISTANCE = 4;

    private final Function<T, Text> name;
    private Function<T, Icon> icon;
    private Predicate<T> canDrag = item -> true;
    private final Set<T> selected = new LinkedHashSet<>();
    private final List<T> dragged = new ArrayList<>();
    private T pressed;
    private long pressedAt;
    private double pressX;
    private double pressY;
    private double mouseX;
    private double mouseY;
    private Held held;
    private DropArea<T> target;

    public DragGroup(Function<T, Text> name) {
        this.name = name;
    }

    public DragGroup<T> setIcon(Function<T, Icon> icon) {
        this.icon = icon;
        return this;
    }

    public DragGroup<T> setCanDrag(Predicate<T> canDrag) {
        this.canDrag = canDrag;
        return this;
    }

    public boolean isSelected(T item) {
        return this.selected.contains(item);
    }

    public boolean hasSelected() {
        return !this.selected.isEmpty();
    }

    public void clearSelected() {
        this.selected.clear();
    }

    boolean canDrag(T item) {
        return this.canDrag.test(item);
    }

    boolean isTarget(DropArea<T> area) {
        return this.isHeld() && this.target == area;
    }

    private boolean isHeld() {
        return this.held != null && this.held.getParent() != null;
    }

    void press(T item, double screenX, double screenY) {
        this.cancel();
        if (!this.canDrag(item)) return;
        this.pressed = item;
        this.pressedAt = Util.getMeasuringTimeMs();
        this.pressX = this.mouseX = screenX;
        this.pressY = this.mouseY = screenY;
    }

    void drag(double screenX, double screenY) {
        this.mouseX = screenX;
        this.mouseY = screenY;
        if (Math.abs(screenX - this.pressX) + Math.abs(screenY - this.pressY) > MOVE_DISTANCE) this.hold();
    }

    private void hold() {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen == null || this.pressed == null || !this.dragged.isEmpty()) return;
        if (this.isSelected(this.pressed)) this.dragged.addAll(this.selected);
        else this.dragged.add(this.pressed);
        this.held = new Held();
        screen.openPopup(this.held);
    }

    boolean release() {
        if (this.pressed == null) return false;
        T item = this.pressed;
        List<T> items = new ArrayList<>(this.dragged);
        DropArea<T> area = this.isHeld() ? this.findTarget() : null;
        this.cancel();
        if (items.isEmpty()) {
            this.select(item);
            return true;
        }
        if (area == null) return false;
        if (this.isSelected(item)) this.selected.clear();
        area.drop(area.getNewItems(items));
        return true;
    }

    private void select(T item) {
        if (Screen.hasControlDown()) {
            if (!this.selected.remove(item)) this.selected.add(item);
            return;
        }
        boolean wasOnlyOne = this.selected.size() == 1 && this.isSelected(item);
        this.selected.clear();
        if (!wasOnlyOne) this.selected.add(item);
    }

    boolean dropSelected(DropArea<T> area) {
        List<T> items = area.getNewItems(this.selected);
        this.selected.clear();
        if (items.isEmpty()) return false;
        area.drop(items);
        return true;
    }

    private void cancel() {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen != null && this.isHeld()) screen.closePopup(this.held);
        this.held = null;
        this.target = null;
        this.pressed = null;
        this.dragged.clear();
    }

    void tick() {
        this.selected.removeIf(item -> !this.canDrag(item));
        if (this.pressed == null) return;
        this.dragged.removeIf(item -> !this.canDrag(item));
        boolean released = GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_RELEASE;
        if (released || !this.canDrag(this.pressed)) this.cancel();
        else if (Util.getMeasuringTimeMs() - this.pressedAt >= HOLD_MS) this.hold();
    }

    @SuppressWarnings("unchecked")
    private DropArea<T> findTarget() {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        Component component = screen == null ? null : screen.contentAt(this.mouseX, this.mouseY);
        while (component != null && !(component instanceof DropArea && ((DropArea<?>) component).getGroup() == this)) component = component.getParent();
        DropArea<T> area = (DropArea<T>) component;
        return area == null || area.getNewItems(this.dragged).isEmpty() ? null : area;
    }

    private Text getHeldText() {
        if (this.dragged.isEmpty()) return LiteralText.EMPTY;
        LiteralText text = new LiteralText("");
        text.append(this.name.apply(this.dragged.get(0)));
        if (this.dragged.size() > 1) text.append(Colors.text(" +" + (this.dragged.size() - 1), Palette.SMOKE));
        return text;
    }

    private class Held extends Container {

        private static final int OFFSET = 6;
        private static final int PADDING = 4;
        private static final int HEIGHT = 16;

        private final IconLabel image = DragGroup.this.icon == null ? null : this.add(new IconLabel(DragGroup.this.icon.apply(DragGroup.this.dragged.get(0))));
        private final Label label = this.add(new Label(LiteralText.EMPTY).setText(DragGroup.this::getHeldText));

        @Override
        public Component componentAt(double mouseX, double mouseY) {
            return this;
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
            PickaxeUIScreen screen = PickaxeUIScreen.current();
            Component component = screen == null ? null : screen.contentAt(mouseX, mouseY);
            for (; component != null; component = component.getParent()) {
                if (component.isActive() && component.mouseScrolled(component.toLocalX(mouseX), component.toLocalY(mouseY), amount)) return true;
            }
            return false;
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            DragGroup.this.target = DragGroup.this.findTarget();
            float textX = PADDING;
            if (this.image != null) {
                this.image.setBounds(PADDING, 0, HEIGHT - PADDING * 2, HEIGHT);
                textX = HEIGHT;
            }
            this.label.setBounds(textX, 0, this.label.getTextWidth(), HEIGHT);
            this.setBounds(renderer.snap(DragGroup.this.mouseX + OFFSET), renderer.snap(DragGroup.this.mouseY + OFFSET), textX + this.label.getWidth() + PADDING, HEIGHT);
            renderer.fill(this.x, this.y, this.x + this.width, this.y + this.height, Colors.withAlpha(Palette.REFRESH_BLACK, 0.9F));
            renderer.outline(this.x, this.y, this.x + this.width, this.y + this.height).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        }
    }
}
