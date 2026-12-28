package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.options.ChatVisibility;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.*;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

public class GameHudPreview extends Component {

    private static final String[][] EFFECT_ROWS = {{"fire_resistance", "regeneration", "absorption"}, {"hunger"}};
    private static final Identifier BARS = new Identifier("textures/gui/bars.png");
    private static final int XP_COLOR = 0xFF80FF20;

    private final Text[] chatMessages;

    public GameHudPreview(Text... chatMessages) {
        this.chatMessages = chatMessages;
    }

    @Override
    public boolean contains(double mouseX, double mouseY) {
        return false;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        float gameScale = (float) (client.getWindow().getScaleFactor() / renderer.getPixelScale());
        int hudWidth = (int) Math.ceil(this.width / gameScale - 0.01);
        int hudHeight = (int) Math.ceil(this.height / gameScale - 0.01);
        MatrixStack matrices = renderer.getMatrices();
        matrices.push();
        matrices.translate(this.x, this.y, 0);
        matrices.scale(gameScale, gameScale, 1);
        drawTexture(renderer, DrawableHelper.GUI_ICONS_TEXTURE, (hudWidth - 15) / 2F, (hudHeight - 15) / 2F, 0, 0, 15, 15);
        renderHotbar(renderer, hudWidth / 2, hudHeight, client.options.mainArm);
        renderStatusBars(renderer, hudWidth / 2, hudHeight);
        renderEffects(renderer, hudWidth);
        renderBossBar(renderer, hudWidth / 2);
        this.renderChat(renderer, client.inGameHud.getChatHud(), client.options, hudHeight - 40);
        matrices.pop();
    }

    private static void drawTexture(UIRenderer renderer, Identifier texture, float x, float y, int u, int v, int width, int height) {
        Icon.texture(texture, u, v, width, height, 256, 256).draw(renderer, x, y, Palette.WHITE);
    }

    private static void renderHotbar(UIRenderer renderer, int center, int height, Arm mainArm) {
        boolean offHandLeft = mainArm == Arm.RIGHT;
        drawTexture(renderer, AbstractButtonWidget.WIDGETS_LOCATION, center - 91, height - 22, 0, 0, 182, 22);
        drawTexture(renderer, AbstractButtonWidget.WIDGETS_LOCATION, center - 92, height - 23, 0, 22, 24, 22);
        drawTexture(renderer, AbstractButtonWidget.WIDGETS_LOCATION, offHandLeft ? center - 120 : center + 91, height - 23, offHandLeft ? 24 : 53, 22, 29, 24);
    }

    private static void renderStatusBars(UIRenderer renderer, int center, int height) {
        for (int i = 0; i < 10; i++) {
            int leftX = center - 91 + i * 8;
            int rightX = center + 82 - i * 8;
            drawIcon(renderer, leftX, height - 49, i < 3 ? 34 : 16, 9);
            drawIcon(renderer, leftX, height - 39, 16, 0);
            if (i < 8) drawIcon(renderer, leftX, height - 39, 52, 0);
            drawIcon(renderer, rightX, height - 39, 16, 27);
            if (i < 9) drawIcon(renderer, rightX, height - 39, 52, 27);
            if (i < 7) drawIcon(renderer, rightX, height - 49, 16, 18);
        }

        drawTexture(renderer, DrawableHelper.GUI_ICONS_TEXTURE, center - 91, height - 29, 0, 64, 182, 5);
        drawTexture(renderer, DrawableHelper.GUI_ICONS_TEXTURE, center - 91, height - 29, 0, 69, 120, 5);
        Text level = new LiteralText("24");
        int levelX = center - renderer.getTextRenderer().getWidth(level) / 2;
        for (Edge edge : Edge.values()) renderer.text(level, levelX + edge.getDx(), height - 35 + edge.getDy(), 0xFF000000);
        renderer.text(level, levelX, height - 35, XP_COLOR);
    }

    private static void drawIcon(UIRenderer renderer, int x, int y, int u, int v) {
        drawTexture(renderer, DrawableHelper.GUI_ICONS_TEXTURE, x, y, u, v, 9, 9);
    }

    private static void renderEffects(UIRenderer renderer, int width) {
        for (int row = 0; row < EFFECT_ROWS.length; row++) {
            for (int i = 0; i < EFFECT_ROWS[row].length; i++) {
                int x = width - 25 * (i + 1);
                int y = 1 + row * 26;
                drawTexture(renderer, HandledScreen.BACKGROUND_TEXTURE, x, y, 141, 166, 24, 24);
                Icon.texture(new Identifier("textures/mob_effect/" + EFFECT_ROWS[row][i] + ".png"), 0, 0, 18, 18, 18, 18).draw(renderer, x + 3, y + 3, Palette.WHITE);
            }
        }
    }

    private static void renderBossBar(UIRenderer renderer, int center) {
        drawTexture(renderer, BARS, center - 91, 12, 0, 0, 182, 5);
        drawTexture(renderer, BARS, center - 91, 12, 0, 5, 130, 5);
        Text name = new TranslatableText("entity.minecraft.ender_dragon");
        renderer.text(name, center - renderer.getTextRenderer().getWidth(name) / 2, 3, Palette.WHITE, Palette.DARK);
    }

    private void renderChat(UIRenderer renderer, ChatHud chat, GameOptions options, int bottom) {
        if (options.chatVisibility == ChatVisibility.HIDDEN) return;
        float scale = (float) chat.getChatScale();
        int lineWidth = (int) Math.ceil(chat.getWidth() / scale);
        double lineHeight = 9 * (options.chatLineSpacing + 1);
        double textOffset = -8 * (options.chatLineSpacing + 1) + 4 * options.chatLineSpacing;
        float textOpacity = (float) options.chatOpacity * 0.9F + 0.1F;
        MatrixStack matrices = renderer.getMatrices();
        matrices.push();
        matrices.translate(2, bottom, 0);
        matrices.scale(scale, scale, 1);
        for (int i = 0; i < this.chatMessages.length; i++) {
            double lineBottom = -i * lineHeight;
            renderer.fill(-2, (int) (lineBottom - lineHeight), lineWidth + 4, (int) lineBottom, Colors.withAlpha(0xFF000000, (float) options.textBackgroundOpacity));
            renderer.text(this.chatMessages[this.chatMessages.length - 1 - i], 0, (int) (lineBottom + textOffset), Colors.withAlpha(Palette.WHITE, textOpacity), Colors.withAlpha(Palette.DARK, textOpacity));
        }
        matrices.pop();
    }
}
