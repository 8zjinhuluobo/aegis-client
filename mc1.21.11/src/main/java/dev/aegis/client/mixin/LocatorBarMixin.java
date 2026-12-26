package dev.aegis.client.mixin;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.gui.hud.bar.Bar;
import net.minecraft.client.gui.hud.bar.LocatorBar;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.21.11 原生已有玩家定位条（Locator Bar），这里只改它的位置，不重复绘制。
 */
@Mixin(LocatorBar.class)
public abstract class LocatorBarMixin implements Bar {
    @Override
    public int getCenterX(Window window) {
        AegisConfig.LocatorSettings cfg = AegisConfig.get().locator;
        int width = window.getScaledWidth();
        int vanilla = (width - Bar.WIDTH) / 2;
        String anchor = cfg.anchor == null ? "VANILLA" : cfg.anchor;
        int x = switch (anchor) {
            case "TOP", "TOP_RIGHT", "TOP_LEFT" -> "TOP_LEFT".equals(anchor) ? 10
                    : "TOP_RIGHT".equals(anchor) ? width - Bar.WIDTH - 10 : vanilla;
            case "BOTTOM_LEFT" -> 10;
            case "CUSTOM" -> (int) Math.round((width - Bar.WIDTH) * cfg.x);
            default -> vanilla;
        };
        return Math.max(0, Math.min(width - Bar.WIDTH, x));
    }

    @Override
    public int getCenterY(Window window) {
        AegisConfig.LocatorSettings cfg = AegisConfig.get().locator;
        int height = window.getScaledHeight();
        String anchor = cfg.anchor == null ? "VANILLA" : cfg.anchor;
        int y = switch (anchor) {
            case "TOP", "TOP_LEFT", "TOP_RIGHT" -> 10;
            case "CUSTOM" -> (int) Math.round(height * cfg.y);
            default -> height - 29;
        };
        return Math.max(0, Math.min(height - Bar.HEIGHT, y));
    }
}
