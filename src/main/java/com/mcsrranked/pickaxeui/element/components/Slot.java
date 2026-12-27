package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;

public class Slot<T> extends Component {

    private final SlotGroup<T> group;
    private T item;
    private boolean outlined;
    private IconLabel held;
    private double grabX;
    private double grabY;

    Slot(SlotGroup<T> group, T item) {
        this.group = group;
        this.item = item;
    }

    public Slot<T> setOutlined(boolean outlined) {
        this.outlined = outlined;
        return this;
    }

    public T getItem() {
        return this.item;
    }

    public void setItem(T item) {
        this.item = item;
    }

    @Override
    public Text getTooltip() {
        return this.item == null ? super.getTooltip() : this.group.getTooltip(this.item);
    }

    boolean isHeld() {
        return this.held != null && this.held.getParent() != null;
    }

    boolean isUnder(double screenX, double screenY) {
        for (Component component = this; component != null; component = component.getParent()) {
            if (!component.isVisible() || !component.contains(component.toLocalX(screenX), component.toLocalY(screenY))) return false;
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.item == null) return false;
        if (this.group.isPressable()) {
            playClickSound();
            this.group.press(this.item);
            return true;
        }
        if (!this.group.isDraggable()) return false;
        this.held = null;
        this.grabX = mouseX - this.x;
        this.grabY = mouseY - this.y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen == null || this.item == null || !this.group.isDraggable()) return false;
        if (this.held == null) {
            this.held = new IconLabel(this.group.getIcon(this.item));
            screen.openPopup(this.held);
        } else if (!this.isHeld()) {
            return true;
        }
        double screenX = this.toScreenX(mouseX);
        double screenY = this.toScreenY(mouseY);
        this.held.setBounds((float) (screenX - this.grabX), (float) (screenY - this.grabY), this.width, this.height);
        this.group.drag(this, screenX, screenY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!this.isHeld()) {
            this.group.cancel();
            return false;
        }
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen != null) screen.closePopup(this.held);
        if (this.group.drop()) playClickSound();
        return true;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        boolean target = this.group.isTarget(this);
        float hover = target ? 1 : this.item != null && (this.group.isDraggable() || this.group.isPressable()) ? this.getHoverProgress() : 0;
        float rest = this.outlined ? 0.15F : 0;
        float outline = rest + (1 - rest) * hover;
        if (outline > 0) renderer.outline(this.x, this.y, this.x + this.width, this.y + this.height).color(Colors.withAlpha(Palette.WHITE, outline)).draw();
        if (this.item == null || this.isHeld()) return;
        Icon icon = this.group.getIcon(this.item);
        icon.draw(renderer, renderer.snap(this.x + (this.width - icon.getWidth()) / 2), renderer.snap(this.y + (this.height - icon.getHeight()) / 2), Palette.WHITE);
    }
}
