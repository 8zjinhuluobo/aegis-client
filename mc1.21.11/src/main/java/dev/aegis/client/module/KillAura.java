package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.util.InvUtil;
import dev.aegis.client.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;

public final class KillAura {
    private static Entity target;
    private static int rotationTicks;
    private static long lastAttack;

    private KillAura() {
    }

    public static void reset() {
        target = null;
        rotationTicks = 0;
    }

    public static void tick(MinecraftClient mc) {
        AegisConfig.KillAuraSettings cfg = AegisConfig.get().killAura;
        if (!cfg.enabled) {
            reset();
            return;
        }
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (player.isDead() || player.getHealth() <= 0.0F || player.isSpectator()) {
            return;
        }
        if (player.isUsingItem()) {
            target = null;
            return;
        }
        if (cfg.onlyWeapon && !InvUtil.isWeapon(player.getMainHandStack())) {
            target = null;
            return;
        }

        // 隔墙档：自定义格数内无视视线，直接攻击，完全不改变视角。
        if (cfg.wallAttack) {
            Entity wallTarget = findTarget(mc, player, cfg.wallRange, cfg.players, cfg.mobs, false);
            if (wallTarget != null) {
                target = null;
                rotationTicks = 0;
                tryAttack(mc, player, wallTarget, cfg.wallRange, cfg.cps);
                return;
            }
        }

        // 常规档：只打视野内目标，先转头再攻击。
        Entity best = findTarget(mc, player, cfg.range, cfg.players, cfg.mobs, true);
        if (best == null) {
            target = null;
            rotationTicks = 0;
            return;
        }
        if (best != target) {
            target = best;
            rotationTicks = 0;
        }

        RotationUtil.lookAt(player, best.getBoundingBox().getCenter());
        rotationTicks++;

        // Give the rotation one tick to reach the server before attacking.
        if (rotationTicks < 2) {
            return;
        }
        tryAttack(mc, player, best, cfg.range, cfg.cps);
    }

    private static boolean tryAttack(MinecraftClient mc, ClientPlayerEntity player, Entity best,
                                     double range, double cps) {
        if (player.getAttackCooldownProgress(0.0F) < 0.9F) {
            return false;
        }
        long now = System.currentTimeMillis();
        long interval = (long) (1000.0D / Math.max(1.0D, cps));
        if (now - lastAttack < interval) {
            return false;
        }
        if (player.squaredDistanceTo(best) > range * range) {
            return false;
        }
        mc.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
        return true;
    }

    private static Entity findTarget(MinecraftClient mc, ClientPlayerEntity player, double range,
                                     boolean attackPlayers, boolean attackMobs, boolean requireVisibility) {
        Entity best = null;
        double bestDistance = range * range;
        Box search = player.getBoundingBox().expand(range + 1.0D);
        for (Entity entity : mc.world.getOtherEntities(player, search)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (entity == player || entity.isSpectator() || entity instanceof ArmorStandEntity) {
                continue;
            }
            if (entity instanceof PlayerEntity other) {
                if (!attackPlayers || other.isCreative() || other.isSpectator()) {
                    continue;
                }
            } else if (!attackMobs) {
                continue;
            }
            double distance = player.squaredDistanceTo(entity);
            if (distance > bestDistance) {
                continue;
            }
            if (requireVisibility && !player.canSee(entity)) {
                continue;
            }
            best = entity;
            bestDistance = distance;
        }
        return best;
    }
}
