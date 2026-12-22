package com.mcsrranked.pickaxeui.mixin;

import net.minecraft.client.gl.GlBlendState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlBlendState.class)
public interface GlBlendStateAccessor {

    @Accessor("activeBlendState")
    static GlBlendState getActiveBlendState() {
        throw new AssertionError();
    }

    @Accessor("activeBlendState")
    static void setActiveBlendState(GlBlendState state) {
        throw new AssertionError();
    }
}
