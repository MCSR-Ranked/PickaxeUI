package com.mcsrranked.pickaxeui.mixin;

import com.mcsrranked.pickaxeui.theme.Theme;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButtonWidget.class)
public abstract class MixinAbstractButtonWidget {

    @Shadow protected float alpha;
    @Shadow protected boolean hovered;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/AbstractButtonWidget;renderButton(Lnet/minecraft/client/util/math/MatrixStack;IIF)V", shift = At.Shift.AFTER))
    private void renderTheme(MatrixStack matrices, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Theme.getCurrent().renderVanillaButton(matrices, (AbstractButtonWidget) (Object) this, this.hovered, this.alpha);
    }
}
