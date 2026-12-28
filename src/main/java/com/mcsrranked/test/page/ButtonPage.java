package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.Button;
import com.mcsrranked.pickaxeui.element.components.IconLabel;
import com.mcsrranked.pickaxeui.element.components.ImageButton;
import com.mcsrranked.pickaxeui.element.components.Label;
import com.mcsrranked.pickaxeui.element.containers.Column;
import com.mcsrranked.pickaxeui.element.containers.Row;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.test.TestScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;

public class ButtonPage extends TestPage {

    private final Label[][] labels = new Label[REST_OUTLINES.length][FILLS.length];
    private final Button[][][] groups = new Button[REST_OUTLINES.length][FILLS.length][];
    private Label imageLabel;
    private Button imageButton;
    private Button longImageButton;
    private Button webImageButton;
    private Button contentButton;
    private Button inactiveContentButton;
    private Button exportButton;
    private Button copyButton;

    public ButtonPage() {
        super("Buttons");
    }

    @Override
    public void build() {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                this.labels[row][column] = this.add(new Label(new LiteralText(FILL_NAMES[column] + (REST_OUTLINES[row] ? "" : ", no outline"))).setStyle(Label.Style.SECONDARY));
                Button[] group = createButtonGroup();
                for (Button button : group) {
                    this.add(button.setFill(FILLS[column]).setRestOutline(REST_OUTLINES[row]));
                }
                this.groups[row][column] = group;
            }
        }
        this.imageLabel = this.add(new Label(new LiteralText("Image")).setStyle(Label.Style.SECONDARY));
        this.imageButton = this.add(new ImageButton(new LiteralText("Image 1"), () -> TestScreen.IMAGE));
        this.longImageButton = this.add(new ImageButton(new LiteralText("Image 2 with a title on two lines"), () -> TestScreen.IMAGE));
        Icon webImage = Icon.fromUrl("https://raw.githubusercontent.com/MCSR-Ranked/PickaxeUI/main/src/main/resources/assets/pickaxeui/textures/winter_widgets.png", 94, 50);
        this.webImageButton = this.add(new ImageButton(new LiteralText("Image 3 from a link"), () -> webImage));
        this.contentButton = this.add(new Button(LiteralText.EMPTY).setContent(new Row()
                .addCell(new IconLabel(Icon.SETTINGS), 8)
                .addCell(new Column().setGap(1).addCell(new Label(new LiteralText("Two lines")), 10).addCell(new Label(new LiteralText("in a button")).setStyle(Label.Style.SECONDARY), 10)), 6));
        this.inactiveContentButton = this.add(new Button(LiteralText.EMPTY).setContent(new Row()
                .addCell(new IconLabel(Icon.item(new ItemStack(Items.CRAFTING_TABLE))), 16)
                .addCell(new Label(new LiteralText("Greyed out"))), 6));
        this.inactiveContentButton.setActive(false);
        this.exportButton = this.add(new Button(new LiteralText("Export")).setIcon(Icon.DOWNLOAD).setOnPress(button -> button.showMessage(new LiteralText("Exported!"))));
        this.copyButton = this.add(new Button(new LiteralText("Copy")).setOnPress(button -> {
            button.showMessage(new LiteralText("Copied!"));
            button.setActive(false);
        }));
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        for (int row = 0; row < REST_OUTLINES.length; row++) {
            for (int column = 0; column < FILLS.length; column++) {
                int groupX = x + column * 104;
                int groupY = y + 12 + row * 128;
                this.labels[row][column].setBounds(groupX, groupY - 12, 100, 10);
                layoutButtonGroup(this.groups[row][column], groupX + 6, groupY + 6);
            }
        }
        this.imageLabel.setBounds(x + 312, y, 100, 10);
        this.imageButton.setBounds(x + 318, y + 18, 100, 56);
        this.longImageButton.setBounds(x + 318, y + 80, 100, 56);
        this.webImageButton.setBounds(x + 318, y + 142, 100, 56);
        this.contentButton.setBounds(x + 318, y + 204, 100, 32);
        this.inactiveContentButton.setBounds(x + 318, y + 242, 100, 32);
        this.exportButton.setBounds(x + 6, y + 268, 90, 20);
        this.copyButton.setBounds(x + 110, y + 268, 50, 20);
    }
}
