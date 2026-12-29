package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import com.mcsrranked.pickaxeui.render.*;
import com.mcsrranked.pickaxeui.theme.Theme;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class Dropdown<T> extends Button {

    private static final int ROW_HEIGHT = 16;
    private static final int MAX_ROWS = 8;

    private final List<T> options;
    private final Supplier<T> value;
    private final Consumer<T> onSelect;
    private final OptionList list = new OptionList();
    private Function<T, Icon> icons;
    private Function<T, Text> groups;
    private Function<T, Text> formatter = option -> new LiteralText(String.valueOf(option));

    public Dropdown(List<T> options, Supplier<T> value, Consumer<T> onSelect) {
        super(new LiteralText(""));
        this.options = options;
        this.value = value;
        this.onSelect = onSelect;
        this.setAnchor(Edge.TOP);
        this.setText(() -> this.formatter.apply(this.value.get()));
        this.getLabel().setAlign(Label.Align.LEFT);
        this.setOnPress(button -> this.toggle());
        this.setSelected(this::isOpen);
    }

    public Dropdown<T> setFormatter(Function<T, Text> formatter) {
        this.formatter = formatter;
        return this;
    }

    public Dropdown<T> setIcons(Function<T, Icon> icons) {
        this.icons = icons;
        return this;
    }

    public Dropdown<T> setGroups(Function<T, Text> groups) {
        this.groups = groups;
        return this;
    }

    public Component getPopup() {
        return this.list;
    }

    public boolean isOpen() {
        return this.list.getParent() != null;
    }

    @Override
    protected float getTextInsetRight() {
        return 10;
    }

    private void toggle() {
        PickaxeUIScreen screen = PickaxeUIScreen.current();
        if (screen == null) return;
        if (this.isOpen()) {
            screen.closePopup(this.list);
            return;
        }

        this.list.clear();
        T current = this.value.get();
        Text group = null;
        int rows = 0;
        int currentRow = 0;
        for (T option : this.options) {
            Text optionGroup = this.groups == null ? null : this.groups.apply(option);
            if (optionGroup != null && !optionGroup.equals(group)) {
                this.list.add(new Label(optionGroup).setStyle(Label.Style.HEADER));
                rows++;
            }
            group = optionGroup;
            if (Objects.equals(option, current)) currentRow = rows;
            this.list.add(new OptionRow(option));
            rows++;
        }
        this.list.setScroll((currentRow - 3) * ROW_HEIGHT);
        float listHeight = Math.min(rows, MAX_ROWS) * ROW_HEIGHT + 2;
        float screenX = (float) this.toScreenX(this.x);
        float screenY = (float) this.toScreenY(this.y);
        float roomBelow = screen.height - screenY - this.height;
        boolean up = this.getAnchor() == Edge.BOTTOM
                ? screenY >= listHeight || screenY >= roomBelow
                : roomBelow < listHeight && screenY > roomBelow;
        listHeight = Math.min(listHeight, up ? screenY : roomBelow);
        this.list.setBounds(screenX, up ? screenY - listHeight : screenY + this.height, this.width, listHeight);
        this.list.layoutRows();
        screen.openPopup(this.list);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (this.icons != null) this.setIcon(this.icons.apply(this.value.get()));
        super.render(renderer, mouseX, mouseY, delta);
        boolean pointsUp = (this.getAnchor() == Edge.BOTTOM) != this.isOpen();
        float chevronX = this.x + this.width - 9 - this.getAnchor().getDx();
        float chevronY = (float) Math.floor(this.y + (this.height - 3) / 2) - this.getAnchor().getDy();
        int color = this.isActive() ? Palette.WHITE : Colors.withAlpha(Palette.SMOKE, 0.45F);
        for (int i = 0; i < 3; i++) {
            float rowY = chevronY + (pointsUp ? 2 - i : i);
            renderer.fill(chevronX + i, rowY, chevronX + 5 - i, rowY + 1, color);
        }
    }

    private class OptionList extends ScrollPanel {

        private OptionList() {
            this.setPadding(1);
        }

        private void layoutRows() {
            boolean fits = this.getChildren().size() * ROW_HEIGHT + 2 <= this.height;
            int index = 0;
            for (Component row : this.getChildren()) {
                int inset = row instanceof Label ? 4 : 0;
                row.setBounds(inset, index * ROW_HEIGHT, (fits ? this.width - 2 : this.getContentWidth()) - inset, ROW_HEIGHT);
                index++;
            }
        }

        @Override
        protected int getInset() {
            return 1;
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            float right = this.x + this.width;
            float bottom = this.y + this.height;
            boolean blurred = renderer.blur(this.x, this.y, right, bottom);
            renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, blurred ? 0.75F : 0.85F));
            renderer.outline(this.x, this.y, right, bottom).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        }
    }

    private class OptionRow extends Component {

        private final T option;
        private final Label label;

        private OptionRow(T option) {
            this.option = option;
            this.label = new Label(Dropdown.this.formatter.apply(option));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0) return false;
            playClickSound();
            Dropdown.this.onSelect.accept(this.option);
            PickaxeUIScreen screen = PickaxeUIScreen.current();
            if (screen != null) screen.closePopup(Dropdown.this.list);
            return true;
        }

        @Override
        public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            boolean selected = Objects.equals(this.option, Dropdown.this.value.get());
            float right = this.x + this.width;
            float bottom = this.y + this.height;
            int bar = Theme.getCurrent().getBarColor(this, Palette.SHINY_GREEN);
            if (selected) renderer.fill(this.x, this.y, this.x + 2, bottom, bar);

            float hover = this.getHoverProgress();
            if (hover > 0 || selected) {
                renderer.outline(this.x + (selected ? 2 : 0), this.y, right, bottom)
                        .gradient(Colors.withAlpha(Palette.WHITE, hover), Colors.withAlpha(Palette.SMOKE, hover))
                        .open(selected ? Edge.LEFT : null)
                        .fadeInto(bar, 4)
                        .draw();
            }

            Theme.getCurrent().renderOption(renderer, this, selected);
            float left = this.x + 6;
            Icon icon = Dropdown.this.icons == null ? null : Dropdown.this.icons.apply(this.option);
            if (icon != null) {
                icon.draw(renderer, left, renderer.snap(this.y + (this.height - icon.getHeight()) / 2), Palette.WHITE, Palette.DARK);
                left += icon.getWidth() + 4;
            }
            this.label.setBounds(left, this.y, this.x + this.width - 4 - left, this.height);
            this.label.setFade(selected ? 4 : 5, 3);
            this.label.render(renderer, mouseX, mouseY, delta);
        }
    }
}
