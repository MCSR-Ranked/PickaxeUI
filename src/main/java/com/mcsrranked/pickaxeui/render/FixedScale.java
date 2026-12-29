package com.mcsrranked.pickaxeui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

import java.util.function.Consumer;

public enum FixedScale {
    NORMAL,
    COMPACT;

    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int OFFHAND_WIDTH = 29;

    private static Window getWindow() {
        return MinecraftClient.getInstance().getWindow();
    }

    public int get() {
        double fit = Math.min(getWindow().getFramebufferWidth() / 640.0, getWindow().getFramebufferHeight() / 360.0);
        int normal = Math.max(1, (int) Math.floor(fit / 0.9));
        return this == NORMAL || normal <= 2 ? normal : Math.max(2, (int) Math.round(fit * 2 / 3));
    }

    public int getWidth() {
        return getWindow().getFramebufferWidth() / this.get();
    }

    public int getHeight() {
        return getWindow().getFramebufferHeight() / this.get();
    }

    public double getMouseX() {
        double mouseX = MinecraftClient.getInstance().mouse.getX();
        return Math.floor(mouseX * getWindow().getFramebufferWidth() / getWindow().getWidth()) / this.get();
    }

    public double getMouseY() {
        double mouseY = MinecraftClient.getInstance().mouse.getY();
        return Math.floor(mouseY * getWindow().getFramebufferHeight() / getWindow().getHeight()) / this.get();
    }

    public double fromGuiScale(double position) {
        return position * getWindow().getScaleFactor() / this.get();
    }

    public int getHotbarLeft(boolean offhand) {
        boolean onLeft = MinecraftClient.getInstance().options.mainArm == Arm.RIGHT;
        return (int) Math.floor(this.fromGuiScale(getWindow().getScaledWidth() / 2 - HOTBAR_HALF_WIDTH - (offhand && onLeft ? OFFHAND_WIDTH : 0)));
    }

    public int getHotbarRight(boolean offhand) {
        boolean onRight = MinecraftClient.getInstance().options.mainArm == Arm.LEFT;
        return (int) Math.ceil(this.fromGuiScale(getWindow().getScaledWidth() / 2 + HOTBAR_HALF_WIDTH + (offhand && onRight ? OFFHAND_WIDTH : 0)));
    }

    public void draw(MatrixStack matrices, Consumer<UIRenderer> draw) {
        float factor = (float) (this.get() / getWindow().getScaleFactor());
        RenderSystem.pushMatrix();
        RenderSystem.scalef(factor, factor, 1);
        draw.accept(new UIRenderer(matrices, MinecraftClient.getInstance().textRenderer, this.get()));
        RenderSystem.popMatrix();
        RenderSystem.enableAlphaTest();
    }
}
