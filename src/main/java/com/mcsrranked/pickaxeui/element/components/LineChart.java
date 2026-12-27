package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public class LineChart<T> extends Component {

    private static final int LABEL_GAP = 4;
    private static final int LABEL_HEIGHT = 9;
    private static final int LINE_SPACING = 18;
    private static final int DOT_SIZE = 4;
    private static final int PADDING = 4;
    private static final double[] STEPS = {1, 2, 2.5, 5, 10};

    private final ToDoubleFunction<T> value;
    private final List<Zone> zones = new ArrayList<>();
    private List<T> points = new ArrayList<>();
    private double[] values = {};
    private ToIntFunction<T> pointColor = point -> Palette.SHINY_GREEN;
    private Function<T, Text> pointTooltip = point -> null;
    private Consumer<T> onPress;
    private Icon lastIcon;
    private T hoveredPoint;
    private float left;
    private float top;
    private float right;
    private float bottom;
    private double low;
    private double high;

    public LineChart(ToDoubleFunction<T> value) {
        this.value = value;
    }

    public LineChart<T> setPoints(List<T> points) {
        this.points = new ArrayList<>(points);
        this.values = points.stream().mapToDouble(this.value).toArray();
        this.hoveredPoint = null;
        return this;
    }

    public LineChart<T> setPointColor(ToIntFunction<T> pointColor) {
        this.pointColor = pointColor;
        return this;
    }

    public LineChart<T> setPointTooltip(Function<T, Text> pointTooltip) {
        this.pointTooltip = pointTooltip;
        return this;
    }

    public LineChart<T> setOnPress(Consumer<T> onPress) {
        this.onPress = onPress;
        return this;
    }

    public LineChart<T> setLastIcon(Icon lastIcon) {
        this.lastIcon = lastIcon;
        return this;
    }

    public LineChart<T> addZone(double from, double to, int color, Icon icon) {
        this.zones.add(new Zone(from, to, color, icon));
        return this;
    }

    @Override
    public Text getTooltip() {
        return this.hoveredPoint == null ? super.getTooltip() : this.pointTooltip.apply(this.hoveredPoint);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.onPress == null || this.hoveredPoint == null) return false;
        playClickSound();
        this.onPress.accept(this.hoveredPoint);
        return true;
    }

    static double chooseStep(double range, int maxSteps) {
        double rough = range / maxSteps;
        double magnitude = Math.pow(10, Math.floor(Math.log10(rough)));
        for (double step : STEPS) {
            boolean fraction = step * magnitude != Math.rint(step * magnitude) && magnitude >= 1;
            if (!fraction && step * magnitude >= rough - 1.0E-9) return step * magnitude;
        }
        return 10 * magnitude;
    }

    static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(Math.round(value * 100) / 100.0);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (this.points.size() < 2) {
            this.hoveredPoint = null;
            return;
        }
        double min = Arrays.stream(this.values).min().orElse(0);
        double max = Arrays.stream(this.values).max().orElse(0);
        int maxSteps = Math.max(1, (int) (this.height / LINE_SPACING));
        double step = chooseStep(max > min ? max - min : maxSteps, maxSteps);
        this.low = Math.floor(min / step) * step;
        this.high = Math.max(Math.ceil(max / step) * step, this.low + step);

        int lines = (int) Math.round((this.high - this.low) / step);
        int labelWidth = 0;
        for (int i = 0; i <= lines; i++) labelWidth = Math.max(labelWidth, renderer.getTextRenderer().getWidth(format(this.low + i * step)));
        float iconWidth = 0;
        for (Zone zone : this.zones) {
            if (this.isShown(zone) && zone.icon != null) iconWidth = Math.max(iconWidth, zone.icon.getWidth() + 2);
        }
        this.left = this.x + iconWidth + labelWidth + LABEL_GAP;
        this.top = this.y + PADDING;
        this.right = this.x + this.width;
        this.bottom = this.y + this.height - PADDING;

        this.renderZones(renderer);
        for (int i = 0; i <= lines; i++) {
            double line = this.low + i * step;
            float lineY = renderer.snap(this.getValueY(line));
            if (this.zones.stream().anyMatch(zone -> this.isShown(zone) && Math.abs(this.getValueY(zone.from) - lineY) < LABEL_HEIGHT)) continue;
            int labelColor = this.zones.stream().filter(zone -> line >= zone.from && line < zone.to).mapToInt(zone -> zone.color).findFirst().orElse(Palette.SMOKE);
            this.renderLine(renderer, line, lineY, labelColor, Colors.withAlpha(Palette.SMOKE, 0.2F));
        }
        this.renderPoints(renderer, mouseX);
    }

    private void renderZones(UIRenderer renderer) {
        for (Zone zone : this.zones) {
            if (zone.to <= this.low || zone.from >= this.high) continue;
            renderer.fill(this.left, this.getValueY(Math.min(zone.to, this.high)), this.right, this.getValueY(Math.max(zone.from, this.low)), Colors.withAlpha(zone.color, 0.07F));
        }
        float previousY = Float.MAX_VALUE;
        for (Zone zone : this.zones) {
            float lineY = renderer.snap(this.getValueY(zone.from));
            if (!this.isShown(zone) || Math.abs(previousY - lineY) < LABEL_HEIGHT) continue;
            previousY = lineY;
            this.renderLine(renderer, zone.from, lineY, zone.color, Colors.withAlpha(zone.color, 0.8F));
            if (zone.icon != null) zone.icon.draw(renderer, this.x, renderer.snap(lineY - zone.icon.getHeight() / 2), Palette.WHITE);
        }
    }

    private void renderLine(UIRenderer renderer, double value, float lineY, int labelColor, int lineColor) {
        String label = format(value);
        renderer.text(new LiteralText(label), this.left - LABEL_GAP - renderer.getTextRenderer().getWidth(label), lineY - 4, labelColor, Palette.DARK);
        renderer.fill(this.left, lineY, this.right, lineY + (float) (1 / renderer.getPixelScale()), lineColor);
    }

    private void renderPoints(UIRenderer renderer, int mouseX) {
        int hovered = this.isHovered() && mouseX >= this.left ? this.getNearestPoint(mouseX) : -1;
        this.hoveredPoint = hovered == -1 ? null : this.points.get(hovered);
        if (hovered != -1) {
            float hoveredX = renderer.snap(this.getPointX(hovered));
            renderer.fill(hoveredX, this.top, hoveredX + (float) (1 / renderer.getPixelScale()), this.bottom, Colors.withAlpha(Palette.WHITE, 0.6F));
        }
        int last = this.points.size() - 1;
        for (int i = 1; i <= last; i++) {
            renderer.line(this.getPointX(i - 1), this.getValueY(this.values[i - 1]), this.getPointX(i), this.getValueY(this.values[i]), 1, this.pointColor.applyAsInt(this.points.get(i)));
        }
        boolean narrow = this.getPointX(1) - this.getPointX(0) < DOT_SIZE * 2;
        float border = narrow ? 1 : (float) (Math.max(1, Math.floor(renderer.getPixelScale() / 2)) / renderer.getPixelScale());
        for (int i = 0; i <= last; i++) {
            this.renderDot(renderer, this.getPointX(i), this.getValueY(this.values[i]), DOT_SIZE, Palette.DARK);
        }
        for (int i = 0; i <= last; i++) {
            int color = i == 0 ? Palette.WHITE : this.pointColor.applyAsInt(this.points.get(i));
            this.renderDot(renderer, this.getPointX(i), this.getValueY(this.values[i]), DOT_SIZE - border * 2, color);
        }

        float lastX = this.getPointX(last);
        float lastY = this.getValueY(this.values[last]);
        if (this.lastIcon != null && hovered != last) {
            float iconX = renderer.snap(lastX - this.lastIcon.getWidth() / 2);
            float iconY = renderer.snap(lastY - this.lastIcon.getHeight() / 2);
            renderer.fill(iconX - 1, iconY - 1, iconX + this.lastIcon.getWidth() + 1, iconY + this.lastIcon.getHeight() + 1, Palette.DARK);
            this.lastIcon.draw(renderer, iconX, iconY, Palette.WHITE);
        }
        if (hovered == -1) return;
        float hoveredY = this.getValueY(this.values[hovered]);
        this.renderDot(renderer, this.getPointX(hovered), hoveredY, DOT_SIZE + 1, Palette.DARK);
        this.renderDot(renderer, this.getPointX(hovered), hoveredY, DOT_SIZE + 1 - border * 2, Palette.WHITE);
    }

    private void renderDot(UIRenderer renderer, float centerX, float centerY, float size, int color) {
        float inset = renderer.snap((DOT_SIZE - size) / 2 + 0.01);
        float left = renderer.snap(centerX - DOT_SIZE / 2F) + inset;
        float top = renderer.snap(centerY - DOT_SIZE / 2F) + inset;
        renderer.fill(left, top, left + size, top + size, color);
    }

    private boolean isShown(Zone zone) {
        return zone.from >= this.low && zone.from <= this.high;
    }

    private float getPointX(int index) {
        return this.left + PADDING + index * (this.right - this.left - PADDING * 2) / (this.points.size() - 1);
    }

    private float getValueY(double value) {
        return (float) (this.top + (this.high - value) / (this.high - this.low) * (this.bottom - this.top));
    }

    private int getNearestPoint(double mouseX) {
        double index = (mouseX + 0.5 - this.getPointX(0)) / (this.getPointX(1) - this.getPointX(0));
        return (int) Math.max(0, Math.min(this.points.size() - 1, Math.round(index)));
    }

    private static class Zone {

        private final double from;
        private final double to;
        private final int color;
        private final Icon icon;

        private Zone(double from, double to, int color, Icon icon) {
            this.from = from;
            this.to = to;
            this.color = color;
            this.icon = icon;
        }
    }
}
