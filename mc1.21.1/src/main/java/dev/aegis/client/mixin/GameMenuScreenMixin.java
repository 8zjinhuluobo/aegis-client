package dev.aegis.client.mixin;

import dev.aegis.client.gui.AegisMenuWidget;
import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void aegis$addPanel(CallbackInfo ci) {
        GameMenuScreen screen = (GameMenuScreen) (Object) this;
        ((ScreenInvoker) this).aegis$addDrawableChild(new AegisMenuWidget(screen));
    }
}
