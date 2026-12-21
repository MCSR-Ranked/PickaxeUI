package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;

public class Header extends Component {

    private final Label label;
    private boolean sideLines;

    public Header(Text text) {
        this.label = new Label(text).setStyle(Label.Style.HEADER);
    }

    public Header setSideLines(boolean sideLines) {
        this.sideLines = sideLines;
        return this;
    }

    public Label getLabel() {
        return this.label;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        int line = Colors.withAlpha(Palette.SMOKE, 0.3F);
        if (this.sideLines) {
            renderer.fill(this.x, this.y, this.x + 1, bottom, line);
            renderer.fill(right - 1, this.y, right, bottom, line);
        } else {
            renderer.fill(this.x, this.y, right, this.y + 1, line);
            renderer.fill(this.x, bottom - 1, right, bottom, line);
        }
        this.label.setBounds(this.x + 4, this.y, this.width - 8, this.height);
        this.label.render(renderer, mouseX, mouseY, delta);
    }
}
