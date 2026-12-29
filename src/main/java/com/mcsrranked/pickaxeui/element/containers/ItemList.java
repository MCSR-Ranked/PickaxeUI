package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.LoadingIndicator;
import com.mcsrranked.pickaxeui.element.components.TooltipPosition;
import com.mcsrranked.pickaxeui.render.AnimatedValue;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ItemList<T> extends ScrollPanel {

    private static final int BAR_SIZE = 2;
    private static final int INDENT = 6;

    private final Function<T, ? extends Component> createRow;
    private final List<Entry> entries = new ArrayList<>();
    private final StatusMessage message = this.add(new StatusMessage()).setText(this::getMessage);
    private final LoadingIndicator indicator = this.add(new LoadingIndicator());
    private int rowHeight = 20;
    private Predicate<T> filter = item -> true;
    private Consumer<T> onSelect;
    private Consumer<T> onOpen;
    private Consumer<T> onPress;
    private Predicate<T> pressable = item -> true;
    private boolean outlined;
    private boolean highlightRows;
    private DragGroup<T> dragGroup;
    private Predicate<T> marked = item -> false;
    private Entry selected;
    private long clickedAt;
    private boolean loading;
    private Text failure;
    private Supplier<Text> noResults = () -> new LiteralText("No results");
    private Supplier<Text> emptyText = () -> this.noResults.get();
    private Supplier<Text> retryText = () -> new LiteralText("Retry");

    public ItemList(Function<T, ? extends Component> createRow) {
        this.createRow = createRow;
        this.setPadding(0);
    }

    public static <T> ItemList<T> ofText(Function<T, Text> text) {
        return new ItemList<>(item -> new Label(text.apply(item)));
    }

    public ItemList<T> setRowHeight(int rowHeight) {
        this.rowHeight = rowHeight;
        this.layoutRows();
        return this;
    }

    public ItemList<T> setOnSelect(Consumer<T> onSelect) {
        this.onSelect = onSelect;
        return this;
    }

    public ItemList<T> setOnOpen(Consumer<T> onOpen) {
        this.onOpen = onOpen;
        return this;
    }

    public ItemList<T> setOnPress(Consumer<T> onPress) {
        this.onPress = onPress;
        return this;
    }

    public ItemList<T> setPressable(Predicate<T> pressable) {
        this.pressable = pressable;
        return this;
    }

    public ItemList<T> setOutlined(boolean outlined) {
        this.outlined = outlined;
        return this;
    }

    public ItemList<T> setHighlightRows(boolean highlightRows) {
        this.highlightRows = highlightRows;
        return this;
    }

    public ItemList<T> setDragGroup(DragGroup<T> dragGroup) {
        this.dragGroup = dragGroup;
        return this;
    }

    public ItemList<T> setMarked(Predicate<T> marked) {
        this.marked = marked;
        return this;
    }

    public ItemList<T> setLoadingText(Supplier<Text> loadingText) {
        this.indicator.setText(loadingText);
        return this;
    }

    public ItemList<T> setEmptyText(Supplier<Text> emptyText) {
        this.emptyText = emptyText;
        return this;
    }

    public ItemList<T> setNoResults(Supplier<Text> noResults) {
        this.noResults = noResults;
        return this;
    }

    public ItemList<T> setRetryText(Supplier<Text> retryText) {
        this.retryText = retryText;
        return this;
    }

    public List<T> getItems() {
        return this.entries.stream().map(entry -> entry.item).collect(Collectors.toList());
    }

    public void setItems(Collection<? extends T> items) {
        List<Entry> previous = new ArrayList<>(this.entries);
        Entry previousSelected = this.selected;
        previous.forEach(this::remove);
        this.entries.clear();
        this.selected = null;
        this.loading = false;
        this.clearFailure();
        for (T item : items) {
            int index = this.entries.size();
            Entry entry = this.createEntry(item, index < previous.size() ? previous.get(index).highlight.get() : 0);
            if (this.selected == null && previousSelected != null && entry.isVisible() && Objects.equals(item, previousSelected.item)) this.selected = entry;
        }
        this.layoutRows();
        if (previousSelected != null && this.selected == null) this.notifySelected();
    }

    public void addItem(T item) {
        this.clearFailure();
        this.createEntry(item, 0);
        this.layoutRows();
    }

    public void removeItem(T item) {
        Entry entry = this.find(item);
        if (entry == null) return;
        this.entries.remove(entry);
        this.remove(entry);
        this.layoutRows();
        if (entry == this.selected) this.select(null);
    }

    public ItemList<T> setLoading(boolean loading) {
        if (loading) this.setItems(new ArrayList<>());
        this.loading = loading;
        this.layoutRows();
        return this;
    }

    public ItemList<T> setFailed(Text message, Runnable onRetry) {
        this.setItems(new ArrayList<>());
        this.failure = message;
        if (onRetry != null) this.message.setButton(() -> this.retryText.get(), onRetry);
        this.layoutRows();
        return this;
    }

    public ItemList<T> setFilter(Predicate<T> filter) {
        this.filter = filter;
        this.entries.forEach(entry -> entry.setVisible(filter.test(entry.item)));
        this.layoutRows();
        this.setScroll(0);
        if (this.selected != null && !this.selected.isVisible()) this.select(null);
        return this;
    }

    public T getSelected() {
        return this.selected == null ? null : this.selected.item;
    }

    public void setSelected(T item) {
        Entry entry = this.find(item);
        this.selected = entry != null && entry.isVisible() ? entry : null;
        this.clickedAt = 0;
    }

    public void scrollToItem(T item) {
        Entry entry = this.find(item);
        if (entry != null && entry.isVisible()) this.scrollTo(entry);
    }

    private void clearFailure() {
        this.failure = null;
        this.message.removeButton();
    }

    private Entry createEntry(T item, float highlight) {
        Entry entry = this.add(new Entry(item, highlight));
        this.entries.add(entry);
        return entry;
    }

    private Entry find(T item) {
        for (Entry entry : this.entries) {
            if (Objects.equals(entry.item, item)) return entry;
        }
        return null;
    }

    private boolean isSelectable() {
        return this.onSelect != null || this.onOpen != null;
    }

    private void select(Entry entry) {
        this.selected = entry;
        this.clickedAt = 0;
        this.notifySelected();
    }

    private void notifySelected() {
        if (this.onSelect != null) this.onSelect.accept(this.getSelected());
    }

    private void layoutRows() {
        this.layoutRows(this.width - this.getPadding() * 2);
        if (this.isScrollable()) this.layoutRows(this.getContentWidth());
    }

    private void layoutRows(float rowWidth) {
        float rowY = 0;
        for (Entry entry : this.entries) {
            if (!entry.isVisible()) continue;
            entry.setBounds(0, rowY, rowWidth, this.rowHeight);
            rowY += this.rowHeight;
        }

        boolean waiting = this.loading && this.entries.isEmpty();
        float messageWidth = this.width - (this.getPadding() + INDENT) * 2;
        float messageHeight = Math.max(0, this.height - this.getHeaderHeight() - this.getPadding() * 2);
        this.message.setVisible(rowY == 0 && !waiting);
        this.message.setBounds(INDENT, 0, messageWidth, messageHeight);
        this.indicator.setVisible(waiting);
        this.indicator.setBounds(INDENT, 0, messageWidth, messageHeight);
    }

    private Text getMessage() {
        if (this.failure != null) return this.failure;
        if (!this.entries.isEmpty()) return this.noResults.get();
        return this.emptyText.get();
    }

    @Override
    public void clear() {
        this.setItems(new ArrayList<>());
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutRows();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.dragGroup != null) this.dragGroup.tick();
    }

    @Override
    public boolean isFocusable() {
        return this.isSelectable();
    }

    @Override
    public boolean releasesFocusOnEscape() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int page = Math.max(1, (int) (this.message.getHeight() / this.rowHeight));
        switch (keyCode) {
            case GLFW.GLFW_KEY_UP:
                return this.moveSelection(-1);
            case GLFW.GLFW_KEY_DOWN:
                return this.moveSelection(1);
            case GLFW.GLFW_KEY_PAGE_UP:
                return this.moveSelection(-page);
            case GLFW.GLFW_KEY_PAGE_DOWN:
                return this.moveSelection(page);
            case GLFW.GLFW_KEY_HOME:
                return this.moveSelection(-this.entries.size());
            case GLFW.GLFW_KEY_END:
                return this.moveSelection(this.entries.size());
            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_KP_ENTER:
                if (this.selected == null || this.onOpen == null) return false;
                this.onOpen.accept(this.selected.item);
                return true;
            default:
                return false;
        }
    }

    private boolean moveSelection(int amount) {
        List<Entry> shown = this.entries.stream().filter(Component::isVisible).collect(Collectors.toList());
        if (shown.isEmpty()) return false;
        int start = this.selected == null ? (amount > 0 ? -1 : shown.size()) : shown.indexOf(this.selected);
        Entry next = shown.get(Math.max(0, Math.min(shown.size() - 1, start + amount)));
        if (next != this.selected) this.select(next);
        this.reveal(next);
        return true;
    }

    private class Entry extends Container {

        private final T item;
        private final Component row;
        private final AnimatedValue highlight;

        private Entry(T item, float highlight) {
            this.item = item;
            this.row = this.add(ItemList.this.createRow.apply(item));
            this.highlight = new AnimatedValue(highlight);
            this.setVisible(ItemList.this.filter.test(item));
        }

        private boolean isPressable() {
            return ItemList.this.onPress != null && ItemList.this.pressable.test(this.item);
        }

        private boolean isClickable() {
            return ItemList.this.isSelectable() || this.isPressable() || ItemList.this.dragGroup != null && ItemList.this.dragGroup.canDrag(this.item);
        }

        @Override
        public boolean isActive() {
            return ItemList.this.isActive();
        }

        @Override
        public Text getTooltip() {
            return this.row.getTooltip();
        }

        @Override
        public TooltipPosition getTooltipPosition() {
            return this.row.getTooltipPosition();
        }

        @Override
        public void setBounds(float x, float y, float width, float height) {
            super.setBounds(x, y, width, height);
            this.row.setBounds(INDENT, 0, width - INDENT * 2, height);
        }

        @Override
        public void updateHover(Component hovered) {
            super.updateHover(hovered);
            this.highlight.animateTo((this.isClickable() || ItemList.this.outlined || ItemList.this.highlightRows) && this.isActive() && this.isSelfOrParentOf(hovered) ? 1 : 0, 50);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            ItemList<T> list = ItemList.this;
            if (button == 0 && list.dragGroup != null) {
                list.dragGroup.press(this.item, this.toScreenX(mouseX), this.toScreenY(mouseY));
                return true;
            }
            if (button != 0 || !this.isClickable()) return false;
            long now = Util.getMeasuringTimeMs();
            boolean wasSelected = list.selected == this;
            boolean opens = wasSelected && list.onOpen != null && now - list.clickedAt <= 500;
            boolean presses = this.isPressable();
            if (!wasSelected || opens || presses) {
                playClickSound();
            }

            if (list.isSelectable() && !wasSelected) list.select(this);
            list.clickedAt = opens ? 0 : now;
            if (presses) list.onPress.accept(this.item);
            if (opens) list.onOpen.accept(this.item);
            return true;
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
            if (ItemList.this.dragGroup == null) return false;
            ItemList.this.dragGroup.drag(this.toScreenX(mouseX), this.toScreenY(mouseY));
            return true;
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (ItemList.this.dragGroup == null || !ItemList.this.dragGroup.release()) return false;
            playClickSound();
            return true;
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            boolean outlined = ItemList.this.outlined;
            int inset = outlined ? 1 : 0;
            float left = this.x + inset * 2;
            float top = this.y + inset;
            float right = this.x + this.width - inset * 2;
            float bottom = this.y + this.height - inset;
            float hover = this.highlight.get();
            boolean dragSelected = ItemList.this.dragGroup != null && ItemList.this.dragGroup.isSelected(this.item);
            boolean selected = ItemList.this.selected == this || dragSelected || ItemList.this.marked.test(this.item);
            if (selected) {
                renderer.fill(left, top, right, bottom, Colors.withAlpha(Palette.WHITE, 0.27F));
                renderer.fill(left, top, left + BAR_SIZE, bottom, Palette.SHINY_GREEN);
                left += BAR_SIZE;
            } else if (outlined || ItemList.this.highlightRows) {
                renderer.fill(left, top, right, bottom, Colors.withAlpha(Palette.WHITE, 0.1F * hover));
            }
            float rest = selected || outlined ? 0.15F : 0;
            float outline = outlined || this.isClickable() ? rest + (1 - rest) * hover : rest;
            if (outline > 0) {
                renderer.outline(left, top, right, bottom)
                        .gradient(Colors.withAlpha(Palette.WHITE, outline), Colors.withAlpha(Palette.SMOKE, outline))
                        .open(selected ? Edge.LEFT : null)
                        .fadeInto(Palette.SHINY_GREEN, 4)
                        .draw();
            }
        }
    }
}
