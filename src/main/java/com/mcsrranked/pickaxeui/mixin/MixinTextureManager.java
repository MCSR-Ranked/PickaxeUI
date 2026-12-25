package com.mcsrranked.pickaxeui.mixin;

import com.mcsrranked.pickaxeui.theme.Theme;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TextureManager.class)
public abstract class MixinTextureManager {

    @ModifyVariable(method = "bindTexture", at = @At("HEAD"), argsOnly = true)
    private Identifier useThemeTexture(Identifier id) {
        return Theme.getCurrent().replaceTexture(id);
    }
}
