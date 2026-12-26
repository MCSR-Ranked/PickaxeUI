package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;

public class IconLabel extends Component {

    private Icon icon;
    private int color = Palette.WHITE;
    private Runnable onPress;

    public IconLabel(Icon icon) {
        this.icon = icon;
    }

    public IconLabel setIcon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public IconLabel setColor(int color) {
        this.color = color;
        return this;
    }

    public IconLabel setOnPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.onPress == null) return false;
        playClickSound();
        this.onPress.run();
        return true;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float iconX = renderer.snap(this.x + (this.width - this.icon.getWidth()) / 2);
        float iconY = renderer.snap(this.y + (this.height - this.icon.getHeight()) / 2);
        if (this.isActive()) {
            this.icon.draw(renderer, iconX, iconY, this.color, Palette.DARK);
        } else {
            this.icon.draw(renderer, iconX, iconY, Colors.withAlpha(Palette.SMOKE, 0.45F));
        }
    }
}
