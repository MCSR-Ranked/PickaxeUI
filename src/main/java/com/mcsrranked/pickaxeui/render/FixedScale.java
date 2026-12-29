package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

import java.util.function.Consumer;

public final class FixedScale {

    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int OFFHAND_WIDTH = 29;

    private FixedScale() {
    }

    private static Window getWindow() {
        return MinecraftClient.getInstance().getWindow();
    }

    public static int get() {
        double fit = Math.min(getWindow().getFramebufferWidth() / 640.0, getWindow().getFramebufferHeight() / 360.0);
        return Math.max(1, (int) Math.floor(fit / 0.9));
    }

    public static int getWidth() {
        return getWindow().getFramebufferWidth() / get();
    }

    public static int getHeight() {
        return getWindow().getFramebufferHeight() / get();
    }

    public static double getMouseX() {
        double mouseX = MinecraftClient.getInstance().mouse.getX();
        return Math.floor(mouseX * getWindow().getFramebufferWidth() / getWindow().getWidth()) / get();
    }

    public static double getMouseY() {
        double mouseY = MinecraftClient.getInstance().mouse.getY();
        return Math.floor(mouseY * getWindow().getFramebufferHeight() / getWindow().getHeight()) / get();
    }

    public static double fromGuiScale(double position) {
        return position * getWindow().getScaleFactor() / get();
    }

    public static int getHotbarLeft(boolean offhand) {
        boolean onLeft = MinecraftClient.getInstance().options.mainArm == Arm.RIGHT;
        return (int) Math.floor(fromGuiScale(getWindow().getScaledWidth() / 2 - HOTBAR_HALF_WIDTH - (offhand && onLeft ? OFFHAND_WIDTH : 0)));
    }

    public static int getHotbarRight(boolean offhand) {
        boolean onRight = MinecraftClient.getInstance().options.mainArm == Arm.LEFT;
        return (int) Math.ceil(fromGuiScale(getWindow().getScaledWidth() / 2 + HOTBAR_HALF_WIDTH + (offhand && onRight ? OFFHAND_WIDTH : 0)));
    }

    public static void draw(MatrixStack matrices, Consumer<UIRenderer> draw) {
        float factor = (float) (get() / getWindow().getScaleFactor());
        RenderSystem.pushMatrix();
        RenderSystem.scalef(factor, factor, 1);
        draw.accept(new UIRenderer(matrices, MinecraftClient.getInstance().textRenderer, get()));
        RenderSystem.popMatrix();
        RenderSystem.enableAlphaTest();
    }
}
