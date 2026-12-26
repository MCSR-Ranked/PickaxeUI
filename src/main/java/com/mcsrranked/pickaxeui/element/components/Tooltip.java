package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;

public class Tooltip extends Component {

    private static final int PADDING = 4;
    private static final int GAP = 3;
    private static final int INSET = 4;
    private static final int MAX_WIDTH = 200;

    private final Label label = new Label(new LiteralText("")).setOverflow(Label.Overflow.WRAP);
    private Text text = new LiteralText("");

    public Tooltip() {
        this.label.setText(() -> this.text);
    }

    public void place(UIRenderer renderer, Text text, Component hovered, double mouseX, double mouseY, int screenWidth, int screenHeight) {
        this.text = text;
        TextRenderer textRenderer = renderer.getTextRenderer();
        TooltipPosition position = findPosition(hovered);
        Component target = position == null || position.getTarget() == null ? hovered : position.getTarget();
        boolean inside = position != null && position.isInside();
        float targetWidth = target.getWidth() - (inside && target instanceof ScrollPanel && ((ScrollPanel) target).isScrollable() ? ScrollPanel.BAR_SPACE : 0);
        boolean fullWidth = position != null && position.isFullWidth();
        float maxWidth = inside ? targetWidth - INSET * 2 : fullWidth ? targetWidth : MAX_WIDTH + PADDING * 2;
        int textWidth = 0;
        int lineCount = 0;
        for (StringRenderable line : textRenderer.wrapLines(text, Math.max(1, (int) maxWidth - PADDING * 2))) {
            textWidth = Math.max(textWidth, textRenderer.getWidth(line));
            lineCount++;
        }
        float boxWidth = fullWidth ? maxWidth : textWidth + PADDING * 2;
        float boxHeight = lineCount * Label.LINE_HEIGHT - 2 + PADDING * 2;
        double targetX = target.toScreenX(target.getX());
        double targetY = target.toScreenY(target.getY());

        boolean avoidHovered = target != hovered;
        double boxX;
        double boxY;
        if (position == null) {
            boxX = mouseX + 12;
            boxY = mouseY - 12;
            if (boxX + boxWidth > screenWidth) boxX = mouseX - 12 - boxWidth;
        } else if (position.getSide() == null) {
            boxX = targetX + position.getCustomX();
            boxY = targetY + position.getCustomY();
        } else if (position.getSide().getDx() == 0) {
            double hoveredY = hovered.toScreenY(hovered.getY());
            boxX = align(position, targetX, targetWidth, boxWidth);
            boxY = attach(position, targetY, target.getHeight(), boxHeight, screenHeight, avoidHovered, hoveredY, hovered.getHeight());
        } else {
            double hoveredX = hovered.toScreenX(hovered.getX());
            boxX = attach(position, targetX, targetWidth, boxWidth, screenWidth, avoidHovered, hoveredX, hovered.getWidth());
            boxY = align(position, targetY, target.getHeight(), boxHeight);
        }

        boxX = Math.max(2, Math.min(boxX, screenWidth - boxWidth - 2));
        boxY = Math.max(2, Math.min(boxY, screenHeight - boxHeight - 2));
        this.setBounds(renderer.snap(boxX), renderer.snap(boxY), boxWidth, boxHeight);
    }

    private static TooltipPosition findPosition(Component hovered) {
        for (Component component = hovered; component != null; component = component.getParent()) {
            if (component.getTooltipPosition() != null) return component.getTooltipPosition();
        }
        return null;
    }

    private static double align(TooltipPosition position, double start, float length, float boxLength) {
        int inset = position.isInside() ? INSET : 0;
        switch (position.getAlign()) {
            case START:
                return start + inset;
            case END:
                return start + length - boxLength - inset;
            default:
                return start + (length - boxLength) / 2;
        }
    }

    private static double attach(TooltipPosition position, double start, float length, float boxLength, int screenLength, boolean avoidHovered, double hoveredStart, float hoveredLength) {
        boolean before = position.getSide() == Edge.TOP || position.getSide() == Edge.LEFT;
        double attached = attach(position.isInside(), before, start, length, boxLength);
        boolean flip = position.isInside()
                ? avoidHovered && attached < hoveredStart + hoveredLength && attached + boxLength > hoveredStart
                : attached < 0 || attached + boxLength > screenLength;
        return flip ? attach(position.isInside(), !before, start, length, boxLength) : attached;
    }

    private static double attach(boolean inside, boolean before, double start, float length, float boxLength) {
        if (inside) return before ? start + INSET : start + length - boxLength - INSET;
        return before ? start - GAP - boxLength : start + length + GAP;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        boolean blurred = renderer.blur(this.x, this.y, right, bottom);
        renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, blurred ? 0.75F : 0.9F));
        renderer.outline(this.x, this.y, right, bottom).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        this.label.setBounds(this.x + PADDING, this.y + PADDING, this.width - PADDING * 2, this.height - PADDING * 2);
        this.label.render(renderer, mouseX, mouseY, delta);
    }
}
