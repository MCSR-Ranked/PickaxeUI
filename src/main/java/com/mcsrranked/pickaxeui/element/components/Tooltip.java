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
    private static final int ANCHOR_INSET = 4;

    private final Label label = new Label(new LiteralText("")).setOverflow(Label.Overflow.WRAP);
    private Text text = new LiteralText("");

    public Tooltip() {
        this.label.setText(() -> this.text);
    }

    public void place(UIRenderer renderer, Text text, Component target, double mouseX, double mouseY, int screenWidth, int screenHeight) {
        this.text = text;
        TextRenderer textRenderer = renderer.getTextRenderer();
        Component anchor = target.getTooltipAnchor();
        float anchorWidth = anchor == null ? 0 : anchor.getWidth() - ANCHOR_INSET * 2 - (anchor instanceof ScrollPanel && ((ScrollPanel) anchor).isScrollable() ? ScrollPanel.BAR_SPACE : 0);
        int textWidth = 0;
        int lineCount = 0;
        for (StringRenderable line : textRenderer.wrapLines(text, anchor == null ? 200 : (int) anchorWidth - PADDING * 2)) {
            textWidth = Math.max(textWidth, textRenderer.getWidth(line));
            lineCount++;
        }
        float boxWidth = anchor == null ? textWidth + PADDING * 2 : anchorWidth;
        float boxHeight = lineCount * Label.LINE_HEIGHT - 2 + PADDING * 2;

        double boxX;
        double boxY;
        Edge edge = target.getTooltipEdge();
        if (anchor != null) {
            double anchorTop = anchor.toScreenY(anchor.getY());
            boxX = anchor.toScreenX(anchor.getX()) + ANCHOR_INSET;
            boxY = anchorTop + anchor.getHeight() - boxHeight - ANCHOR_INSET;
            if (target.toScreenY(target.getY()) + target.getHeight() > boxY) boxY = anchorTop + ANCHOR_INSET;
        } else if (edge == null) {
            boxX = mouseX + 12;
            boxY = mouseY - 12;
            if (boxX + boxWidth > screenWidth) boxX = mouseX - 12 - boxWidth;
        } else {
            float targetX = (float) target.toScreenX(target.getX());
            float targetY = (float) target.toScreenY(target.getY());
            float targetRight = targetX + target.getWidth();
            float targetBottom = targetY + target.getHeight();
            switch (edge) {
                case TOP:
                    boxX = targetX;
                    boxY = targetY - GAP - boxHeight;
                    if (boxY < 0) boxY = targetBottom + GAP;
                    break;
                case BOTTOM:
                    boxX = targetX;
                    boxY = targetBottom + GAP;
                    if (boxY + boxHeight > screenHeight) boxY = targetY - GAP - boxHeight;
                    break;
                case LEFT:
                    boxX = targetX - GAP - boxWidth;
                    boxY = targetY;
                    if (boxX < 0) boxX = targetRight + GAP;
                    break;
                default:
                    boxX = targetRight + GAP;
                    boxY = targetY;
                    if (boxX + boxWidth > screenWidth) boxX = targetX - GAP - boxWidth;
                    break;
            }
        }

        boxX = Math.max(2, Math.min(boxX, screenWidth - boxWidth - 2));
        boxY = Math.max(2, Math.min(boxY, screenHeight - boxHeight - 2));
        this.setBounds(renderer.snap(boxX), renderer.snap(boxY), boxWidth, boxHeight);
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
