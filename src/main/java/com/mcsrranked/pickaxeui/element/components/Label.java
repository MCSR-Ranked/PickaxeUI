package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.List;
import java.util.function.Supplier;

public class Label extends Component {

    public static final int LINE_HEIGHT = 10;

    private Supplier<Text> text;
    private Style style = Style.PRIMARY;
    private Align align = Align.LEFT;
    private Overflow overflow = Overflow.SCROLL;

    public Label(Text text) {
        this.text = () -> text;
    }

    public Label setText(Supplier<Text> text) {
        this.text = text;
        return this;
    }

    public Label setStyle(Style style) {
        this.style = style;
        return this;
    }

    public Label setAlign(Align align) {
        this.align = align;
        return this;
    }

    public Label setOverflow(Overflow overflow) {
        this.overflow = overflow;
        return this;
    }

    public int getTextWidth() {
        return MinecraftClient.getInstance().textRenderer.getWidth(this.text.get());
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        Text value = this.text.get();
        TextRenderer textRenderer = renderer.getTextRenderer();

        if (this.overflow == Overflow.WRAP) {
            List<StringRenderable> lines = textRenderer.wrapLines(value, (int) this.width);
            float lineY = renderer.snap(this.y + (this.height - (lines.size() * LINE_HEIGHT - 2)) / 2);
            for (StringRenderable line : lines) {
                this.draw(renderer, line, this.alignedX(renderer, textRenderer.getWidth(line)), lineY);
                lineY += LINE_HEIGHT;
            }
            return;
        }

        int textWidth = textRenderer.getWidth(value);
        float textY = renderer.snap(this.y + (this.height - 8) / 2);

        if (textWidth <= this.width) {
            this.draw(renderer, value, this.alignedX(renderer, textWidth), textY);
            return;
        }

        switch (this.overflow) {
            case ELLIPSIS:
                int available = (int) this.width - textRenderer.getWidth("...");
                StringRenderable trimmed = textRenderer.trimToWidth(value, Math.max(0, available));
                this.draw(renderer, StringRenderable.concat(trimmed, StringRenderable.plain("...")), this.x, textY);
                break;
            case CLIP:
                renderer.pushClip(this.x, this.y, this.width, this.height);
                this.draw(renderer, value, this.x, textY);
                renderer.popClip();
                break;
            case SCROLL:
                double scale = renderer.getPixelScale();
                double offset = Math.round((textWidth - this.width) * scrollProgress() * scale) / scale;
                renderer.pushClip(this.x, this.y, this.width, this.height);
                this.draw(renderer, value, (float) (this.x - offset), textY);
                renderer.popClip();
                break;
        }
    }

    private float alignedX(UIRenderer renderer, int textWidth) {
        if (this.align == Align.CENTER) return renderer.snap(this.x + (this.width - textWidth) / 2);
        if (this.align == Align.RIGHT) return this.x + this.width - textWidth;
        return this.x;
    }

    private void draw(UIRenderer renderer, StringRenderable value, float x, float y) {
        if (this.isActive()) {
            renderer.text(value, x, y, this.style.color, Palette.DARK);
        } else {
            renderer.text(value, x, y, Colors.withAlpha(Palette.SMOKE, 0.45F));
        }
    }

    private static double scrollProgress() {
        long duration = 8000;
        double progress = (double) (Util.getMeasuringTimeMs() % duration) / duration;
        double bounce = progress < 0.5 ? progress * 2 : (1 - progress) * 2;
        double paused = Math.max(0, Math.min(1, bounce * 1.4 - 0.2));
        return paused * paused * (3 - 2 * paused);
    }

    public enum Style {
        PRIMARY(Palette.WHITE),
        SECONDARY(Palette.SMOKE),
        HEADER(Palette.YELLOW);

        private final int color;

        Style(int color) {
            this.color = color;
        }
    }

    public enum Align {
        LEFT,
        CENTER,
        RIGHT
    }

    public enum Overflow {
        CLIP,
        ELLIPSIS,
        SCROLL,
        WRAP
    }
}
