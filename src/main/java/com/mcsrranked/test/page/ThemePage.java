package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.*;
import com.mcsrranked.pickaxeui.render.*;
import com.mcsrranked.pickaxeui.theme.FallingSnow;
import com.mcsrranked.pickaxeui.theme.Theme;
import com.mcsrranked.pickaxeui.theme.WinterTheme;
import com.mcsrranked.test.HotbarBadges;
import com.mcsrranked.test.TestScreen;
import net.minecraft.text.LiteralText;

import java.util.Arrays;

public class ThemePage extends TestPage {

    private final FallingSnow fallingSnow = new FallingSnow();
    private Label label;
    private Label fallingLabel;
    private Toggle winter;
    private Toggle falling;
    private Label backgroundLabel;
    private Toggle background;
    private Label badgesLabel;
    private Toggle badges;
    private boolean showFalling;
    private Button wide;
    private Button tall;
    private final Button[] buttons = new Button[9];

    public ThemePage() {
        super("Theme");
    }

    @Override
    public void build() {
        this.label = this.add(new Label(new LiteralText("Winter theme")).setStyle(Label.Style.SECONDARY));
        this.winter = this.add(new Toggle(() -> Theme.getCurrent() instanceof WinterTheme, on -> Theme.setCurrent(on ? new WinterTheme() : Theme.DEFAULT)));
        this.fallingLabel = this.add(new Label(new LiteralText("Falling snow")).setStyle(Label.Style.SECONDARY));
        this.falling = this.add(new Toggle(() -> this.showFalling, on -> this.showFalling = on));
        this.backgroundLabel = this.add(new Label(new LiteralText("Background image")).setStyle(Label.Style.SECONDARY));
        this.background = this.add(new Toggle(() -> TestScreen.imageShown, on -> TestScreen.imageShown = on));
        this.badgesLabel = this.add(new Label(new LiteralText("Hotbar badges")).setStyle(Label.Style.SECONDARY));
        this.badges = this.add(new Toggle(() -> HotbarBadges.shown, on -> HotbarBadges.shown = on));
        this.wide = this.add(new Button(new LiteralText("Wide")));
        this.tall = this.add(new Button(new LiteralText("Tall")));

        boolean[] on = {true};
        double[] volume = {0.5};
        String[] choice = {"Choice 1"};
        this.buttons[0] = this.add(new Button(new LiteralText("Play")));
        this.buttons[1] = this.add(new Button(new LiteralText("Settings")).setIcon(Icon.SETTINGS));
        this.buttons[2] = this.add(new Button(new LiteralText("Disabled")));
        this.buttons[2].setActive(false);
        this.buttons[3] = this.add(new Button(new LiteralText("Left")).setAnchor(Edge.LEFT));
        this.buttons[4] = this.add(new Button(new LiteralText("Right")).setAnchor(Edge.RIGHT));
        this.buttons[5] = this.add(new Button(new LiteralText("Top")).setAnchor(Edge.TOP));
        this.buttons[6] = this.add(new Toggle(() -> on[0], value -> on[0] = value));
        this.buttons[7] = this.add(new Slider(() -> volume[0], value -> volume[0] = value));
        this.buttons[8] = this.add(new Dropdown<>(Arrays.asList("Choice 1", "Choice 2", "Choice 3"), () -> choice[0], value -> choice[0] = value));
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        if (!this.showFalling) return;
        renderer.pushClip(this.x, this.y, this.width, this.height);
        renderer.getMatrices().push();
        renderer.getMatrices().translate(this.x, this.y, 0);
        this.fallingSnow.render(renderer.getMatrices(), (int) this.width, (int) this.height);
        renderer.getMatrices().pop();
        renderer.popClip();
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.label.setBounds(x, y, 80, 20);
        this.winter.setBounds(x + 84, y, 40, 20);
        this.fallingLabel.setBounds(x + 144, y, 80, 20);
        this.falling.setBounds(x + 228, y, 40, 20);
        this.backgroundLabel.setBounds(x + 288, y, 90, 20);
        this.background.setBounds(x + 382, y, 40, 20);
        this.badgesLabel.setBounds(x, y + 136, 100, 20);
        this.badges.setBounds(x + 104, y + 136, 40, 20);
        this.wide.setBounds(x, y + 32, 308, 20);
        for (int i = 0; i < this.buttons.length; i++) {
            this.buttons[i].setBounds(x + i % 3 * 104, y + 56 + i / 3 * 24, 100, 20);
        }
        this.tall.setBounds(x + 312, y + 32, 100, 92);
    }
}
