package com.mcsrranked.pickaxeui.element.containers;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

import java.util.HashMap;
import java.util.Map;

public class OptionTabs extends TabPanel {

    private final OptionList list = new OptionList();
    private final Map<OptionList.Category, Tab> tabs = new HashMap<>();
    private final View results = this.addPage(new View(null));
    private final Tab allTab;
    private Component opened;

    public OptionTabs(Edge edge) {
        super(edge);
        this.list.setBorder(true);
        this.allTab = this.addTab(new TranslatableText("gui.all"), new View(null)).setVisible(false);
    }

    public OptionTabs setAllTab(boolean allTab) {
        this.allTab.setVisible(allTab);
        if (allTab) this.allTab.select();
        return this;
    }

    public OptionTabs setSearchable(boolean searchable) {
        this.setSearch(searchable ? this::search : null);
        return this;
    }

    public OptionList.Category addCategory(Text name) {
        OptionList.Category category = this.list.addCategory(name);
        Tab tab = this.addTab(name, new View(category));
        this.tabs.put(category, tab);
        category.available = tab::isVisible;
        return category;
    }

    public Groups addGroups(Text name) {
        return new Groups(name);
    }

    public Tab getAllTab() {
        return this.allTab;
    }

    public Tab getTab(OptionList.Category category) {
        return this.tabs.get(category);
    }

    public OptionList getList() {
        return this.list;
    }

    private void search(String text) {
        this.list.search(text);
        if (!text.trim().isEmpty()) {
            this.select(this.results);
        } else if (this.getPage() == this.results) {
            this.select(this.opened);
            Tab tab = this.getSelectedTab();
            if (tab != null) tab.refreshSelection();
        }
    }

    @Override
    public void select(Component page) {
        if (page == this.getPage()) return;
        if (page != this.results) this.opened = page;
        super.select(page);
        this.showRows();
    }

    private void showRows() {
        Component page = this.getPage();
        if (page instanceof GroupPanel) page = ((GroupPanel) page).getPage();
        if (!(page instanceof View)) return;

        View view = (View) page;
        if (this.list.getParent() != null) this.list.getParent().remove(this.list);
        view.add(this.list);
        view.layoutList();
        this.list.show(view.category);
    }

    public class Groups {

        private final GroupPanel panel = new GroupPanel();
        private final Tab tab;

        private Groups(Text name) {
            this.panel.setEqualWidth(true);
            this.tab = OptionTabs.this.addTab(name, this.panel);
        }

        public OptionList.Category addCategory(Text name) {
            OptionList.Category category = OptionTabs.this.list.addCategory(name);
            Tab categoryTab = this.panel.addTab(name, new View(category));
            OptionTabs.this.tabs.put(category, categoryTab);
            category.available = () -> this.tab.isVisible() && categoryTab.isVisible();
            return category;
        }

        public Tab getTab() {
            return this.tab;
        }

        public TabPanel getPanel() {
            return this.panel;
        }
    }

    private class GroupPanel extends TabPanel {

        private GroupPanel() {
            super(Edge.TOP);
        }

        @Override
        public void select(Component page) {
            if (page == this.getPage()) return;
            super.select(page);
            OptionTabs.this.showRows();
        }
    }

    private static class View extends Container {

        private final OptionList.Category category;

        private View(OptionList.Category category) {
            this.category = category;
        }

        @Override
        public void setBounds(float x, float y, float width, float height) {
            super.setBounds(x, y, width, height);
            this.layoutList();
        }

        private void layoutList() {
            this.getChildren().forEach(list -> list.setBounds(0, 0, this.width, this.height));
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        }
    }
}
