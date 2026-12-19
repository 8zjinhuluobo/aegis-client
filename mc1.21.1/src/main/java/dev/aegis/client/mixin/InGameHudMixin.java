package dev.aegis.client.mixin;

import dev.aegis.client.module.LocatorHud;
import dev.aegis.client.module.ProjectilePreview;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void aegis$hud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        LocatorHud.render(context);
        ProjectilePreview.render(context);
    }
}
