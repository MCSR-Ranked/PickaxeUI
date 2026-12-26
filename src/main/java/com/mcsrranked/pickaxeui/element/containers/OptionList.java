package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Header;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.Toggle;
import com.mcsrranked.pickaxeui.render.AnimatedValue;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class OptionList extends ScrollPanel {

    private static final int INDENT = 10;
    private static final int CONTROL_HEIGHT = 20;

    private final List<Category> categories = new ArrayList<>();
    private final Label noResults = new Label(new LiteralText("No results")).setStyle(Label.Style.SECONDARY).setAlign(Label.Align.CENTER);
    private Category unnamed;
    private Category shown;
    private String search = "";

    public OptionList() {
        this.setPadding(0);
        this.add(this.noResults);
    }

    public Category addCategory(Text name) {
        Category category = new Category(name);
        this.categories.add(category);
        return category;
    }

    public Option addOption(Text name) {
        return this.getUnnamed().addOption(name);
    }

    public Option addOption(Text name, Component control) {
        return this.getUnnamed().addOption(name, control);
    }

    public Option addOption(Text name, Runnable onPress) {
        return this.getUnnamed().addOption(name, onPress);
    }

    private Category getUnnamed() {
        if (this.unnamed == null) this.unnamed = this.addCategory(null);
        return this.unnamed;
    }

    public OptionList setNoResults(Supplier<Text> text) {
        this.noResults.setText(text);
        return this;
    }

    public void show(Category category) {
        this.shown = category;
        this.refresh();
    }

    public void search(String text) {
        this.search = text.trim().toLowerCase(Locale.ROOT);
        this.refresh();
    }

    @Override
    public void clear() {
        super.clear();
        this.categories.clear();
        this.unnamed = null;
        this.shown = null;
        this.add(this.noResults);
    }

    private void refresh() {
        for (Category category : this.categories) {
            for (Option option : category.options) {
                option.listed = this.isListed(category, option);
            }
        }
        this.layoutRows();
        this.setScroll(0);
    }

    private boolean isListed(Category category, Option option) {
        if (this.search.isEmpty()) return this.shown == null || this.shown == category;
        return category.header != null && this.matches(category.header.getLabel().getText())
                || this.matches(option.name.getText())
                || option.description != null && this.matches(option.description.getText())
                || this.matches(option.getTooltip());
    }

    private boolean matches(Text text) {
        return text != null && text.getString().toLowerCase(Locale.ROOT).contains(this.search);
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutRows();
    }

    private void layoutRows() {
        this.layoutRows(this.width - this.getPadding() * 2);
        if (this.isScrollable()) this.layoutRows(this.getContentWidth());
    }

    private void layoutRows(float rowWidth) {
        float rowY = 4;
        boolean showHeaders = this.shown == null || !this.search.isEmpty();
        boolean empty = true;
        for (Category category : this.categories) {
            boolean visible = category.options.stream().anyMatch(Component::isVisible);
            boolean showHeader = visible && showHeaders;
            if (category.header != null) {
                category.header.setVisible(showHeader);
                category.header.setBounds(0, rowY, rowWidth, 16);
                if (showHeader) rowY += 16;
            }
            for (Option option : category.options) {
                if (!option.isVisible()) continue;
                option.setBounds(0, rowY, rowWidth, option.getRowHeight(rowWidth));
                rowY += option.getHeight();
                empty = false;
            }
        }
        this.noResults.setVisible(empty && !this.search.isEmpty());
        this.noResults.setBounds(0, 4, rowWidth, 24);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.layoutRows();
        super.render(renderer, mouseX, mouseY, delta);
    }

    public class Category {

        private final Header header;
        private final List<Option> options = new ArrayList<>();
        BooleanSupplier available = () -> true;

        private Category(Text name) {
            this.header = name == null ? null : OptionList.this.add(new Header(name));
        }

        public Option addOption(Text name) {
            return this.addOption(name, null, null);
        }

        public Option addOption(Text name, Component control) {
            return this.addOption(name, control, null);
        }

        public Option addOption(Text name, Runnable onPress) {
            return this.addOption(name, null, onPress);
        }

        private Option addOption(Text name, Component control, Runnable onPress) {
            Option option = OptionList.this.add(new Option(this, name, control, onPress));
            this.options.add(option);
            option.listed = OptionList.this.isListed(this, option);
            return option;
        }
    }

    public static class Option extends Container {

        private final Category category;
        private final Label name;
        private final Component control;
        private final Runnable onPress;
        private final AnimatedValue highlight = new AnimatedValue(0);
        private Label description;
        private int controlWidth;
        private boolean stacked;
        private boolean listed = true;

        private Option(Category category, Text name, Component control, Runnable onPress) {
            this.category = category;
            this.name = new Label(name);
            this.control = control == null ? null : this.add(control);
            this.onPress = onPress;
            this.controlWidth = control == null ? 0 : control instanceof Toggle ? 40 : 80;
        }

        public Option setName(Supplier<Text> name) {
            this.name.setText(name);
            return this;
        }

        public Option setDescription(Supplier<Text> description) {
            this.description = description == null ? null : new Label(new LiteralText("")).setText(description).setStyle(Label.Style.SECONDARY).setOverflow(Label.Overflow.WRAP);
            return this;
        }

        public Option setControlWidth(int controlWidth) {
            this.controlWidth = controlWidth;
            return this;
        }

        public Option setStacked(boolean stacked) {
            this.stacked = stacked;
            return this;
        }

        @Override
        public Option setVisible(boolean visible) {
            super.setVisible(visible);
            return this;
        }

        @Override
        public Option setActive(boolean active) {
            super.setActive(active);
            if (this.control != null) this.control.setActive(active);
            return this;
        }

        @Override
        public Option setTooltip(Supplier<Text> tooltip) {
            super.setTooltip(tooltip);
            return this;
        }

        @Override
        public Option setTooltipEdge(Edge tooltipEdge) {
            super.setTooltipEdge(tooltipEdge);
            return this;
        }

        @Override
        public boolean isVisible() {
            return this.listed && this.category.available.getAsBoolean() && super.isVisible();
        }

        private float getTextWidth(float rowWidth) {
            return rowWidth - INDENT * 2 - (this.stacked ? 0 : this.controlWidth);
        }

        private int getDescriptionHeight(float rowWidth) {
            return this.description == null ? 0 : this.description.getLineCount(this.getTextWidth(rowWidth)) * Label.LINE_HEIGHT;
        }

        private float getRowHeight(float rowWidth) {
            return (this.stacked ? 18 + CONTROL_HEIGHT + 4 : 24) + this.getDescriptionHeight(rowWidth);
        }

        @Override
        public void setBounds(float x, float y, float width, float height) {
            super.setBounds(x, y, width, height);
            if (this.control == null) return;
            if (this.stacked) {
                this.control.setBounds(INDENT, height - CONTROL_HEIGHT - 4, width - INDENT - 2, CONTROL_HEIGHT);
            } else {
                this.control.setBounds(width - this.controlWidth - 2, 2, this.controlWidth, CONTROL_HEIGHT);
            }
        }

        @Override
        public void updateHover(Component hovered) {
            super.updateHover(hovered);
            this.highlight.animateTo(this.isActive() && this.isSelfOrParentOf(hovered) ? 1 : 0, 50);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0 || this.onPress == null) return false;
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            this.onPress.run();
            return true;
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            float right = this.x + this.width;
            float bottom = this.y + this.height;
            float hover = this.highlight.get();
            if (hover > 0 && this.onPress == null) {
                renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.WHITE, 0.1F * hover));
            } else if (hover > 0) {
                renderer.outline(this.x, this.y, right, bottom).gradient(Colors.withAlpha(Palette.WHITE, hover), Colors.withAlpha(Palette.SMOKE, hover)).draw();
            }

            float textWidth = this.getTextWidth(this.width);
            this.name.setActive(this.isActive());
            this.name.setBounds(this.x + INDENT, this.y, textWidth, this.stacked ? 18 : 24);
            this.name.render(renderer, mouseX, mouseY, delta);
            if (this.description != null) {
                this.description.setActive(this.isActive());
                this.description.setBounds(this.x + INDENT, this.y + (this.stacked ? 15 : 18), textWidth, this.getDescriptionHeight(this.width));
                this.description.render(renderer, mouseX, mouseY, delta);
            }
        }
    }
}
