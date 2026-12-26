package dev.aegis.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.aegis.client.AegisClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AegisConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static AegisConfig instance = new AegisConfig();

    public KillAuraSettings killAura = new KillAuraSettings();
    public RiptideSettings riptide = new RiptideSettings();
    public ElytraSwapSettings elytraSwap = new ElytraSwapSettings();
    public ScaffoldSettings scaffold = new ScaffoldSettings();
    public HighlightSettings highlight = new HighlightSettings();
    public LocatorSettings locator = new LocatorSettings();
    public ProjectileSettings projectile = new ProjectileSettings();
    public MenuSettings menu = new MenuSettings();

    public static AegisConfig get() {
        return instance;
    }

    public static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("aegis-client.json");
    }

    public static void load() {
        Path path = path();
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                AegisConfig loaded = GSON.fromJson(json, AegisConfig.class);
                if (loaded != null) {
                    instance = loaded.normalized();
                }
            } catch (Exception e) {
                AegisClient.LOGGER.warn("Failed to read config, using defaults", e);
            }
        }
        save();
    }

    public static void save() {
        try {
            Path path = path();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException e) {
            AegisClient.LOGGER.warn("Failed to save config", e);
        }
    }

    private AegisConfig normalized() {
        if (killAura == null) killAura = new KillAuraSettings();
        if (riptide == null) riptide = new RiptideSettings();
        if (elytraSwap == null) elytraSwap = new ElytraSwapSettings();
        if (scaffold == null) scaffold = new ScaffoldSettings();
        if (highlight == null) highlight = new HighlightSettings();
        if (locator == null) locator = new LocatorSettings();
        if (projectile == null) projectile = new ProjectileSettings();
        if (menu == null) menu = new MenuSettings();
        killAura.range = clamp(killAura.range, 2.0, 6.0);
        killAura.wallRange = clamp(killAura.wallRange, 1.0, 6.0);
        killAura.cps = clamp(killAura.cps, 1.0, 20.0);
        elytraSwap.delayTicks = (int) clamp(elytraSwap.delayTicks, 0, 200);
        locator.x = clamp(locator.x, 0, 1);
        locator.y = clamp(locator.y, 0, 1);
        projectile.maxTicks = (int) clamp(projectile.maxTicks, 40, 300);
        menu.x = clamp(menu.x, 0, 1);
        menu.y = clamp(menu.y, 0, 1);
        menu.scale = clamp(menu.scale, 0.75, 1.5);
        return this;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    public static class KillAuraSettings {
        public boolean enabled = false;
        public double range = 3.2;
        public double cps = 12.0;
        public boolean players = true;
        public boolean mobs = true;
        public boolean onlyWeapon = true;
        /** 打开任意界面（背包/ESC/设置）时杀戮光环继续生效。 */
        public boolean keepOnScreen = true;
        /** 自定义格数内无视视线、不转视角直接攻击。 */
        public boolean wallAttack = false;
        public double wallRange = 3.0;
    }

    public static class RiptideSettings {
        public boolean enabled = false;
        public boolean autoWater = true;
    }

    public static class ElytraSwapSettings {
        public boolean enabled = false;
        public double range = 4.0;
        public String weapon = "BOTH";
        public boolean swapBack = true;
        public int delayTicks = 40;
    }

    public static class ScaffoldSettings {
        public boolean enabled = false;
        public double delayTicks = 0.0;
    }

    public static class HighlightSettings {
        public boolean enabled = false;
        /** 逗号分隔的实体 ID，例如 minecraft:zombie,minecraft:skeleton。 */
        public String entities = "minecraft:zombie,minecraft:skeleton,minecraft:creeper";
        /** 边线颜色，0xRRGGBB。 */
        public int color = 0x35E0FF;
    }

    public static class LocatorSettings {
        /** 定位条位置：VANILLA / TOP / TOP_LEFT / TOP_RIGHT / BOTTOM_LEFT / CUSTOM。 */
        public String anchor = "VANILLA";
        public double x = 0.5D;
        public double y = 0.82D;
    }

    public static class ProjectileSettings {
        public boolean enabled = true;
        public int maxTicks = 200;
        public int color = 0x35E0FF;
    }

    public static class MenuSettings {
        public String anchor = "LEFT";
        public double x = 0.02;
        public double y = 0.18;
        public double scale = 1.0;
    }
}
