package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.util.InvUtil;
import dev.aegis.client.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public final class ElytraSwap {
    private static boolean swapped;
    private static int quietTicks;
    private static int swapGrace;

    private ElytraSwap() {
    }

    public static void reset() {
        swapped = false;
        quietTicks = 0;
        swapGrace = 0;
    }

    public static void tick(MinecraftClient mc) {
        AegisConfig.ElytraSwapSettings cfg = AegisConfig.get().elytraSwap;
        if (!cfg.enabled) {
            reset();
            return;
        }
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (player.isSpectator()) {
            return;
        }

        if (swapped) {
            if (swapGrace > 0) {
                swapGrace--;
            } else {
                ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
                if (!InvUtil.isChestplate(chest)) {
                    // user changed their chest slot manually
                    swapped = false;
                    quietTicks = 0;
                }
            }
        }

        if (player.isFallFlying() && isWeaponHeld(player, cfg.weapon)) {
            LivingEntity target = findTarget(mc, player, cfg.range);
            if (target != null
                    && player.getVelocity().y < 0.08D
                    && RotationUtil.isLookingAt(player, target, 0.42D)
                    && InvUtil.isElytra(player.getEquippedStack(EquipmentSlot.CHEST))) {
                if (InvUtil.swapElytraToChestplate(player)) {
                    // Explicitly cancel the fall-flying state, otherwise the server can keep the
                    // player gliding for a moment even after the chest slot changed.
                    player.stopFallFlying();
                    swapped = true;
                    quietTicks = 0;
                    swapGrace = 12;
                }
            }
        }

        if (swapped) {
            LivingEntity nearby = findTarget(mc, player, cfg.range * 1.25D);
            if (nearby == null) {
                quietTicks++;
            } else {
                quietTicks = 0;
            }
            boolean grounded = player.isOnGround() || player.isTouchingWater() || player.getAbilities().flying;
            if (cfg.swapBack && quietTicks > cfg.delayTicks && !player.isFallFlying() && grounded) {
                if (InvUtil.isChestplate(player.getEquippedStack(EquipmentSlot.CHEST))
                        && InvUtil.swapChestplateToElytra(player)) {
                    swapped = false;
                    quietTicks = 0;
                }
            }
        }
    }

    private static boolean isWeaponHeld(PlayerEntity player, String mode) {
        ItemStack stack = player.getMainHandStack();
        boolean mace = stack.isOf(Items.MACE);
        boolean trident = stack.isOf(Items.TRIDENT);
        return switch (mode == null ? "BOTH" : mode) {
            case "MACE" -> mace;
            case "TRIDENT" -> trident;
            default -> mace || trident;
        };
    }

    private static LivingEntity findTarget(MinecraftClient mc, ClientPlayerEntity player, double range) {
        LivingEntity best = null;
        double bestDistance = range * range;
        Vec3d eye = player.getEyePos();
        for (var entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (entity == player || entity.isSpectator() || entity instanceof ArmorStandEntity) {
                continue;
            }
            double distance = eye.squaredDistanceTo(entity.getBoundingBox().getCenter());
            if (distance > bestDistance) {
                continue;
            }
            best = living;
            bestDistance = distance;
        }
        return best;
    }
}
