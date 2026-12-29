package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.*;
import com.mcsrranked.pickaxeui.render.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.List;

public class IconPage extends TestPage {

    private static final Icon[] ICONS = {Icon.BACK, Icon.CLOSE, Icon.CHECK, Icon.SEARCH, Icon.EDIT, Icon.CLOCK, Icon.PLUS, Icon.ARROW_LEFT, Icon.ARROW_RIGHT, Icon.ARROW_UP, Icon.ARROW_DOWN,
            Icon.HELP, Icon.ALERT, Icon.STOP, Icon.SETTINGS, Icon.COPY, Icon.DOWNLOAD, Icon.TRASH};
    private static final int[] COLORS = {Palette.WHITE, Palette.SHINY_GREEN, Palette.DANGER, Palette.YELLOW};
    private static final Item[] ITEMS = {Items.DIAMOND, Items.ENDER_EYE, Items.GOLDEN_PICKAXE, Items.GRASS_BLOCK, Items.CHEST};
    private static final String[] NAMES = {"Icons", "With text", "Components", "Bar sides", "Narrow buttons", "Colors", "Item icons", "Dropdown over items"};
    private static final Edge[] SIDES = {Edge.LEFT, Edge.RIGHT, Edge.TOP};
    private static final int[] NARROW_WIDTHS = {60, 40, 28, 20, 14};

    private final Label[] labels = new Label[NAMES.length];
    private final Button[] buttons = new Button[ICONS.length];
    private final Button[] disabledButtons = new Button[ICONS.length];
    private final Button[] textButtons = new Button[6];
    private final Component[] components = new Component[5];
    private final Button[] sideButtons = new Button[SIDES.length];
    private final Button[] narrowButtons = new Button[NARROW_WIDTHS.length];
    private final IconLabel[] images = new IconLabel[ICONS.length + 1];
    private final IconLabel[] textures = new IconLabel[ITEMS.length + 4];
    private final Button[] itemButtons = new Button[2];
    private final IconLabel[] coveredItems = new IconLabel[ITEMS.length];
    private final Badge[] badges = new Badge[2];
    private Dropdown<String> dropdown;

