package com.mcsrranked.pickaxeui.theme;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Slider;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class Theme {

    public static final Theme DEFAULT = new Theme();

    private static Theme current = DEFAULT;

    public static Theme getCurrent() {
        return current;
    }

    public static void setCurrent(Theme theme) {
        current = theme;
    }

    public void renderBar(UIRenderer renderer, Component component, Edge bar) {
    }

    public int getBarColor(Component component, int color) {
        return color;
    }

    public void renderOption(UIRenderer renderer, Component option, boolean selected) {
    }

    public void renderVanillaButton(MatrixStack matrices, AbstractButtonWidget button, boolean hovered, float alpha) {
    }

    public Identifier replaceTexture(Identifier texture) {
        return texture;
    }

    public boolean hasColoredToggles() {
        return false;
    }

    public boolean renderSliderHandle(UIRenderer renderer, Slider slider, float centerX) {
        return false;
    }
}
