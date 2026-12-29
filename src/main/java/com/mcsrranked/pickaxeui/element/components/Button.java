package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.*;
import com.mcsrranked.pickaxeui.theme.Theme;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.function.*;

public class Button extends Component {

    protected static final int BAR_SIZE = 2;
    private static final int ICON_GAP = 4;
    private static final int MESSAGE_MS = 1500;

    private final Label label;
    private Icon icon;
    private Component content;
    private int contentInset;
    private boolean iconAfterText;
    private Edge anchor = Edge.BOTTOM;
    private Fill fill = Fill.DARK;
    private boolean restOutline = true;
    private boolean blur;
    private int barColor = Palette.SHINY_GREEN;
    private BooleanSupplier selected;
    private Consumer<Button> onPress = button -> {};
    private Label message;
    private long messageEnd;

    public Button(Text text) {
        this.label = new Label(text).setAlign(Label.Align.CENTER);
    }

    public Button setText(Supplier<Text> text) {
        this.label.setText(text);
        return this;
    }

    public Button setIcon(Icon icon) {
        this.icon = icon;
        this.updateFade();
        return this;
    }

    public Button setContent(Component content, int inset) {
        this.content = content;
        this.contentInset = inset;
        return this;
    }

    public Button setIconAfterText(boolean iconAfterText) {
        this.iconAfterText = iconAfterText;
        this.updateFade();
        return this;
    }

    private void updateFade() {
        this.label.setFade(this.icon == null || this.iconAfterText ? 3 : 1, this.icon != null && this.iconAfterText ? 1 : 3);
    }

    public Button setAnchor(Edge anchor) {
        this.anchor = anchor;
        return this;
    }

    public Button setFill(Fill fill) {
        this.fill = fill;
        return this;
    }

    public Button setRestOutline(boolean restOutline) {
        this.restOutline = restOutline;
        return this;
    }

    public Button setBlur(boolean blur) {
        this.blur = blur;
        return this;
    }

    public Button setBarColor(int barColor) {
        this.barColor = barColor;
        return this;
    }

    public Button setSelected(BooleanSupplier selected) {
        this.selected = selected;
        return this;
    }

    public Button setOnPress(Consumer<Button> onPress) {
        this.onPress = onPress;
        return this;
    }

    public void showMessage(Text message) {
        this.message = new Label(Colors.text(message.shallowCopy(), Palette.YELLOW)).setAlign(Label.Align.CENTER);
        this.messageEnd = Util.getMeasuringTimeMs() + MESSAGE_MS;
    }

    public boolean isShowingMessage() {
        return this.message != null && Util.getMeasuringTimeMs() < this.messageEnd;
    }

    public Edge getAnchor() {
        return this.anchor;
    }

    public Label getLabel() {
        return this.label;
    }

    public float getContentWidth() {
        int textWidth = this.label.getTextWidth();
        if (this.icon == null) return textWidth;
        return this.icon.getWidth() + (textWidth == 0 ? 0 : ICON_GAP + textWidth);
    }

    protected float getTextInsetRight() {
        return 0;
    }

    protected int getOffBarColor() {
        return Colors.withAlpha(Palette.SMOKE, 0.5F);
    }

