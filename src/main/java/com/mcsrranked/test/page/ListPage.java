package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Column;
import com.mcsrranked.pickaxeui.element.containers.ItemList;
import com.mcsrranked.pickaxeui.element.containers.Row;
import com.mcsrranked.pickaxeui.element.containers.SearchField;
import com.mcsrranked.pickaxeui.render.Palette;
import net.minecraft.text.LiteralText;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ListPage extends TestPage {

    private static final String[] NAMES = {"Pick one", "Click to open", "Just rows"};

    private final Label[] labels = new Label[NAMES.length];
    private final ItemList<Integer> pick = this.add(new ItemList<>(ListPage::createPickRow));
    private final SearchField search = this.add(new SearchField(text -> this.pick.setFilter(number -> ("Item " + number).toLowerCase().contains(text.trim().toLowerCase()))));
    private final ItemList<Integer> ranks = this.add(new ItemList<>(ListPage::createRankRow));
    private final ItemList<Integer> rows = this.add(new ItemList<>(this::createButtonRow));
    private Button open;
    private Button remove;
    private Button jump;
    private Button addRow;
    private String picked = "Nothing selected";
    private String opened = "Nothing opened";
    private int nextRow = 4;

    public ListPage() {
        super("Lists");
    }

    private static List<Integer> numbers(int count) {
        return IntStream.rangeClosed(1, count).boxed().collect(Collectors.toList());
    }

    @Override
    public void build() {
        for (int i = 0; i < NAMES.length; i++) {
            String name = NAMES[i];
            int index = i;
            this.labels[i] = this.add(new Label(new LiteralText(name)).setStyle(Label.Style.SECONDARY));
            this.labels[i].setText(() -> new LiteralText(index == 0 ? this.picked : index == 1 ? this.opened : name));
        }

        this.pick.setBorder(true);
        this.pick.setRowHeight(28);
        this.pick.setItems(numbers(40));
        this.pick.setOnSelect(this::onPicked);
        this.pick.setOnOpen(number -> this.picked = "Opened item " + number);
        this.open = this.add(new Button(new LiteralText("Open")).setOnPress(button -> this.picked = "Opened item " + this.pick.getSelected()));
        this.remove = this.add(new Button(new LiteralText("Delete")).setBarColor(Palette.DANGER).setOnPress(button -> this.pick.removeItem(this.pick.getSelected())));
        this.onPicked(null);

        this.ranks.setRowHeight(24).setOutlined(true).setMarked(number -> number == 5);
        this.ranks.setItems(numbers(150));
        this.ranks.setOnPress(number -> this.opened = "Opened player " + number);
        this.jump = this.add(new Button(new LiteralText("Go to player 75")).setOnPress(button -> this.ranks.scrollToItem(75)));

        this.rows.setRowHeight(24);
        this.rows.setItems(numbers(3));
        this.addRow = this.add(new Button(new LiteralText("Add")).setOnPress(button -> this.rows.addItem(this.nextRow++)));
    }

    private static Component createPickRow(Integer number) {
        return new Column().setGap(1)
                .addCell(new Label(new LiteralText(number == 3 ? "Item 3 has a name that is too long" : "Item " + number)), 10)
                .addCell(new Label(new LiteralText(number + " hours ago")).setStyle(Label.Style.SECONDARY), 10)
                .setTooltip(() -> new LiteralText("Tooltip for item " + number));
    }

    private Component createButtonRow(Integer number) {
        return new Row().setInset(2)
                .addCell(new Label(new LiteralText("Row " + number)))
                .addCell(new Button(new LiteralText("X")).setBarColor(Palette.DANGER).setOnPress(button -> this.rows.removeItem(number)), 40);
    }

    private static Component createRankRow(Integer number) {
        return new Row()
                .addCell(new Label(new LiteralText("#" + number)).setStyle(Label.Style.SECONDARY), 26)
                .addCell(new Label(new LiteralText("Player " + number)))
                .addCell(new Label(new LiteralText(String.valueOf(2000 - number * 5))).setAlign(Label.Align.RIGHT), 24);
    }

    private void onPicked(Integer number) {
        this.picked = number == null ? "Nothing selected" : "Selected item " + number;
        this.open.setActive(number != null);
        this.remove.setActive(number != null);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int i = 0; i < NAMES.length; i++) {
            this.labels[i].setBounds(x + i * 150, y, 140, 10);
        }

        this.search.setBounds(x, y + 12, 140, 20);
        this.pick.setBounds(x, y + 36, 140, height - 60);
        this.open.setBounds(x, y + height - 20, 68, 20);
        this.remove.setBounds(x + 72, y + height - 20, 68, 20);

        this.ranks.setBounds(x + 150, y + 12, 140, height - 36);
        this.jump.setBounds(x + 150, y + height - 20, 140, 20);

        this.rows.setBounds(x + 300, y + 12, 140, height - 36);
        this.addRow.setBounds(x + 300, y + height - 20, 140, 20);
    }
}
