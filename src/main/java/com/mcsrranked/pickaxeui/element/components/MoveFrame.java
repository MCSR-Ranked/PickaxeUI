package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.gui.screen.Screen;

import java.util.function.DoubleConsumer;

public class MoveFrame extends Component {

    private static final int HANDLE_SIZE = 5;
    private static final int HANDLE_REACH = 3;
    private static final int SNAP_DISTANCE = 5;

    private Runnable onGrab = () -> {};
    private MoveListener onMove = (x, y) -> {};
    private DoubleConsumer onResize;
    private boolean anchoredRight;
    private boolean anchoredBottom;
    private int margin;
    private boolean grabbed;
    private boolean resizing;
    private double grabX;
    private double grabY;
    private double grabWidth;
    private double grabHeight;

    public MoveFrame setOnGrab(Runnable onGrab) {
        this.onGrab = onGrab;
        return this;
    }

    public MoveFrame setOnMove(MoveListener onMove) {
        this.onMove = onMove;
        return this;
    }

    public MoveFrame setOnResize(DoubleConsumer onResize) {
        this.onResize = onResize;
        return this;
    }

    public MoveFrame setMargin(int margin) {
        this.margin = margin;
        return this;
    }

    public MoveFrame setAnchored(boolean right, boolean bottom) {
        this.anchoredRight = right;
        this.anchoredBottom = bottom;
        return this;
    }

    public boolean isGrabbed() {
        return this.grabbed;
    }

    public void moveBy(float amountX, float amountY) {
        this.moveTo(this.x + amountX, this.y + amountY);
    }

    private void moveTo(float newX, float newY) {
        this.onMove.move(clamp(newX, this.getParent().getWidth() - this.width), clamp(newY, this.getParent().getHeight() - this.height));
    }

    private static float clamp(float value, float max) {
        return Math.max(0, Math.min(max, value));
    }

    private float getHandleX() {
        return this.anchoredRight ? this.x : this.x + this.width;
    }

    private float getHandleY() {
        return this.anchoredBottom ? this.y : this.y + this.height;
    }

    private boolean isOverHandle(double mouseX, double mouseY) {
        return this.onResize != null && Math.abs(mouseX - this.getHandleX()) <= HANDLE_REACH + 1 && Math.abs(mouseY - this.getHandleY()) <= HANDLE_REACH + 1;
    }

    @Override
    public boolean contains(double mouseX, double mouseY) {
        return super.contains(mouseX, mouseY) || this.isOverHandle(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        this.grabbed = false;
        this.resizing = this.isOverHandle(mouseX, mouseY);
        this.grabX = mouseX - (this.resizing ? this.getHandleX() : this.x);
        this.grabY = mouseY - (this.resizing ? this.getHandleY() : this.y);
        this.grabWidth = this.width;
        this.grabHeight = this.height;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.grabbed) this.onGrab.run();
        this.grabbed = true;
        if (this.resizing) this.resize(mouseX - this.grabX, mouseY - this.grabY);
        else this.move((float) (mouseX - this.grabX), (float) (mouseY - this.grabY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean wasGrabbed = this.grabbed;
        this.grabbed = false;
        this.resizing = false;
        return wasGrabbed;
    }

    private void move(float newX, float newY) {
        if (!Screen.hasAltDown()) {
            newX = this.snap(newX, this.width, this.getParent().getWidth());
            newY = this.snap(newY, this.height, this.getParent().getHeight());
        }
        this.moveTo(newX, newY);
    }

    private float snap(float start, float length, float parentLength) {
        float nearest = start;
        float distance = SNAP_DISTANCE;
        for (float[] line : this.getSnapPoints(length, parentLength)) {
            for (float point : line) {
                if (Math.abs(start - point) > distance) continue;
                nearest = point;
                distance = Math.abs(start - point);
            }
        }
        return nearest;
    }

    private float[][] getSnapPoints(float length, float parentLength) {
        float middle = parentLength / 2;
        return new float[][]{{this.margin}, {middle - length / 2, middle, middle - length}, {parentLength - this.margin - length}};
    }

    private void resize(double handleX, double handleY) {
        double newWidth = this.anchoredRight ? this.x + this.width - handleX : handleX - this.x;
        double newHeight = this.anchoredBottom ? this.y + this.height - handleY : handleY - this.y;
        double factor = (newWidth * this.grabWidth + newHeight * this.grabHeight) / (this.grabWidth * this.grabWidth + this.grabHeight * this.grabHeight);
        this.onResize.accept(Math.max(0, factor));
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (this.grabbed && !this.resizing) this.renderGuides(renderer);
        float highlight = this.grabbed ? 1 : this.getHoverProgress();
        renderer.outline(this.x, this.y, this.x + this.width, this.y + this.height).color(Colors.withAlpha(Palette.WHITE, 0.4F + 0.6F * highlight)).draw();
        if (this.onResize == null) return;
        float handleX = renderer.snap(this.getHandleX() - HANDLE_SIZE / 2F);
        float handleY = renderer.snap(this.getHandleY() - HANDLE_SIZE / 2F);
        boolean overHandle = this.resizing || this.isHovered() && this.isOverHandle(mouseX, mouseY);
        renderer.fill(handleX, handleY, handleX + HANDLE_SIZE, handleY + HANDLE_SIZE, overHandle ? Palette.WHITE : Palette.SHINY_GREEN);
    }

    private void renderGuides(UIRenderer renderer) {
        float parentWidth = this.getParent().getWidth();
        float parentHeight = this.getParent().getHeight();
        float[] linesX = {this.margin, parentWidth / 2, parentWidth - this.margin};
        float[] linesY = {this.margin, parentHeight / 2, parentHeight - this.margin};
        float[][] pointsX = this.getSnapPoints(this.width, parentWidth);
        float[][] pointsY = this.getSnapPoints(this.height, parentHeight);
        for (int i = 0; i < 3; i++) {
            float lineX = renderer.snap(linesX[i]);
            float lineY = renderer.snap(linesY[i]);
            renderer.fill(lineX, 0, lineX + 1, parentHeight, getGuideColor(this.x, pointsX[i]));
            renderer.fill(0, lineY, parentWidth, lineY + 1, getGuideColor(this.y, pointsY[i]));
        }
    }

    private static int getGuideColor(float position, float[] snapPoints) {
        for (float point : snapPoints) {
            if (Math.abs(position - point) < 0.5F) return Palette.SHINY_GREEN;
        }
        return Colors.withAlpha(Palette.WHITE, 0.12F);
    }

    public interface MoveListener {

        void move(float x, float y);
    }
}
