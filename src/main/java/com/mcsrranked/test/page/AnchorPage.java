package com.mcsrranked.test.page;

import com.mcsrranked.pickaxeui.element.components.*;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.LiteralText;

public class AnchorPage extends TestPage {

    private static final String[] STATES = {"Normal", "Unselected", "Selected", "Disabled"};
    private static final String[] LABELS = {"Settings", "Ready", "Stats", "Leave"};

    private final Label[] stateLabels = new Label[STATES.length];
    private final Label[] edgeLabels = new Label[Edge.values().length];
    private final Button[][] buttons = new Button[Edge.values().length][STATES.length];
    private Label frameLabel;
    private MoveFrame frame;
    private GameHudPreview hud;
    private float frameX = 60;
    private float frameY = 180;
    private double frameScale = 1;
    private double grabbedScale;

    public AnchorPage() {
        super("Anchors");
    }

    @Override
    public void build() {
        for (int state = 0; state < STATES.length; state++) {
            this.stateLabels[state] = this.add(new Label(new LiteralText(STATES[state])).setStyle(Label.Style.SECONDARY));
        }
        Edge[] edges = Edge.values();
        for (int row = 0; row < edges.length; row++) {
            Edge edge = edges[row];
            String name = edge.name().charAt(0) + edge.name().substring(1).toLowerCase();
            this.edgeLabels[row] = this.add(new Label(new LiteralText(name + " bar")).setStyle(Label.Style.SECONDARY));

            this.buttons[row][0] = this.add(new Button(new LiteralText(LABELS[row])).setAnchor(edge));
            this.buttons[row][1] = this.add(selectable(new Button(new LiteralText(LABELS[row])).setAnchor(edge), false));
            this.buttons[row][2] = this.add(selectable(new Button(new LiteralText(LABELS[row])).setAnchor(edge), true));
            this.buttons[row][3] = this.add(new Button(new LiteralText(LABELS[row])).setAnchor(edge));
            this.buttons[row][3].setActive(false);
        }
        this.hud = this.add(new GameHudPreview(new LiteralText("<Player> hello"), new LiteralText("<Player 2> hi")));
        this.frameLabel = this.add(new Label(new LiteralText("Drag me")).setAlign(Label.Align.CENTER));
        this.frame = this.add(new MoveFrame().setMargin(10).setOnGrab(() -> this.grabbedScale = this.frameScale)
                .setOnMove((x, y) -> {
                    this.frameX = x;
                    this.frameY = y;
                    this.placeFrame();
                })
                .setOnResize(factor -> {
                    this.frameScale = Math.max(0.5, Math.min(3, this.grabbedScale * factor));
                    this.placeFrame();
                }));
    }

    @Override
    protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.hud.setVisible(this.frame.isGrabbed());
    }

    private void placeFrame() {
        float frameWidth = (float) (80 * this.frameScale);
        float frameHeight = (float) (30 * this.frameScale);
        this.frameLabel.setBounds(this.frameX, this.frameY, frameWidth, frameHeight);
        this.frame.setBounds(this.frameX, this.frameY, frameWidth, frameHeight);
    }

    @Override
    public void layout(int x, int y, int width, int height) {
        int columnX = x + 60;
        for (int state = 0; state < STATES.length; state++) {
            this.stateLabels[state].setBounds(columnX + state * 90, y, 76, 10);
        }
        for (int row = 0; row < this.buttons.length; row++) {
            int rowY = y + 16 + row * 34;
            this.edgeLabels[row].setBounds(x, rowY + 6, 56, 10);
            for (int state = 0; state < STATES.length; state++) {
                this.buttons[row][state].setBounds(columnX + state * 90, rowY, 76, 20);
            }
        }
        this.hud.setBounds(0, 0, this.width, this.height);
        this.placeFrame();
    }
}
