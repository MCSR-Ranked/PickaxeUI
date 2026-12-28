package com.mcsrranked.pickaxeui.element;

import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Container extends Component {

    private final List<Component> children = new ArrayList<>();

    public <T extends Component> T add(T child) {
        this.children.add(child);
        child.setParent(this);
        return child;
    }

    public void remove(Component child) {
        if (this.children.remove(child)) child.setParent(null);
    }

    public void clear() {
        this.children.forEach(child -> child.setParent(null));
        this.children.clear();
    }

    public boolean hasChildren() {
        return !this.children.isEmpty();
    }

    protected List<Component> getChildren() {
        return Collections.unmodifiableList(this.children);
    }

    public boolean isSelfOrParentOf(Component component) {
        while (component != null && component != this) component = component.getParent();
        return component != null;
    }

    public float getContentX() {
        return this.x;
    }

    public float getContentY() {
        return this.y;
    }

    protected abstract void renderSelf(UIRenderer renderer, int mouseX, int mouseY, float delta);

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        this.renderSelf(renderer, mouseX, mouseY, delta);
        this.renderChildren(renderer, mouseX, mouseY, delta);
    }

    protected void renderChildren(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float contentX = this.getContentX();
        float contentY = this.getContentY();
        int localMouseX = (int) Math.floor(mouseX - contentX);
        int localMouseY = (int) Math.floor(mouseY - contentY);
        MatrixStack matrices = renderer.getMatrices();
        matrices.push();
        matrices.translate(contentX, contentY, 0);
        float alpha = renderer.getAlpha();
        for (Component child : this.children) {
            if (!child.isVisible() || child.getAlpha() == 0 || !this.isInView(child)) continue;
            renderer.setAlpha(alpha * child.getAlpha());
            child.render(renderer, localMouseX, localMouseY, delta);
        }
        renderer.setAlpha(alpha);
        matrices.pop();
    }

    protected boolean isInView(Component child) {
        return true;
    }

    @Override
    public Component componentAt(double mouseX, double mouseY) {
        if (!this.isVisible() || !this.contains(mouseX, mouseY)) return null;
        double localX = mouseX - this.getContentX();
        double localY = mouseY - this.getContentY();
        for (int i = this.children.size() - 1; i >= 0; i--) {
            Component hit = this.children.get(i).componentAt(localX, localY);
            if (hit != null) return hit;
        }
        return this;
    }

    @Override
    public void updateHover(Component hovered) {
        super.updateHover(hovered);
        this.children.forEach(child -> child.updateHover(hovered));
    }

    @Override
    public void collectFocusable(List<Component> focusable) {
        if (!this.isVisible()) return;
        super.collectFocusable(focusable);
        this.children.forEach(child -> child.collectFocusable(focusable));
    }

    @Override
    public void tick() {
        this.children.forEach(Component::tick);
    }
}
