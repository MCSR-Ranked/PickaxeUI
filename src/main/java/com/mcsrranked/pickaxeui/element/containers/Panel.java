package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;

public class Panel extends Container {

    private static final int HEADER_HEIGHT = 14;
    private static final int PADDING = 6;
    private static final float HEADER_OUTLINE_ALPHA = 0.15F;

    private Label title;
    private boolean background = true;
    private boolean blur;
    private boolean border;
    private boolean headerOutline;
    private int padding = PADDING;

    public Panel setTitle(Text title) {
        this.title = title == null ? null : new Label(title);
        return this;
    }

    public Panel setBackground(boolean background) {
        this.background = background;
        return this;
    }

    public Panel setBlur(boolean blur) {
        this.blur = blur;
        return this;
    }

    public Panel setBorder(boolean border) {
        this.border = border;
        return this;
    }

    public Panel setHeaderOutline(boolean headerOutline) {
        this.headerOutline = headerOutline;
        return this;
    }

    public Panel setPadding(int padding) {
        this.padding = padding;
        return this;
    }

    protected int getPadding() {
        return Math.max(this.padding, this.getInset());
    }

    protected int getInset() {
        return this.border ? 1 : 0;
    }

    public float getContentWidth() {
        return this.width - this.getPadding() * 2;
    }

    public Label getTitleLabel() {
        return this.title;
    }

    public int getHeaderHeight() {
        return this.title == null ? 0 : HEADER_HEIGHT;
    }

    @Override
    public float getContentX() {
        return this.x + this.getPadding();
    }

    @Override
    public float getContentY() {
        return this.y + this.getHeaderHeight() + this.getPadding();
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        if (this.blur) renderer.blur(this.x, this.y, right, bottom);
        if (this.background) renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, 0.5F));

        if (this.title != null) {
            float headerBottom = this.y + HEADER_HEIGHT;
            renderer.fill(this.x, this.y, right, headerBottom, Colors.withAlpha(Palette.REFRESH_BLACK, 0.95F));
            if (this.headerOutline) {
                renderer.outline(this.x, this.y, right, headerBottom)
                        .gradient(Colors.withAlpha(Palette.WHITE, HEADER_OUTLINE_ALPHA), Colors.withAlpha(Palette.SMOKE, HEADER_OUTLINE_ALPHA))
                        .draw();
            }
            this.title.setBounds(this.x + PADDING, this.y, this.width - PADDING * 2, HEADER_HEIGHT);
            this.title.render(renderer, mouseX, mouseY, delta);
        }

        if (this.border) {
            renderer.outline(this.x, this.y, right, bottom).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        }
    }
}
