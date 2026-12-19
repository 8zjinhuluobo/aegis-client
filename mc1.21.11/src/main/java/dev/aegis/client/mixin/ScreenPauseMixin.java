package dev.aegis.client.mixin;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 开了“界面打开时继续攻击”后，单人下 ESC 菜单不再暂停世界，
 * 否则整个世界停止 tick，杀戮光环根本不会运行。
 *
 * 只对 ESC 菜单生效，背包/聊天等本来就不暂停的界面不受影响。
 */
@Mixin(Screen.class)
public abstract class ScreenPauseMixin {
    @Inject(method = "shouldPause", at = @At("HEAD"), cancellable = true)
    private void aegis$keepWorldTicking(CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof GameMenuScreen)) {
            return;
        }
        AegisConfig.KillAuraSettings cfg = AegisConfig.get().killAura;
        if (cfg.enabled && cfg.keepOnScreen) {
            cir.setReturnValue(false);
        }
    }
}
