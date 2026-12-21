package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.containers.TabPanel;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

public class TabPage extends TestPage {

    private final TabPanel tabs = this.add(new TabPanel(Edge.LEFT));
    private final OptionPanel[] pages = new OptionPanel[5];

    public TabPage() {
        super("Tabs");
    }

    @Override
    public void build() {
        this.tabs.setBack(() -> PickaxeUIScreen.current().onClose());
        this.tabs.setTitle(new LiteralText("Settings"));
        this.tabs.setSearch(text -> {
            for (OptionPanel page : this.pages) page.filter(text);
        });

        TabPanel.Tab[] entries = new TabPanel.Tab[this.pages.length];
        for (int i = 0; i < this.pages.length; i++) {
            if (i == 0) this.tabs.addHeader(new LiteralText("Header 1"));
            if (i == 3) this.tabs.addHeader(new LiteralText("Header 2"));
            this.pages[i] = new OptionPanel(2);
            entries[i] = this.tabs.addTab(new LiteralText("Tab " + (i + 1)), this.pages[i]);
        }
        entries[4].setActive(false).setTooltip(() -> new LiteralText("Disabled tab tooltip"));

        this.tabs.addLink(new LiteralText("Bottom Tab 1"), () -> {}).setTooltip(() -> new LiteralText("Bottom tab tooltip"));
        this.tabs.addLink(new LiteralText("Bottom Tab 2"), () -> {});
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.tabs.setBounds(x, y, width, height);
    }
}
