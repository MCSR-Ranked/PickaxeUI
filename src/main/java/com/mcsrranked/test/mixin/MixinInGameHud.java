package com.mcsrranked.test.mixin;

import com.mcsrranked.test.HotbarBadges;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Inject(method = "render", at = @At("TAIL"))
    private void drawHotbarBadges(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        HotbarBadges.render(matrices, tickDelta);
    }
}
