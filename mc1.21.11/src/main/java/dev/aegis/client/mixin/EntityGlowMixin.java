package dev.aegis.client.mixin;

import dev.aegis.client.module.EntityHighlight;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityGlowMixin {
    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void aegis$forceGlow(CallbackInfoReturnable<Boolean> cir) {
        if (EntityHighlight.shouldGlow((Entity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void aegis$outlineColor(CallbackInfoReturnable<Integer> cir) {
        if (EntityHighlight.shouldGlow((Entity) (Object) this)) {
            cir.setReturnValue(EntityHighlight.color());
        }
    }
}
