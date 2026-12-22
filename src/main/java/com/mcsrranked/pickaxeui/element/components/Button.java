package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Button extends Component {

    protected static final int BAR_SIZE = 2;

    private final Label label;
    private Edge anchor = Edge.BOTTOM;
    private Fill fill = Fill.DARK;
    private boolean restOutline = true;
    private BooleanSupplier selected;
    private Consumer<Button> onPress = button -> {};

    public Button(Text text) {
        this.label = new Label(text).setAlign(Label.Align.CENTER);
    }

    public Button setText(Supplier<Text> text) {
        this.label.setText(text);
        return this;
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

    public Button setSelected(BooleanSupplier selected) {
        this.selected = selected;
        return this;
    }

    public Button setOnPress(Consumer<Button> onPress) {
        this.onPress = onPress;
        return this;
    }

    public Edge getAnchor() {
        return this.anchor;
    }

    public Label getLabel() {
        return this.label;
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
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        this.onPress.accept(this);
        return true;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        int bar;
        if (this.selected == null && this.isActive()) {
            bar = Colors.lerp(Palette.SHINY_GREEN, Palette.WHITE, this.getHoverProgress());
        } else {
            bar = this.isSelected() ? Palette.SHINY_GREEN : this.getOffBarColor();
            if (!this.isActive()) bar = Colors.withAlpha(bar, 0.5F);
        }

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
        this.renderLabel(renderer, mouseX, mouseY, delta);
    }

    protected void renderFill(UIRenderer renderer) {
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
        Edge anchor = this.anchor;
        this.label.setActive(this.isActive());
        this.label.setBounds(this.x + 4 - anchor.getDx(), this.y - anchor.getDy(), this.width - 8 - this.getTextInsetRight(), this.height);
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