    public IconPage() {
        super("Icons");
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i] = this.add(new Label(new LiteralText(NAMES[i])).setStyle(Label.Style.SECONDARY));
        }
        for (int i = 0; i < ICONS.length; i++) {
            this.buttons[i] = this.add(iconButton("", ICONS[i]));
            this.disabledButtons[i] = this.add(iconButton("", ICONS[i]));
            this.disabledButtons[i].setActive(false);
            this.images[i] = this.add(new IconLabel(ICONS[i]).setColor(COLORS[i % COLORS.length]));
        }

        this.textButtons[0] = this.add(iconButton("Search", Icon.SEARCH));
        this.textButtons[1] = this.add(iconButton("Rename", Icon.EDIT));
        this.textButtons[2] = this.add(iconButton("Accept", Icon.CHECK));
        this.textButtons[3] = this.add(iconButton("Slow mode", Icon.CLOCK));
        this.textButtons[3].setActive(false);
        this.textButtons[4] = this.add(iconButton("Testing long label hello world", Icon.PLUS));
        Icon head = Icon.playerHead(DefaultSkinHelper::getTexture);
        this.textButtons[5] = this.add(iconButton("Player 1", head.withSize(14, 14)).setIconAfterText(true));

        double[] volume = {0.5};
        boolean[] on = {true};
        this.components[0] = this.add(new Slider(() -> volume[0], value -> volume[0] = value).setText(value -> new LiteralText("Volume")).setIcon(Icon.SETTINGS));
        this.components[1] = this.add(createDropdown().setIcon(Icon.CLOCK));
        this.components[2] = this.add(new Toggle(() -> on[0], value -> on[0] = value).setIcon(Icon.CHECK));
        this.components[3] = this.add(new InputField().setIcon(Icon.EDIT).setPlaceholder(new LiteralText("Name")));
        this.components[4] = this.add(new InputField().setIcon(Icon.SEARCH).setText("Disabled"));
        this.components[4].setActive(false);
        for (int i = 0; i < SIDES.length; i++) {
            this.sideButtons[i] = this.add(iconButton("Rename", Icon.EDIT).setAnchor(SIDES[i]));
        }
        for (int i = 0; i < NARROW_WIDTHS.length; i++) {
            this.narrowButtons[i] = this.add(iconButton("Rename", Icon.EDIT));
        }
        this.images[ICONS.length] = this.add(new IconLabel(Icon.TRASH));
        this.images[ICONS.length].setActive(false);

        Icon heart = Icon.texture(new Identifier("textures/gui/icons.png"), 52, 0, 9, 9, 256, 256);
        this.textures[0] = this.add(new IconLabel(heart));
        this.textures[1] = this.add(new IconLabel(heart.withSize(18, 18)));
        for (int i = 0; i < ITEMS.length; i++) {
            Icon item = Icon.item(new ItemStack(ITEMS[i]));
            this.textures[i + 2] = this.add(new IconLabel(item));
            this.coveredItems[i] = this.add(new IconLabel(item));
        }
        this.textures[ITEMS.length + 2] = this.add(new IconLabel(head.withSize(16, 16)));
        this.textures[ITEMS.length + 3] = this.add(new IconLabel(Icon.sprite(() -> MinecraftClient.getInstance().getStatusEffectSpriteManager().getSprite(StatusEffects.SPEED), 18, 18)));
        this.badges[0] = this.add(new Badge(new LiteralText("Text badge")));
        this.badges[1] = this.add(new Badge(new LiteralText("Icon badge")).setIcon(Icon.CLOCK).setBlur(true));
        this.itemButtons[0] = this.add(iconButton("Diamond", Icon.item(new ItemStack(Items.DIAMOND))));
        this.itemButtons[1] = this.add(iconButton("Small Ender Eye", Icon.item(new ItemStack(Items.ENDER_EYE)).withSize(8, 8)));

        this.dropdown = this.add(createDropdown());
    }

    private static Dropdown<String> createDropdown() {
        List<String> choices = Arrays.asList("Choice 1", "Choice 2", "Choice 3");
        String[] choice = {choices.get(0)};
        return new Dropdown<>(choices, () -> choice[0], value -> choice[0] = value);
    }

    private static Button iconButton(String text, Icon icon) {
        return new Button(new LiteralText(text)).setIcon(icon);
    }

    private static void layoutLine(Component[] components, int x, int y, int width, int step) {
        for (int i = 0; i < components.length; i++) {
            components[i].setBounds(x + i * step, y, width, 20);
        }
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        int[][] spots = {{0, 0}, {0, 60}, {0, 96}, {0, 132}, {252, 132}, {0, 168}, {0, 202}, {220, 202}};
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i].setBounds(x + spots[i][0], y + spots[i][1], 200, 10);
        }
        layoutLine(this.buttons, x, y + 12, 20, 24);
        layoutLine(this.disabledButtons, x, y + 36, 20, 24);
        layoutLine(this.textButtons, x, y + 72, 80, 84);
        layoutLine(this.components, x, y + 108, 80, 84);
        layoutLine(this.sideButtons, x, y + 144, 80, 84);
        int narrowX = x + 252;
        for (int i = 0; i < NARROW_WIDTHS.length; i++) {
            this.narrowButtons[i].setBounds(narrowX, y + 144, NARROW_WIDTHS[i], 20);
            narrowX += NARROW_WIDTHS[i] + 4;
        }
        layoutLine(this.images, x, y + 178, 20, 24);
        layoutLine(this.textures, x, y + 212, 20, 24);
        layoutLine(this.itemButtons, x, y + 236, 100, 104);
        this.badges[0].setBounds(x, y + 262, this.badges[0].getContentWidth(), Badge.HEIGHT);
        this.badges[1].setBounds(x + 104, y + 262, this.badges[1].getContentWidth(), Badge.HEIGHT);
        this.dropdown.setBounds(x + 220, y + 212, 120, 20);
        layoutLine(this.coveredItems, x + 220, y + 236, 20, 24);
    }
}
