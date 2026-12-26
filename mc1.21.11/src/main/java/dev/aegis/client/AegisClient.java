package dev.aegis.client;

import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.module.ElytraSwap;
import dev.aegis.client.module.KillAura;
import dev.aegis.client.module.RiptideFlight;
import dev.aegis.client.module.Scaffold;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AegisClient implements ClientModInitializer {
    public static final String MOD_ID = "aegis-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        AegisConfig.load();
        LOGGER.info("Aegis Client loaded (pure client-side)");
    }

    public static void onClientTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            KillAura.reset();
            ElytraSwap.reset();
            RiptideFlight.reset();
            Scaffold.reset();
            return;
        }
        if (Boolean.getBoolean("aegis.debug") && mc.player.age % 20 == 0) {
            LOGGER.info("[Aegis] screen={} riptide={} wet={} flying={} gliding={}", mc.currentScreen,
                    AegisConfig.get().riptide.enabled, mc.player.isTouchingWaterOrRain(),
                    mc.player.getAbilities().flying, mc.player.isGliding());
        }
        if (mc.currentScreen != null) {
            // 界面打开时只允许杀戮光环继续（可开关），其余模块一律停手。
            if (AegisConfig.get().killAura.keepOnScreen) {
                try {
                    KillAura.tick(mc);
                } catch (Throwable t) {
                    LOGGER.error("Aegis killaura tick error", t);
                }
            }
            return;
        }
        try {
            KillAura.tick(mc);
            ElytraSwap.tick(mc);
            RiptideFlight.tick(mc);
            Scaffold.tick(mc);
        } catch (Throwable t) {
            LOGGER.error("Aegis tick error", t);
        }
    }
}
