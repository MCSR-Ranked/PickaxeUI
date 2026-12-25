package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public class ImageButton extends Button {

    private static final int FRAME = 3;

    private final Supplier<Icon> image;
    private final LoadingIndicator loading = new LoadingIndicator().setText(null);

    public ImageButton(Text text, Supplier<Icon> image) {
        super(text);
        this.image = image;
        this.getLabel().setOverflow(Label.Overflow.WRAP);
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        boolean active = this.isActive();
        float right = this.x + this.width;
        float bottom = this.y + this.height;
        renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.DARK, active ? 0.85F : 0.4F));

        Icon shown = this.image.get();
        if (shown != null && shown.isLoading()) {
            this.loading.setBounds(this.x, this.y, this.width, this.height);
            this.loading.render(renderer, mouseX, mouseY, delta);
        } else if (shown != null) {
            shown.withSize(this.width - FRAME * 2, this.height - FRAME * 2).draw(renderer, this.x + FRAME, this.y + FRAME, Colors.withAlpha(Palette.WHITE, active ? 1 : 0.5F));
        }

        float outline = this.getOutlineAlpha();
        renderer.outline(this.x, this.y, right, bottom).gradient(Colors.withAlpha(Palette.WHITE, outline), Colors.withAlpha(Palette.SMOKE, outline)).draw();

        Label label = this.getLabel();
        if (label.getTextWidth() == 0) return;
        float textWidth = this.width - FRAME * 2 - 4;
        float textHeight = label.getLineCount(textWidth) * Label.LINE_HEIGHT - 2;
        label.setActive(active);
        label.setBounds(this.x + FRAME + 2, bottom - FRAME - 3 - textHeight, textWidth, textHeight);
        label.render(renderer, mouseX, mouseY, delta);
    }
}
