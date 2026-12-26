package com.mcsrranked.test;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.containers.TabPanel;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.test.page.AnchorPage;
import com.mcsrranked.test.page.BlurPage;
import com.mcsrranked.test.page.ButtonPage;
import com.mcsrranked.test.page.ChartPage;
import com.mcsrranked.test.page.DropdownPage;
import com.mcsrranked.test.page.HorizontalTabPage;
import com.mcsrranked.test.page.IconPage;
import com.mcsrranked.test.page.InputFieldPage;
import com.mcsrranked.test.page.ListPage;
import com.mcsrranked.test.page.LoadingPage;
import com.mcsrranked.test.page.PanelPage;
import com.mcsrranked.test.page.ScrollPage;
import com.mcsrranked.test.page.SliderPage;
import com.mcsrranked.test.page.TabPage;
import com.mcsrranked.test.page.TestPage;
import com.mcsrranked.test.page.ThemePage;
import com.mcsrranked.test.page.TogglePage;
import com.mcsrranked.test.page.TooltipPage;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.List;

public class TestScreen extends PickaxeUIScreen {

    public static final Icon IMAGE = Icon.texture(new Identifier("textures/gui/title/background/panorama_0.png"), 0, 0, 16, 16, 16, 16);
    public static boolean imageShown;

    private final List<TestPage> pages = Arrays.asList(new ButtonPage(), new TogglePage(), new SliderPage(), new TabPage(), new HorizontalTabPage(), new DropdownPage(), new InputFieldPage(), new TooltipPage(), new PanelPage(), new ScrollPage(), new ListPage(), new LoadingPage(), new ChartPage(), new IconPage(), new ThemePage(), new BlurPage(), new AnchorPage());
    private final TabPanel tabs = new TabPanel(Edge.LEFT);

    public TestScreen(Screen parent) {
        super(parent, new LiteralText("PickaxeUI Test"));
        this.setBackground(IMAGE, 0.3F);
    }

    @Override
    protected void build() {
        for (TestPage testPage : this.pages) {
            testPage.build();
            this.tabs.addTab(new LiteralText(testPage.getName()), testPage);
        }
        this.tabs.addLink(new LiteralText("Close"), this::onClose);
        this.add(this.tabs);
    }

    @Override
    protected void layout() {
        this.tabs.setBounds(0, 0, this.width, this.height);
    }

    @Override
    public void renderBackground(MatrixStack matrices) {
        if (imageShown) {
            super.renderBackground(matrices);
        } else {
            this.renderBackgroundTexture(0);
        }
    }
}
