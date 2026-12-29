package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.Text;

public class PopupButton extends Button {

    private static final int GAP = 2;

    private final Component popup;
    private final float popupWidth;
    private final float popupHeight;

    public PopupButton(Text text, Component popup, float popupWidth, float popupHeight) {
        super(text);
        this.popup = popup;
        this.popupWidth = popupWidth;
        this.popupHeight = popupHeight;
        this.setOnPress(button -> this.toggle());
        this.setSelected(this::isOpen);
    }

    public boolean isOpen() {
        return this.popup.getParent() != null;
    }

    public void toggle() {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen == null) return;
        if (this.isOpen()) {
            screen.closePopup(this.popup);
            return;
        }
        float left = (float) this.toScreenX(this.x);
        float top = (float) this.toScreenY(this.y);
        float above = top - GAP - this.popupHeight;
        float below = top + this.height + GAP;
        boolean up = this.getAnchor() == Edge.BOTTOM ? above >= 0 : below + this.popupHeight > screen.height;
        this.popup.setBounds(Math.max(0, Math.min(left, screen.width - this.popupWidth)), up ? above : below, this.popupWidth, this.popupHeight);
        screen.openPopup(this.popup);
    }
}
