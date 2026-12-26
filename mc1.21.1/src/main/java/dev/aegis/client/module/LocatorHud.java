package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * 1.21.1 没有原生玩家定位条（Locator Bar），这里补一个纯客户端的版本。
 * 1.21.11 使用原生 LocatorBar，仅由 LocatorBarMixin 改位置，不调用本类。
 */
public final class LocatorHud {
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;

    private LocatorHud() {
    }

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) {
            return;
        }
        AegisConfig.LocatorSettings cfg = AegisConfig.get().locator;
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();
        int x = anchorX(cfg, screenWidth);
        int y = anchorY(cfg, screenHeight);
        x = Math.max(0, Math.min(screenWidth - WIDTH, x));
        y = Math.max(0, Math.min(screenHeight - HEIGHT, y));

        context.fill(x, y, x + WIDTH, y + HEIGHT, 0x66000000);
        context.fill(x, y, x + WIDTH, y + 1, 0x5535E0FF);
        context.fill(x, y + HEIGHT - 1, x + WIDTH, y + HEIGHT, 0x5535E0FF);
        context.fill(x + WIDTH / 2, y + 1, x + WIDTH / 2 + 1, y + HEIGHT - 1, 0xCCFFFFFF);

        PlayerEntity self = mc.player;
        for (PlayerEntity other : mc.world.getPlayers()) {
            if (other == self || !other.isAlive()) {
                continue;
            }
            double dx = other.getX() - self.getX();
            double dz = other.getZ() - self.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 512.0D) {
                continue;
            }
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float relative = MathHelper.wrapDegrees(targetYaw - self.getYaw());
            int dotX = x + WIDTH / 2 + Math.round(relative / 180.0F * (WIDTH / 2.0F));
            dotX = Math.max(x + 2, Math.min(x + WIDTH - 3, dotX));

            int color = playerColor(other);
            context.fill(dotX - 1, y + 1, dotX + 2, y + HEIGHT - 1, color);
            double dy = other.getY() - self.getY();
            if (dy > 2.0D) {
                context.fill(dotX - 1, y - 3, dotX + 2, y - 1, color);
            } else if (dy < -2.0D) {
                context.fill(dotX - 1, y + HEIGHT + 1, dotX + 2, y + HEIGHT + 3, color);
            }
        }
    }

    private static int anchorX(AegisConfig.LocatorSettings cfg, int width) {
        String anchor = cfg.anchor == null ? "VANILLA" : cfg.anchor;
        return switch (anchor) {
            case "TOP_LEFT", "BOTTOM_LEFT" -> 10;
            case "TOP_RIGHT" -> width - WIDTH - 10;
            case "CUSTOM" -> (int) Math.round((width - WIDTH) * cfg.x);
            default -> (width - WIDTH) / 2;
        };
    }

    private static int anchorY(AegisConfig.LocatorSettings cfg, int height) {
        String anchor = cfg.anchor == null ? "VANILLA" : cfg.anchor;
        return switch (anchor) {
            case "TOP", "TOP_LEFT", "TOP_RIGHT" -> 10;
            case "BOTTOM_LEFT" -> height - 29;
            case "CUSTOM" -> (int) Math.round(height * cfg.y);
            default -> height - 29;
        };
    }

    private static int playerColor(PlayerEntity player) {
        float hue = (player.getUuid().hashCode() & 0xFFFF) / 65535.0F;
        int rgb = java.awt.Color.HSBtoRGB(hue, 0.65F, 1.0F) & 0xFFFFFF;
        return 0xE0000000 | rgb;
    }
}
