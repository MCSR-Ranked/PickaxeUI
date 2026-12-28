package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.components.LineChart;
import com.mcsrranked.pickaxeui.element.components.Slot;
import com.mcsrranked.pickaxeui.element.components.SlotGroup;
import com.mcsrranked.pickaxeui.element.containers.DragGroup;
import com.mcsrranked.pickaxeui.element.containers.DropArea;
import com.mcsrranked.pickaxeui.element.containers.Grid;
import com.mcsrranked.pickaxeui.element.containers.ItemList;
import com.mcsrranked.pickaxeui.element.containers.Panel;
import com.mcsrranked.pickaxeui.element.containers.Row;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChartPage extends TestPage {

    private static final int[] COUNTS = {20, 50, 100};
    private static final Item[] ITEMS = {Items.DIAMOND, Items.ENDER_EYE, Items.GOLDEN_PICKAXE, Items.CHEST};

    private final List<Integer> scores = new ArrayList<>();
    private final LineChart<Integer> chart = new LineChart<>(index -> this.scores.get(index));
    private Panel chartPanel;
    private Row counts;
    private int count = COUNTS[0];
    private final List<Slot<Integer>> placed = new ArrayList<>();
    private Grid placedGrid;
    private ScrollPanel scroll;
    private Grid grid;
    private final List<ItemList<Integer>> teams = new ArrayList<>();
    private final List<DropArea<Integer>> teamAreas = new ArrayList<>();
    private Label pressed;
    private String pressedText = "Nothing clicked";

    public ChartPage() {
        super("Charts and dragging");
    }

    @Override
    public void build() {
        Random random = new Random(4);
        int score = 1460;
        for (int i = 0; i < 100; i++) {
            this.scores.add(score);
            score += random.nextBoolean() ? 16 : -15;
        }
        this.chart.addZone(1400, 1500, Palette.SHINY_GREEN, Icon.item(new ItemStack(Items.EMERALD)).withSize(10, 10))
                .addZone(1500, 1650, 0xFF55FFFF, Icon.item(new ItemStack(Items.DIAMOND)).withSize(10, 10))
                .setLastIcon(Icon.playerHead(DefaultSkinHelper::getTexture))
                .setPointColor(index -> index > 0 && this.scores.get(index) > this.scores.get(index - 1) ? 0xFF14DCDC : Palette.DANGER)
                .setPointTooltip(index -> new LiteralText("Match " + (index + 1) + "\n" + this.scores.get(index) + " Elo"))
                .setOnPress(index -> this.pressedText = "Clicked match " + (index + 1));
        this.chartPanel = this.add(new Panel().setBorder(true));
        this.chartPanel.add(this.chart);
        this.counts = this.chartPanel.add(new Row().setGap(2));
        for (int amount : COUNTS) {
            this.counts.addCell(new Button(new LiteralText(String.valueOf(amount))).setSelected(() -> this.count == amount).setOnPress(button -> this.showLast(amount)));
        }
        this.showLast(COUNTS[0]);
        this.pressed = this.chartPanel.add(new Label(new LiteralText("")).setText(() -> new LiteralText(this.pressedText)).setStyle(Label.Style.SECONDARY));

        SlotGroup<Integer> slots = new SlotGroup<Integer>(item -> Icon.item(new ItemStack(ITEMS[item % ITEMS.length])))
                .setTooltip(item -> new LiteralText("Item " + (item + 1)))
                .setCanSwap((from, to) -> this.placed.contains(from) || this.placed.contains(to))
                .setOnSwap((from, to) -> this.pressedText = "Moved item " + (to.getItem() + 1));
        this.placedGrid = this.add(new Grid(24, 24));
        for (int i = 0; i < 5; i++) this.placed.add(this.placedGrid.add(slots.createSlot(i < 2 ? i : null).setOutlined(true)));
        this.scroll = this.add(new ScrollPanel());
        this.scroll.setBorder(true);
        this.grid = this.scroll.add(new Grid(24, 24));
        for (int i = 2; i < 60; i++) this.grid.add(slots.createSlot(i));

        DragGroup<Integer> players = new DragGroup<Integer>(ChartPage::getPlayerName)
                .setIcon(number -> Icon.playerHead(DefaultSkinHelper::getTexture))
                .setCanDrag(number -> number != 3);
        for (int i = 0; i < 3; i++) this.addTeam(players, i);
        for (int i = 1; i <= 20; i++) this.teams.get(0).addItem(i);
    }

    private static LiteralText getPlayerName(int number) {
        return new LiteralText("Player " + number + (number == 3 ? " (locked)" : ""));
    }

    private void addTeam(DragGroup<Integer> players, int index) {
        ItemList<Integer> team = new ItemList<>(number -> new Label(getPlayerName(number)));
        team.setRowHeight(16).setDragGroup(players).setEmptyText(() -> new LiteralText("Empty")).setTitle(new LiteralText("Team " + (index + 1))).setBorder(true);
        DropArea<Integer> area = this.add(new DropArea<>(players, moved -> {
            this.teams.forEach(other -> moved.forEach(other::removeItem));
            moved.forEach(team::addItem);
        }));
        area.add(team);
        this.teams.add(team);
        this.teamAreas.add(area);
    }

    private void showLast(int amount) {
        this.count = amount;
        List<Integer> points = new ArrayList<>();
        for (int i = this.scores.size() - amount; i < this.scores.size(); i++) points.add(i);
        this.chart.setPoints(points);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        this.chartPanel.setBounds(x, y, 310, 150);
        this.pressed.setBounds(0, 0, 180, 16);
        this.counts.setBounds(208, 0, 90, 16);
        this.chart.setBounds(0, 20, 298, 118);
        this.placedGrid.setBounds(x, y + 158, 310, 24);
        this.scroll.setBounds(x, y + 188, 310, height - 188);
        float gridWidth = this.scroll.getContentWidth();
        this.grid.setBounds(0, 0, gridWidth, this.grid.getContentHeight(gridWidth));
        float teamHeight = (height - 12) / 3F;
        for (int i = 0; i < this.teams.size(); i++) {
            this.teamAreas.get(i).setBounds(x + 318, y + i * (teamHeight + 6), 122, teamHeight);
            this.teams.get(i).setBounds(0, 0, 122, teamHeight);
        }
    }
}
