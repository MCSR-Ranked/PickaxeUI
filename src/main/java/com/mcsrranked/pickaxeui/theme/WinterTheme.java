package com.mcsrranked.pickaxeui.theme;

import com.mcsrranked.pickaxeui.PickaxeUIScreen;
import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.components.Slider;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.options.GameOptionsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.screen.pack.ResourcePackScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.gui.widget.AbstractPressableButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

public class WinterTheme extends Theme {

    private static final Identifier ICICLE = new Identifier("pickaxeui", "textures/icicle.png");
    private static final Icon HANGING_ICICLE = Icon.texture(ICICLE, 5, 0, 6, 13, 16, 16).withSize(3, 6.5F);
    private static final Icon STANDING_ICICLE = Icon.texture(ICICLE, 5, 13, 6, -13, 16, 16).withSize(3, 6.5F);

    private static final Identifier VANILLA_BUTTONS = new Identifier("pickaxeui", "textures/winter_widgets.png");

    private final Map<Component, WinterButtonSnow> snow = new WeakHashMap<>();
    private final Map<AbstractButtonWidget, WinterButtonSnow> vanillaSnow = new WeakHashMap<>();

    @Override
    public void renderBar(UIRenderer renderer, Component component, Edge bar) {
        if (!this.hasSnow(component)) return;
        if (!(component instanceof Slider)) this.renderSnow(renderer, component, bar);
        this.renderFlakes(renderer, component);
    }

    @Override
    public int getBarColor(Component component, int color) {
        return this.hasSnow(component) ? color | 0xFFFFFF : color;
    }

    private boolean hasSnow(Component component) {
        return component.getWidth() >= 16 && this.isShowing();
    }

    @Override
    public void renderOption(UIRenderer renderer, Component option, boolean selected) {
        if (!this.isShowing()) return;
        if (selected) {
            this.renderBar(renderer, option, Edge.LEFT);
        } else {
            this.renderFlakes(renderer, option);
        }
    }

    private void renderSnow(UIRenderer renderer, Component component, Edge bar) {
        this.getSnow(component).renderSnow(renderer.getMatrices().peek().getModel(), component.getX(), component.getY(), (int) component.getWidth(), (int) component.getHeight(),
                (float) (1 / renderer.getPixelScale()), bar, renderer.getAlpha(), component.isActive());
    }

    private void renderFlakes(UIRenderer renderer, Component component) {
        this.getSnow(component).renderFlakes(renderer.getMatrices().peek().getModel(), component.getX(), component.getY(), (int) component.getWidth(), (int) component.getHeight(), renderer.getAlpha(), component.isActive(), component.isHovered());
    }

    private WinterButtonSnow getSnow(Component component) {
        return this.snow.computeIfAbsent(component, key -> new WinterButtonSnow((int) component.toScreenX(component.getX()), (int) component.toScreenY(component.getY()), (int) component.getWidth()));
    }

    @Override
    public void renderVanillaButton(MatrixStack matrices, AbstractButtonWidget button, boolean hovered, float alpha) {
        if (!this.showsOnButton(button) || !this.isShowing()) return;
        int width = button instanceof CheckboxWidget ? 20 : button.getWidth();
        WinterButtonSnow buttonSnow = this.vanillaSnow.computeIfAbsent(button, key -> new WinterButtonSnow(button.x, button.y, width));
        Matrix4f matrix = matrices.peek().getModel();
        buttonSnow.renderSnow(matrix, button.x, button.y, width, button.getHeight(), 1.0F / (float) MinecraftClient.getInstance().getWindow().getScaleFactor(), null, alpha, button.active);
        buttonSnow.renderFlakes(matrix, button.x, button.y, width, button.getHeight(), alpha, button.active, hovered);
    }

    @Override
    public Identifier replaceTexture(Identifier texture) {
        return texture == AbstractButtonWidget.WIDGETS_LOCATION && this.isShowing() ? VANILLA_BUTTONS : texture;
    }

    private boolean isShowing() {
        return this.showsOnScreen(MinecraftClient.getInstance().currentScreen);
    }

    protected boolean showsOnButton(AbstractButtonWidget button) {
        return button.getWidth() >= 16 && button instanceof AbstractPressableButtonWidget && !(button instanceof TexturedButtonWidget);
    }

    protected boolean showsOnScreen(Screen screen) {
        return screen instanceof PickaxeUIScreen || screen instanceof TitleScreen || screen instanceof SelectWorldScreen || screen instanceof CreateWorldScreen || screen instanceof OptionsScreen
                || screen instanceof GameOptionsScreen || screen instanceof ResourcePackScreen || screen instanceof GameMenuScreen;
    }

    @Override
    public boolean hasColoredToggles() {
        return this.isShowing();
    }

    @Override
    public boolean renderSliderHandle(UIRenderer renderer, Slider slider, float centerX) {
        if (!this.isShowing()) return false;
        boolean hanging = slider.getAnchor() == Edge.TOP;
        Icon icicle = hanging ? HANGING_ICICLE : STANDING_ICICLE;
        float x = Math.max(slider.getX(), Math.min(slider.getX() + slider.getWidth() - icicle.getWidth(), renderer.snap(centerX - 1.75F)));
        float y = hanging ? slider.getY() : slider.getY() + slider.getHeight() - icicle.getHeight();
        float right = slider.getX() + slider.getWidth();
        float snowEnd = x + icicle.getWidth() > right - 0.5F ? right : x + icicle.getWidth() / 2;
        renderer.pushClip(slider.getX(), slider.getY(), snowEnd - slider.getX(), slider.getHeight());
        this.renderSnow(renderer, slider, slider.getAnchor());
        renderer.popClip();
        icicle.draw(renderer, x, y, slider.isActive() ? Palette.WHITE : Colors.withAlpha(Palette.SMOKE, 0.45F));
        return true;
    }
}
