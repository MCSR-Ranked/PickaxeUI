package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.containers.OptionList;
import com.mcsrranked.pickaxeui.element.containers.OptionTabs;
import com.mcsrranked.pickaxeui.render.Edge;
import net.minecraft.text.LiteralText;

public class HorizontalTabPage extends TestPage {

    private final OptionTabs tabs = this.add(new OptionTabs(Edge.TOP));
    private String opened = "";

    public HorizontalTabPage() {
        super("Horizontal tabs");
    }

    @Override
    public void build() {
        this.tabs.setTitle(new LiteralText("Title"));
        this.tabs.getTitleLabel().setText(() -> new LiteralText("Opened: " + this.opened));
        this.tabs.setSearchable(true).setAllTab(true);
        this.tabs.getAllTab().setOnOpen(() -> this.opened = "All");
        this.addCategory(1);
        this.tabs.addHeader(new LiteralText("Header 1"));
        OptionTabs.Groups groups = this.tabs.addGroups(new LiteralText("Tab 2"));
        groups.getTab().setOnOpen(() -> this.opened = "Tab 2");
        for (int i = 1; i <= 3; i++) {
            fillCategory(groups.addCategory(new LiteralText("Group " + i)), i + 1);
        }
        this.addCategory(3);
        this.tabs.addLink(new LiteralText("Right Tab"), () -> {});
    }

    private void addCategory(int number) {
        String name = "Tab " + number;
        OptionList.Category category = this.tabs.addCategory(new LiteralText(name));
        fillCategory(category, number == 1 ? 1 : 5);
        for (int i = 6; number == 3 && i <= 9; i++) {
            fillCategory(category, i);
        }
        this.tabs.getTab(category).setOnOpen(() -> this.opened = name);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.tabs.setBounds(x, y, width, height);
    }
}
