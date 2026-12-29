package com.mcsrranked.test;

import com.mcsrranked.pickaxeui.element.components.Badge;
import com.mcsrranked.pickaxeui.render.FixedScale;
import com.mcsrranked.pickaxeui.render.Icon;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class HotbarBadges {

    private static final Badge LEFT = new Badge(new LiteralText("12:34")).setIcon(Icon.CLOCK).setBlur(true);
    private static final Badge RIGHT = new Badge(new LiteralText("Player 1")).setBlur(true);

    public static boolean shown;

    private HotbarBadges() {
    }

    public static void render(MatrixStack matrices, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!shown || client.player == null) return;
        boolean offhand = !client.player.getOffHandStack().isEmpty();
        float width = LEFT.getContentWidth();
        int y = FixedScale.NORMAL.getHeight() - Badge.HEIGHT - 2;
        LEFT.setBounds(FixedScale.NORMAL.getHotbarLeft(offhand) - 4 - width, y, width, Badge.HEIGHT);
        RIGHT.setBounds(FixedScale.NORMAL.getHotbarRight(offhand) + 4, y, RIGHT.getContentWidth(), Badge.HEIGHT);
        FixedScale.NORMAL.draw(matrices, renderer -> {
            LEFT.render(renderer, -1, -1, delta);
            RIGHT.render(renderer, -1, -1, delta);
        });
    }
}
