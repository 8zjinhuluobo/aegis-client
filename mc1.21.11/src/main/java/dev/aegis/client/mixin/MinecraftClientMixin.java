package dev.aegis.client.mixin;

import dev.aegis.client.AegisClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void aegis$tick(CallbackInfo ci) {
        AegisClient.onClientTick((MinecraftClient) (Object) this);
    }
}
