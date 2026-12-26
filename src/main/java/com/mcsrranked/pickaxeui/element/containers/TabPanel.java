package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Header;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class TabPanel extends Container {

    private static final int BAR_SIZE = 2;
    private static final int PADDING = 4;
    private static final int ROW_HEIGHT = 20;

    private final Edge edge;
    private final boolean vertical;
    private final int gap;
    private final Strip strip = this.add(new Strip());
    private final List<Component> pages = new ArrayList<>();
    private final List<Component> buttons = new ArrayList<>();
    private Button back;
    private Label title;
    private SearchField search;
    private boolean searchAbovePage;
    private Component page;
    private int tabWidth = 100;
    private int tabHeight;
    private boolean equalWidth;
    private boolean restOutline;

    public TabPanel(Edge edge) {
        this.edge = edge;
        this.vertical = edge.getDx() != 0;
        this.gap = this.vertical ? 10 : 6;
        this.tabHeight = this.vertical ? 16 : 18;
    }

    public TabPanel setBack(Runnable onPress) {
        this.remove(this.back);
        this.back = this.add(new Button(LiteralText.EMPTY).setIcon(Icon.BACK).setOnPress(button -> onPress.run()));
        return this;
    }

    public TabPanel setTitle(Text title) {
        this.remove(this.title);
        this.title = this.add(new Label(title));
        return this;
    }

    public TabPanel setSearch(Consumer<String> onSearch) {
        this.remove(this.search);
        this.search = onSearch == null ? null : this.add(new SearchField(onSearch));
        return this;
    }

    public TabPanel setSearchAbovePage(boolean searchAbovePage) {
        this.searchAbovePage = searchAbovePage;
        return this;
    }

    public TabPanel setTabWidth(int tabWidth) {
        this.tabWidth = tabWidth;
        return this;
    }

    public TabPanel setTabHeight(int tabHeight) {
        this.tabHeight = tabHeight;
        return this;
    }

    public TabPanel setEqualWidth(boolean equalWidth) {
        this.equalWidth = equalWidth;
        return this;
    }

    public TabPanel setRestOutline(boolean restOutline) {
        this.restOutline = restOutline;
        return this;
    }

    public <T extends Component> T addButton(T button) {
        this.buttons.add(this.add(button));
        return button;
    }

    public Header addHeader(Text text) {
        Header header = new Header(text);
        if (!this.vertical) {
            header.setSideLines(true);
            header.getLabel().setAlign(Label.Align.CENTER);
        }
        this.strip.items.add(this.strip.add(header));
        return header;
    }

    public Tab addTab(Text text, Component page) {
        Tab tab = this.strip.add(new Tab(text, this.addPage(page), () -> {}));
        this.strip.items.add(tab);
        if (this.page == null) this.select(page);
        return tab;
    }

    public Tab addTab(Text text, Runnable onPress) {
        Tab tab = this.strip.add(new Tab(text, null, onPress));
        this.strip.items.add(tab);
        return tab;
    }

    public Tab addLink(Text text, Runnable onPress) {
        Tab link = this.strip.add(new Tab(text, null, onPress));
        this.strip.links.add(link);
        return link;
    }

    public <T extends Component> T addPage(T page) {
        this.pages.add(this.add(page));
        page.setVisible(false);
        return page;
    }

    public void select(Component page) {
        if (this.page == page) return;
        if (this.page != null) this.page.setVisible(false);
        this.page = page;
        if (page == null) return;
        page.setVisible(true);
        Tab tab = this.getSelectedTab();
        if (tab == null) return;
        if (this.search != null) this.search.setText("");
        tab.onOpen.run();
    }

    private void selectFirst() {
        for (Component item : this.strip.items) {
            if (item instanceof Tab && ((Tab) item).canOpen()) {
                this.select(((Tab) item).page);
                return;
            }
        }
        this.select(null);
    }

    public Component getPage() {
        return this.page;
    }

    public Tab getSelectedTab() {
        for (Component item : this.strip.items) {
            if (item instanceof Tab && ((Tab) item).isSelected()) return (Tab) item;
        }
        return null;
    }

    public Label getTitleLabel() {
        return this.title;
    }

    public SearchField getSearch() {
        return this.search;
    }

    @Override
    public void setBounds(float x, float y, float width, float height) {
        super.setBounds(x, y, width, height);
        this.layoutContents();
    }

    private void layoutContents() {
        if (this.width <= 0) return;
        float left = 0;
        float top = 0;
        float right = this.width;
        float bottom = this.height;

        boolean topRow = this.back != null || this.title != null || !this.buttons.isEmpty();
        boolean searchInRow = this.search != null && !this.searchAbovePage && (this.vertical || topRow);
        if (searchInRow || topRow) {
            this.layoutTopRow(searchInRow);
            top += ROW_HEIGHT + this.gap;
        }
        if (this.strip.hasChildren()) {
            switch (this.edge) {
                case TOP:
                    place(this.strip, 0, top, this.width, this.tabHeight);
                    top += this.tabHeight + this.gap;
                    break;
                case BOTTOM:
                    bottom -= this.tabHeight;
                    place(this.strip, 0, bottom, this.width, this.tabHeight);
                    bottom -= this.gap;
                    break;
                case LEFT:
                    place(this.strip, 0, top, this.tabWidth, bottom - top);
                    left += this.tabWidth + this.gap;
                    break;
                case RIGHT:
                    right -= this.tabWidth;
                    place(this.strip, right, top, this.tabWidth, bottom - top);
                    right -= this.gap;
                    break;
            }
        }
        if (this.search != null && !searchInRow) {
            place(this.search, left, top, right - left, ROW_HEIGHT);
            top += ROW_HEIGHT + this.gap;
        }
        for (Component page : this.pages) {
            place(page, left, top, right - left, bottom - top);
        }
    }

    private void layoutTopRow(boolean searchInRow) {
        float end = this.width;
        for (int i = this.buttons.size() - 1; i >= 0; i--) {
            Component button = this.buttons.get(i);
            if (!button.isVisible()) continue;
            float buttonWidth = button instanceof Button ? ((Button) button).getContentWidth() + 16 : button.getWidth();
            end -= buttonWidth;
            place(button, end, 0, buttonWidth, ROW_HEIGHT);
            end -= 4;
        }
        float start = 0;
        if (this.back != null) {
            place(this.back, 0, 0, ROW_HEIGHT, ROW_HEIGHT);
            start = ROW_HEIGHT + 5;
        }
        if (searchInRow) {
            float searchX;
            if (!this.vertical) {
                searchX = Math.max(start, end - 160);
            } else if (this.edge == Edge.LEFT) {
                searchX = this.tabWidth + this.gap;
            } else {
                searchX = start + (this.title == null ? 0 : this.tabWidth + this.gap);
            }
            place(this.search, searchX, 0, end - searchX, ROW_HEIGHT);
            end = searchX - this.gap;
        }
        if (this.title != null) place(this.title, start, 0, end - start, ROW_HEIGHT);
    }

    private static void place(Component component, float x, float y, float width, float height) {
        if (component.getX() != x || component.getY() != y || component.getWidth() != width || component.getHeight() != height) {
            component.setBounds(x, y, width, height);
        }
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.layoutContents();
    }

    private class Strip extends Container {

        private final List<Component> items = new ArrayList<>();
        private final List<Tab> links = new ArrayList<>();

        @Override
        public void setBounds(float x, float y, float width, float height) {
            super.setBounds(x, y, width, height);
            this.layoutItems();
        }

        private void layoutItems() {
            if (TabPanel.this.vertical) {
                this.layoutRows();
            } else {
                this.layoutColumns();
            }
        }

        private void layoutRows() {
            float start = PADDING;
            for (Component item : this.items) {
                if (!item.isVisible()) continue;
                int rowHeight = item instanceof Tab ? TabPanel.this.tabHeight : 16;
                place(item, 0, start, this.width, rowHeight);
                start += rowHeight;
            }
            float end = this.height - PADDING;
            for (int i = this.links.size() - 1; i >= 0; i--) {
                Tab link = this.links.get(i);
                if (!link.isVisible()) continue;
                end -= TabPanel.this.tabHeight;
                place(link, 0, end, this.width, TabPanel.this.tabHeight);
            }
        }

        private void layoutColumns() {
            float available = Math.max(0, this.width - PADDING * 2);
            float linksWidth = this.textWidths(this.links);
            float itemsWidth = this.textWidths(this.items);
            float tabWidth = 0;
            if (TabPanel.this.equalWidth) {
                float tabsWidth = 0;
                int tabs = 0;
                for (Component item : this.items) {
                    if (!(item instanceof Tab) || !item.isVisible()) continue;
                    tabsWidth += this.textWidth(item);
                    tabs++;
                }
                tabWidth = tabs == 0 ? 0 : Math.max(0, available - linksWidth - itemsWidth + tabsWidth) / tabs;
                itemsWidth += tabWidth * tabs - tabsWidth;
            }

            float total = itemsWidth + linksWidth;
            float scale = total > available ? available / total : 1;
            float start = PADDING;
            for (Component item : this.items) {
                if (!item.isVisible()) continue;
                float end = start + (TabPanel.this.equalWidth && item instanceof Tab ? tabWidth : this.textWidth(item)) * scale;
                place(item, Math.round(start), 0, Math.round(end) - Math.round(start), this.height);
                start = end;
            }
            start = PADDING + available - linksWidth * scale;
            for (Tab link : this.links) {
                if (!link.isVisible()) continue;
                float end = start + this.textWidth(link) * scale;
                place(link, Math.round(start), 0, Math.round(end) - Math.round(start), this.height);
                start = end;
            }
        }

        private float textWidths(List<? extends Component> items) {
            float width = 0;
            for (Component item : items) {
                if (item.isVisible()) width += this.textWidth(item);
            }
            return width;
        }

        private float textWidth(Component item) {
            return (item instanceof Tab ? ((Tab) item).label : ((Header) item).getLabel()).getTextWidth() + 16;
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            this.layoutItems();
            renderer.fill(this.x, this.y, this.x + this.width, this.y + this.height, Colors.withAlpha(Palette.REFRESH_BLACK, 0.5F));
            renderer.outline(this.x, this.y, this.x + this.width, this.y + this.height).color(Colors.withAlpha(Palette.SMOKE, 0.15F)).draw();
        }
    }

    public class Tab extends Component {

        private final Label label;
        private final Component page;
        private Runnable onOpen;

        private Tab(Text text, Component page, Runnable onOpen) {
            this.label = new Label(text).setAlign(TabPanel.this.vertical ? Label.Align.LEFT : Label.Align.CENTER);
            this.page = page;
            this.onOpen = onOpen;
        }

        public Tab setText(Supplier<Text> text) {
            this.label.setText(text);
            return this;
        }

        public Tab setOnOpen(Runnable onOpen) {
            this.onOpen = onOpen;
            if (this.isSelected()) onOpen.run();
            return this;
        }

        public void select() {
            if (this.page != null) TabPanel.this.select(this.page);
        }

        public boolean isSelected() {
            return this.page != null && this.page == TabPanel.this.page;
        }

        private boolean canOpen() {
            return this.page != null && this.isVisible() && this.isActive();
        }

        void refreshSelection() {
            if (TabPanel.this.page == null || this.isSelected() && !this.canOpen()) TabPanel.this.selectFirst();
        }

        @Override
        public Tab setVisible(boolean visible) {
            super.setVisible(visible);
            this.refreshSelection();
            return this;
        }

        @Override
        public Tab setActive(boolean active) {
            super.setActive(active);
            this.refreshSelection();
            return this;
        }

        @Override
        public Tab setTooltip(Supplier<Text> tooltip) {
            super.setTooltip(tooltip);
            return this;
        }

        @Override
        public Tab setTooltipEdge(Edge tooltipEdge) {
            super.setTooltipEdge(tooltipEdge);
            return this;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0 || this.isSelected()) return false;
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.page == null) {
                this.onOpen.run();
            } else {
                TabPanel.this.select(this.page);
            }
            return true;
        }

        @Override
        public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
            boolean selected = this.isSelected();
            Edge edge = TabPanel.this.edge;
            float left = this.x;
            float top = this.y;
            float right = this.x + this.width;
            float bottom = this.y + this.height;

            if (selected) {
                renderer.fill(left, top, right, bottom, Colors.withAlpha(Palette.WHITE, 0.27F));
                switch (edge) {
                    case TOP:
                        renderer.fill(left, top, right, top + BAR_SIZE, Palette.SHINY_GREEN);
                        top += BAR_SIZE;
                        break;
                    case BOTTOM:
                        renderer.fill(left, bottom - BAR_SIZE, right, bottom, Palette.SHINY_GREEN);
                        bottom -= BAR_SIZE;
                        break;
                    case LEFT:
                        renderer.fill(left, top, left + BAR_SIZE, bottom, Palette.SHINY_GREEN);
                        left += BAR_SIZE;
                        break;
                    case RIGHT:
                        renderer.fill(right - BAR_SIZE, top, right, bottom, Palette.SHINY_GREEN);
                        right -= BAR_SIZE;
                        break;
                }
            }

            float rest = TabPanel.this.restOutline ? 0.15F : 0;
            float outline = rest + (1 - rest) * this.getHoverProgress();
            if (outline > 0 || selected) {
                renderer.outline(left, top, right, bottom)
                        .gradient(Colors.withAlpha(Palette.WHITE, outline), Colors.withAlpha(Palette.SMOKE, outline))
                        .open(selected ? edge : null)
                        .fadeInto(Palette.SHINY_GREEN, 4)
                        .draw();
            }

            this.label.setActive(this.isActive());
            this.label.setBounds(left + 4, top, right - left - 8, bottom - top);
            this.label.render(renderer, mouseX, mouseY, delta);
        }
    }
}
