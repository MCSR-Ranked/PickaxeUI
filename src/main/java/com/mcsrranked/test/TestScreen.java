package com.mcsrranked.test;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.test.page.AnchorPage;
import com.mcsrranked.test.page.ButtonPage;
import com.mcsrranked.test.page.DropdownPage;
import com.mcsrranked.test.page.InputFieldPage;
import com.mcsrranked.test.page.PanelPage;
import com.mcsrranked.test.page.TestPage;
import com.mcsrranked.test.page.TogglePage;
import com.mcsrranked.test.page.TooltipPage;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestScreen extends PickaxeUIScreen {

    private final List<TestPage> pages = Arrays.asList(new ButtonPage(), new TogglePage(), new DropdownPage(), new InputFieldPage(), new TooltipPage(), new PanelPage(), new AnchorPage());
    private final List<Button> tabs = new ArrayList<>();
    private TestPage page;

    public TestScreen(Screen parent) {
        super(parent, new LiteralText("PickaxeUI Test"));
    }

    @Override
    protected void build() {
        for (TestPage testPage : this.pages) {
            this.tabs.add(this.add(new Button(new LiteralText(testPage.getName()))
                    .setAnchor(Edge.LEFT)
                    .setSelected(() -> this.page == testPage)
                    .setOnPress(button -> this.show(testPage))));
            testPage.build();
            testPage.getComponents().forEach(this::add);
        }
        this.show(this.pages.get(0));
    }

    @Override
    protected void layout() {
        for (int i = 0; i < this.tabs.size(); i++) {
            this.tabs.get(i).setBounds(10, 20 + i * 26, 80, 20);
        }
        for (TestPage testPage : this.pages) {
            testPage.layout(110, 20, this.width - 120, this.height - 40);
        }
    }

    private void show(TestPage target) {
        this.page = target;
        for (TestPage testPage : this.pages) {
            testPage.setVisible(testPage == target);
        }
    }

    @Override
    public void renderBackground(MatrixStack matrices) {
        this.renderBackgroundTexture(0);
    }
}
