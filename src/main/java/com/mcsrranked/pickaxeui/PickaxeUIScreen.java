package com.mcsrranked.pickaxeui;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.element.Container;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public abstract class PickaxeUIScreen extends Screen {

    private final Screen parent;
    private final Container root = new Layer();
    private final Container popups = new Layer();
    private Component pressed;
    private boolean built;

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

    public void openPopup(Component popup) {
        this.popups.add(popup);
    }

    public void closePopup(Component popup) {
        this.popups.remove(popup);
    }

    public void closePopups() {
        this.popups.clear();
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
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        Component hovered = this.targetAt(mouseX, mouseY);
        this.root.updateHover(hovered);
        this.popups.updateHover(hovered);
        UIRenderer renderer = new UIRenderer(matrices, this.textRenderer);
        this.root.render(renderer, mouseX, mouseY, delta);
        this.popups.render(renderer, mouseX, mouseY, delta);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void tick() {
        this.root.tick();
        this.popups.tick();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Component target = this.targetAt(mouseX, mouseY);
        if (target == null && this.popups.hasChildren()) {
            this.closePopups();
            return true;
        }
        if (target != null && target.isActive() && target.mouseClicked(target.toLocalX(mouseX), target.toLocalY(mouseY), button)) {
            this.pressed = target;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        Component released = this.pressed;
        this.pressed = null;
        if (released != null && released.mouseReleased(released.toLocalX(mouseX), released.toLocalY(mouseY), button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        Component target = this.pressed;
        if (target != null && target.mouseDragged(target.toLocalX(mouseX), target.toLocalY(mouseY), button, deltaX, deltaY)) return true;
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        Component target = this.targetAt(mouseX, mouseY);
        if (target != null && target.isActive() && target.mouseScrolled(target.toLocalX(mouseX), target.toLocalY(mouseY), amount)) return true;
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.popups.hasChildren()) {
            this.closePopups();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.client != null) this.client.openScreen(this.parent);
    }

    private Component targetAt(double mouseX, double mouseY) {
        Container layer = this.popups.hasChildren() ? this.popups : this.root;
        Component hit = layer.componentAt(mouseX, mouseY);
        return hit == layer ? null : hit;
    }

    private static class Layer extends Container {

        @Override
        protected void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        }
    }
}
