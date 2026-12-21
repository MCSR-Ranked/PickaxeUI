package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.containers.TabPanel;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

public class HorizontalTabPage extends TestPage {

    private final TabPanel tabs = this.add(new TabPanel(Edge.TOP));
    private final TabPanel nested = new TabPanel(Edge.TOP);
    private String opened = "Tab 1";

    public HorizontalTabPage() {
        super("Horizontal tabs");
    }

    @Override
    public void build() {
        this.tabs.setTitle(new LiteralText("Title"));
        this.tabs.getTitleLabel().setText(() -> new LiteralText("Opened: " + this.opened));

        OptionPanel[] pages = {new OptionPanel(2), new OptionPanel(1), new OptionPanel(1), new OptionPanel(1), new OptionPanel(1)};
        this.tabs.setSearch(text -> {
            for (OptionPanel page : pages) page.filter(text);
        });

        this.nested.setEqualWidth(true);
        for (int i = 0; i < 3; i++) {
            this.nested.addTab(new LiteralText("Group " + (i + 1)), pages[i + 2]);
        }

        this.addTab("Tab 1", pages[0]);
        this.tabs.addHeader(new LiteralText("Header 1"));
        this.addTab("Tab 2", this.nested);
        this.addTab("Tab 3", pages[1]);

        this.tabs.addLink(new LiteralText("Right Tab"), () -> {});
    }

    private void addTab(String name, Component page) {
        this.tabs.addTab(new LiteralText(name), page).setOnOpen(() -> this.opened = name);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.tabs.setBounds(x, y, width, height);
    }
}