    public boolean isSelected() {
        return this.selected != null && this.selected.getAsBoolean();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        playClickSound();
        this.onPress.accept(this);
        return true;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        int bar;
        if (this.selected == null && this.isActive()) {
            bar = Colors.lerp(this.barColor, Palette.WHITE, this.getHoverProgress());
        } else {
            bar = this.isSelected() ? Palette.SHINY_GREEN : this.getOffBarColor();
            if (!this.isActive()) bar = Colors.withAlpha(bar, 0.5F);
        }

        bar = Theme.getCurrent().getBarColor(this, bar);
        this.renderFill(renderer);
        this.renderOutline(renderer, this.getOutlineAlpha(), bar, bar);
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        switch (this.anchor) {
            case TOP:
                renderer.fill(this.x, this.y, right, this.y + BAR_SIZE, bar);
                break;
            case BOTTOM:
                renderer.fill(this.x, bottom - BAR_SIZE, right, bottom, bar);
                break;
            case LEFT:
                renderer.fill(this.x, this.y, this.x + BAR_SIZE, bottom, bar);
                break;
            case RIGHT:
                renderer.fill(right - BAR_SIZE, this.y, right, bottom, bar);
                break;
        }
        if (this.isShowingMessage()) {
            this.message.setBounds(this.x + 4 - this.anchor.getDx(), this.y - this.anchor.getDy(), this.width - 8, this.height);
            this.message.render(renderer, mouseX, mouseY, delta);
        } else if (this.content == null) {
            this.renderLabel(renderer, mouseX, mouseY, delta);
        } else {
            this.content.setBounds(this.x + this.contentInset - this.anchor.getDx(), this.y - this.anchor.getDy(), this.width - this.contentInset * 2, this.height);
            this.content.render(renderer, mouseX, mouseY, delta);
            if (!this.isActive()) {
                RenderSystem.disableDepthTest();
                renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, 0.5F));
                RenderSystem.enableDepthTest();
            }
        }
        Theme.getCurrent().renderBar(renderer, this, this.anchor);
    }

    protected void renderFill(UIRenderer renderer) {
        if (this.blur) renderer.blur(this.x, this.y, this.x + this.width, this.y + this.height);
        if (this.fill == Fill.NONE) return;
        float alpha = this.isActive() ? this.fill.alpha : this.fill.alpha / 2;
        renderer.fill(this.x, this.y, this.x + this.width, this.y + this.height, Colors.withAlpha(this.fill.color, alpha));
    }

    protected float getOutlineAlpha() {
        float rest = this.restOutline ? 0.15F : 0;
        return this.isActive() ? rest + (1 - rest) * this.getHoverProgress() : rest / 2;
    }

    protected void renderOutline(UIRenderer renderer, float alpha, int barStart, int barEnd) {
        Edge anchor = this.anchor;
        float left = this.x + (anchor == Edge.LEFT ? BAR_SIZE : 0);
        float top = this.y + (anchor == Edge.TOP ? BAR_SIZE : 0);
        float right = this.x + this.width - (anchor == Edge.RIGHT ? BAR_SIZE : 0);
        float bottom = this.y + this.height - (anchor == Edge.BOTTOM ? BAR_SIZE : 0);
        renderer.outline(left, top, right, bottom)
                .gradient(Colors.withAlpha(Palette.WHITE, alpha), Colors.withAlpha(Palette.SMOKE, alpha))
                .open(anchor)
                .fadeInto(barStart, barEnd, 4)
                .draw();
    }

    protected void renderLabel(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float left = this.x + 4 - this.anchor.getDx();
        float top = this.y - this.anchor.getDy();
        float available = this.width - 8 - this.getTextInsetRight();
        if (this.icon != null) {
            boolean iconOnly = this.label.getTextWidth() == 0;
            float contentWidth = iconOnly ? this.icon.getWidth() : Math.min(available, this.getContentWidth());
            if (this.label.getAlign() == Label.Align.CENTER) left = renderer.snap(left + (available - contentWidth) / 2);
            float iconX = this.iconAfterText ? left + contentWidth - this.icon.getWidth() : left;
            float iconY = renderer.snap(top + (this.height - this.icon.getHeight()) / 2);
            if (this.isActive()) {
                this.icon.draw(renderer, iconX, iconY, Palette.WHITE, Palette.DARK);
            } else {
                this.icon.draw(renderer, iconX, iconY, Colors.withAlpha(Palette.SMOKE, 0.45F));
            }
            if (!this.iconAfterText) left += this.icon.getWidth() + ICON_GAP;
            available = contentWidth - this.icon.getWidth() - ICON_GAP;
        }
        if (available <= 0) return;
        this.label.setActive(this.isActive());
        this.label.setBounds(left, top, available, this.height);
        this.label.render(renderer, mouseX, mouseY, delta);
    }

    public enum Fill {
        DARK(Palette.DARK, 0.6F),
        RAISED(0xFF2E2E2E, 0.7F),
        NONE(0, 0);

        private final int color;
        private final float alpha;

        Fill(int color, float alpha) {
            this.color = color;
            this.alpha = alpha;
        }
    }
}
