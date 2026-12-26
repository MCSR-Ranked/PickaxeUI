package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.components.InputField;
import com.mcsrranked.pickaxeui.element.components.Toggle;
import com.mcsrranked.pickaxeui.element.components.TooltipPosition;
import com.mcsrranked.pickaxeui.element.containers.OptionList;
import com.mcsrranked.pickaxeui.element.containers.OptionTabs;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Palette;
import net.minecraft.text.LiteralText;

public class TabPage extends TestPage {

    private final OptionTabs tabs = this.add(new OptionTabs(Edge.LEFT));

    public TabPage() {
        super("Tabs");
    }

    @Override
    public void build() {
        this.tabs.setBack(() -> PickaxeUIScreen.current().onClose());
        this.tabs.setTitle(new LiteralText("Settings"));
        this.tabs.setSearchable(true).setAllTab(true);
        this.tabs.getList().setTooltipPosition(TooltipPosition.inside(Edge.BOTTOM).setTarget(this.tabs.getList()).setFullWidth(true));

        OptionList.Category[] categories = new OptionList.Category[5];
        for (int i = 0; i < categories.length; i++) {
            if (i == 0) this.tabs.addHeader(new LiteralText("Header 1"));
            if (i == 3) this.tabs.addHeader(new LiteralText("Header 2"));
            categories[i] = this.tabs.addCategory(new LiteralText("Tab " + (i + 1)));
            fillCategory(categories[i], i + 1);
        }
        this.tabs.getTab(categories[4]).setActive(false).setTooltip(() -> new LiteralText("Disabled tab tooltip"));

        boolean[] shown = {false};
        OptionList.Option hidden = categories[1].addOption(new LiteralText("Hidden row")).setVisible(false);
        categories[1].addOption(new LiteralText("Show the hidden row"), new Toggle(() -> shown[0], on -> {
            shown[0] = on;
            hidden.setVisible(on);
        })).setDescription(() -> shown[0]
                ? Colors.text("The row above is showing", Palette.SHINY_GREEN)
                : Colors.text("The row above is hidden", Palette.DANGER));
        categories[2].addOption(new LiteralText("Stacked"), new InputField().setPlaceholder(new LiteralText("Full width"))).setStacked(true);
        categories[2].addOption(new LiteralText("Disabled"), new Toggle(() -> true, on -> {})).setActive(false);

        this.tabs.addLink(new LiteralText("Bottom Tab 1"), () -> {}).setTooltip(() -> new LiteralText("Bottom tab tooltip"));
        this.tabs.addLink(new LiteralText("Bottom Tab 2"), () -> {});
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.tabs.setBounds(x, y, width, height);
    }
}
