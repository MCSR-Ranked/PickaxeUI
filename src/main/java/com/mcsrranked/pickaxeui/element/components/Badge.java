package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.*;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public class Badge extends Component {

    public static final int HEIGHT = 16;
    private static final int PADDING = 4;

    private final Label label;
    private Icon icon;
    private boolean blur;

    public Badge(Text text) {
        this.label = new Label(text);
    }

    public Badge setText(Supplier<Text> text) {
        this.label.setText(text);
        return this;
    }

    public Badge setIcon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public Badge setBlur(boolean blur) {
        this.blur = blur;
        return this;
    }

    private float getIconSpace() {
        return this.icon == null ? 0 : this.icon.getWidth() + PADDING;
    }

    public float getContentWidth() {
        return PADDING * 2 + this.getIconSpace() + this.label.getTextWidth() - 1;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        if (this.blur) renderer.blur(this.x, this.y, right, bottom);
        renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, 0.5F));
        renderer.outline(this.x, this.y, right, bottom).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        float left = renderer.snap(this.x + PADDING + Math.max(0, this.width - this.getContentWidth()) / 2);
        if (this.icon != null) this.icon.draw(renderer, left, renderer.snap(this.y + (this.height - this.icon.getHeight()) / 2), Palette.WHITE, Palette.DARK);
        this.label.setBounds(left + this.getIconSpace(), this.y + 0.5F, right - PADDING - left - this.getIconSpace() + 1, this.height);
        this.label.render(renderer, mouseX, mouseY, delta);
    }
}
