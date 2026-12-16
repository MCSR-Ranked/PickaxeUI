package com.mcsrranked.test.mixin;

import com.mcsrranked.test.TestScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class MixinGameMenuScreen extends Screen {

    protected MixinGameMenuScreen(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addTestButton(CallbackInfo ci) {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) return;
        this.addButton(new ButtonWidget(10, 10, 80, 20, new LiteralText("PickaxeUI"),
                button -> this.client.openScreen(new TestScreen(this))));
    }
}
