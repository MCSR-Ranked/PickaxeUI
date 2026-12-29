package com.mcsrranked.pickaxeui;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.element.components.Tooltip;
import com.mcsrranked.pickaxeui.element.containers.ScrollPanel;
import com.mcsrranked.pickaxeui.render.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public abstract class PickaxeUIScreen extends Screen {

    private static final Set<Integer> REPEATING_KEYS = new HashSet<>(Arrays.asList(
            GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_DELETE,
            GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN,
            GLFW.GLFW_KEY_PAGE_UP, GLFW.GLFW_KEY_PAGE_DOWN
    ));

    private final Screen parent;
    private final Container root = new Layer();
    private final Layer popups = new Layer();
    private final Map<Component, Runnable> popupListeners = new HashMap<>();
    private final Tooltip tooltip = new Tooltip();
    private Component pressed;
    private int pressedButton;
    private double lastMouseX;
    private double lastMouseY;
    private Component focused;
    private Component defaultFocus;
    private final Set<Integer> heldKeys = new HashSet<>();
    private boolean built;
    private FixedScale scale = FixedScale.NORMAL;
    private int uiScale = 1;
    private Icon background;
    private float backgroundDim;

    protected PickaxeUIScreen(Screen parent, Text title) {
        super(title);
        this.parent = parent;
    }

    public static PickaxeUIScreen current() {
        Screen screen = MinecraftClient.getInstance().currentScreen;
        return screen instanceof PickaxeUIScreen ? (PickaxeUIScreen) screen : null;
    }

    protected abstract void build();

    protected abstract void layout();

    protected <T extends Component> T add(T component) {
        return this.root.add(component);
    }

    public void setScale(FixedScale scale) {
        this.scale = scale;
    }

    public void setBackground(Icon background, float dim) {
        this.background = background;
        this.backgroundDim = dim;
    }

    public void openPopup(Component popup) {
        this.openPopup(popup, null);
    }

    public void openPopup(Component popup, Runnable onClose) {
        this.popups.add(popup);
        if (onClose != null) this.popupListeners.put(popup, onClose);
    }

    public void closePopup(Component popup) {
        while (popup.getParent() == this.popups) this.closeTopPopup();
    }

    public void closePopups() {
        while (this.popups.hasChildren()) this.closeTopPopup();
    }

    private void closeTopPopup() {
        Component popup = this.popups.getTop();
        this.popups.remove(popup);
        Runnable onClose = this.popupListeners.remove(popup);
        if (onClose != null) onClose.run();
    }

    public boolean hasPopups() {
        return this.popups.hasChildren();
    }

    protected void onPopupDismissed() {
    }

    protected boolean isMouseBlocked(double mouseX, double mouseY) {
        return false;
    }

    public void focus(Component component) {
        if (this.focused == component) return;
        if (this.focused != null) this.focused.setFocused(false);
        this.focused = component;
        if (component != null) component.setFocused(true);
    }

    public void setDefaultFocus(Component component) {
        this.defaultFocus = component;
    }

    @Override
    public void init(MinecraftClient client, int width, int height) {
        client.keyboard.enableRepeatEvents(true);
        Window window = client.getWindow();
        this.heldKeys.clear();
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            if (InputUtil.isKeyPressed(window.getHandle(), key)) this.heldKeys.add(key);
        }
        this.uiScale = this.scale.get();
        super.init(client, this.scale.getWidth(), this.scale.getHeight());
    }

    @Override
    protected void init() {
        this.root.setBounds(0, 0, this.width, this.height);
        this.popups.setBounds(0, 0, this.width, this.height);
        this.closePopups();
        if (!this.built) {
            this.build();
            this.built = true;
        }
        this.layout();
    }

    @Override
    public void renderBackground(MatrixStack matrices) {
        if (this.background == null) {
            super.renderBackground(matrices);
            return;
        }
        UIRenderer renderer = new UIRenderer(matrices, this.textRenderer, this.uiScale);
        this.background.withSize(this.width, this.height).draw(renderer, 0, 0, Palette.WHITE);
        if (this.backgroundDim > 0) renderer.fill(0, 0, this.width, this.height, Colors.withAlpha(0xFF000000, this.backgroundDim));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        Window window = this.client.getWindow();
        float factor = (float) (this.uiScale / window.getScaleFactor());
        double preciseMouseX = this.scale.getMouseX();
        double preciseMouseY = this.scale.getMouseY();
        int uiMouseX = (int) Math.floor(preciseMouseX);
        int uiMouseY = (int) Math.floor(preciseMouseY);

        RenderSystem.pushMatrix();
        RenderSystem.scalef(factor, factor, 1);
        this.renderBackground(matrices);
        Component hovered = this.isMouseBlocked(preciseMouseX, preciseMouseY) ? null : this.targetAt(preciseMouseX, preciseMouseY);
        this.root.updateHover(hovered);
        this.popups.updateHover(hovered);
        UIRenderer renderer = new UIRenderer(matrices, this.textRenderer, this.uiScale);
        this.root.render(renderer, uiMouseX, uiMouseY, delta);
        super.render(matrices, uiMouseX, uiMouseY, delta);

        matrices.push();
        matrices.translate(0, 0, 300);
        this.popups.render(renderer, uiMouseX, uiMouseY, delta);
        Component tooltipOwner = hovered;
        while (tooltipOwner != null && tooltipOwner.getTooltip() == null) tooltipOwner = tooltipOwner.getParent();
        if (tooltipOwner != null) {
            this.tooltip.place(renderer, tooltipOwner.getTooltip(), tooltipOwner, preciseMouseX, preciseMouseY, this.width, this.height);
            matrices.translate(0, 0, 100);
            this.tooltip.render(renderer, uiMouseX, uiMouseY, delta);
        }
        matrices.pop();
        RenderSystem.popMatrix();
    }

    @Override
    public void tick() {
        boolean attached = this.root.isSelfOrParentOf(this.focused) || this.popups.isSelfOrParentOf(this.focused);
        if (this.focused != null && (!attached || !this.focused.isShowing() || !this.focused.isActive())) this.focus(null);
        this.root.tick();
        this.popups.tick();
    }

    @Override
    public boolean mouseClicked(double vanillaX, double vanillaY, int button) {
        double mouseX = this.toUiX(vanillaX);
        double mouseY = this.toUiY(vanillaY);
        if (this.pressed != null && button != this.pressedButton || this.isMouseBlocked(mouseX, mouseY)) return true;
        Component target = this.targetAt(mouseX, mouseY);
        if (target == null && this.popups.hasChildren()) {
            this.closeTopPopup();
            this.onPopupDismissed();
            return true;
        }
        Component focusTarget = target;
        while (focusTarget != null && focusTarget.isActive() && !focusTarget.isFocusable()) focusTarget = focusTarget.getParent();
        this.focus(focusTarget != null && focusTarget.isActive() ? focusTarget : null);
        for (; target != null && target.isActive(); target = target.getParent()) {
            if (!target.mouseClicked(target.toLocalX(mouseX), target.toLocalY(mouseY), button)) continue;
            this.pressed = target;
            this.pressedButton = button;
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double vanillaX, double vanillaY, int button) {
        double mouseX = this.toUiX(vanillaX);
        double mouseY = this.toUiY(vanillaY);
        if (this.pressed != null && button != this.pressedButton) return true;
        Component released = this.pressed;
        this.pressed = null;
        if (released != null && released.mouseReleased(released.toLocalX(mouseX), released.toLocalY(mouseY), button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double vanillaX, double vanillaY) {
        if (this.pressed == null) return;
        double mouseX = this.toUiX(vanillaX);
        double mouseY = this.toUiY(vanillaY);
        this.pressed.mouseDragged(this.pressed.toLocalX(mouseX), this.pressed.toLocalY(mouseY), this.pressedButton, mouseX - this.lastMouseX, mouseY - this.lastMouseY);
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
    }

    @Override
    public boolean mouseDragged(double vanillaX, double vanillaY, int button, double vanillaDeltaX, double vanillaDeltaY) {
        if (this.pressed != null) return true;
        return super.mouseDragged(this.toUiX(vanillaX), this.toUiY(vanillaY), button, this.toUiX(vanillaDeltaX), this.toUiY(vanillaDeltaY));
    }

    @Override
    public boolean mouseScrolled(double vanillaX, double vanillaY, double amount) {
        double mouseX = this.toUiX(vanillaX);
        double mouseY = this.toUiY(vanillaY);
        if (this.isMouseBlocked(mouseX, mouseY)) return true;
        double sensitivity = this.client.options.mouseWheelSensitivity;
        if (sensitivity > 0) amount /= sensitivity;
        for (Component target = this.targetAt(mouseX, mouseY); target != null; target = target.getParent()) {
            if (target.isActive() && target.mouseScrolled(target.toLocalX(mouseX), target.toLocalY(mouseY), amount)) return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean repeated = !this.heldKeys.add(keyCode);
        if (repeated && !REPEATING_KEYS.contains(keyCode)) return true;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.popups.hasChildren()) {
            this.closeTopPopup();
            this.onPopupDismissed();
            return true;
        }
        if (this.focused != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.focused.releasesFocusOnEscape()) {
                this.focus(null);
                return true;
            }
            if (this.focused.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            this.cycleFocus(!Screen.hasShiftDown());
            return true;
        }
        boolean enter = keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER;
        if (enter && this.focused == null && this.defaultFocus != null && this.defaultFocus.isShowing() && this.defaultFocus.isActive()) {
            this.focus(this.defaultFocus);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        this.heldKeys.remove(keyCode);
        if (this.focused != null && this.focused.keyReleased(keyCode, scanCode, modifiers)) return true;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.focused != null && this.focused.charTyped(chr, modifiers)) return true;
        return super.charTyped(chr, modifiers);
    }

    private void cycleFocus(boolean forward) {
        List<Component> focusable = new ArrayList<>();
        (this.popups.hasChildren() ? this.popups.getTop() : this.root).collectFocusable(focusable);
        if (focusable.isEmpty()) return;
        int index = focusable.indexOf(this.focused);
        int count = focusable.size();
        Component next = focusable.get(index == -1 ? (forward ? 0 : count - 1) : (index + (forward ? 1 : count - 1)) % count);
        this.focus(next);
        for (Container parent = next.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof ScrollPanel) ((ScrollPanel) parent).reveal(next);
        }
    }

    @Override
    public void removed() {
        this.pressed = null;
        this.client.keyboard.enableRepeatEvents(false);
    }

    @Override
    public void onClose() {
        if (this.client != null) this.client.openScreen(this.parent);
    }

    private double toUiX(double vanillaX) {
        return vanillaX * this.width / this.client.getWindow().getScaledWidth();
    }

    private double toUiY(double vanillaY) {
        return vanillaY * this.height / this.client.getWindow().getScaledHeight();
    }

    public Component contentAt(double mouseX, double mouseY) {
        return componentAt(this.root, mouseX, mouseY);
    }

    private Component targetAt(double mouseX, double mouseY) {
        return this.popups.hasChildren() ? this.popups.getTop().componentAt(mouseX, mouseY) : componentAt(this.root, mouseX, mouseY);
    }

    private static Component componentAt(Container layer, double mouseX, double mouseY) {
        Component hit = layer.componentAt(mouseX, mouseY);
        return hit == layer ? null : hit;
    }

    private static class Layer extends Container {

        private Component getTop() {
            return this.getChildren().get(this.getChildren().size() - 1);
        }

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        }
    }
}
