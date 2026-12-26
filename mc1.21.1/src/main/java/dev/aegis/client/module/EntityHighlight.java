package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** 自选生物实体高光边线（纯客户端）。 */
public final class EntityHighlight {
    private static String cachedRaw;
    private static Set<String> cachedIds = Set.of();

    private EntityHighlight() {
    }

    public static boolean shouldGlow(Entity entity) {
        AegisConfig.HighlightSettings cfg = AegisConfig.get().highlight;
        if (!cfg.enabled || entity == null || entity.isRemoved()) {
            return false;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && entity == mc.player) {
            return false;
        }
        EntityType<?> type = entity.getType();
        if (type == EntityType.PLAYER) {
            return false;
        }
        return ids().contains(EntityType.getId(type).toString());
    }

    public static int color() {
        return AegisConfig.get().highlight.color & 0xFFFFFF;
    }

    public static Set<String> ids() {
        String raw = AegisConfig.get().highlight.entities;
        if (raw == null) {
            raw = "";
        }
        if (!raw.equals(cachedRaw)) {
            cachedRaw = raw;
            Set<String> parsed = new LinkedHashSet<>();
            for (String part : raw.split("[,;\\s]+")) {
                String id = part.trim().toLowerCase();
                if (!id.isEmpty()) {
                    parsed.add(id);
                }
            }
            cachedIds = parsed;
        }
        return cachedIds;
    }

    public static void invalidate() {
        cachedRaw = null;
        cachedIds = Set.of();
    }

    /** 把准星指向的生物 ID 追加到列表，返回是否新增。 */
    public static boolean addLookingAt(MinecraftClient mc) {
        if (mc.crosshairTarget instanceof EntityHitResult hit) {
            Identifier id = EntityType.getId(hit.getEntity().getType());
            return add(id.toString());
        }
        return false;
    }

    public static boolean add(String id) {
        String normalized = id == null ? "" : id.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return false;
        }
        Set<String> current = new LinkedHashSet<>(ids());
        if (!current.add(normalized)) {
            return false;
        }
        AegisConfig.get().highlight.entities = String.join(",", current);
        AegisConfig.get().highlight.enabled = true;
        invalidate();
        AegisConfig.save();
        return true;
    }

    public static void clear() {
        AegisConfig.get().highlight.entities = "";
        invalidate();
        AegisConfig.save();
    }

    public static String joinIds(String... ids) {
        return String.join(",", Arrays.asList(ids));
    }
}
