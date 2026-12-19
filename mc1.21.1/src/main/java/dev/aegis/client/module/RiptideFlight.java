package dev.aegis.client.module;

import dev.aegis.client.AegisClient;
import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.util.InvUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 水桶 + 激流三叉戟飞行（纯客户端、无服务端依赖）。
 *
 * 全部动作都通过"低头/抬头 + 模拟按住右键"完成，和真人操作走同一条原版输入链路，
 * 避免手搓 BlockHitResult / interactItem 被客户端判定失败。
 *
 * 流程：低头 -> 脚下放水（水桶变空桶）-> 切三叉戟 -> 抬头按住右键蓄力 -> 松手起飞
 *      -> 落地/落水后低头用空桶把水收回（空桶变回水桶）。
 */
public final class RiptideFlight {
    private static final int IDLE = 0;
    private static final int AIM_PLACE = 1;
    private static final int USE_PLACE = 2;
    private static final int VERIFY_PLACE = 3;
    private static final int CHARGE = 4;
    private static final int AIM_PICKUP = 5;
    private static final int USE_PICKUP = 6;
    private static final int VERIFY_PICKUP = 7;

    private static final float AIM_DOWN_PITCH = 88.0F;
    private static final float AIM_UP_PITCH = -70.0F;
    private static final int MAX_CHARGE_TICKS = 12;
    private static final int WATER_TIMEOUT = 20 * 40;
    private static final double WATER_PICKUP_RANGE = 6.0D;

    private static int step = IDLE;
    private static int stepTicks;
    private static int cooldown;
    private static BlockPos placedWater;
    private static int waterTicks;
    private static boolean launched;
    private static boolean useSimulated;

    private RiptideFlight() {
    }

    public static void reset() {
        step = IDLE;
        stepTicks = 0;
        cooldown = 0;
        placedWater = null;
        waterTicks = 0;
        launched = false;
        releaseUse(MinecraftClient.getInstance());
    }

    public static void tick(MinecraftClient mc) {
        AegisConfig.RiptideSettings cfg = AegisConfig.get().riptide;
        if (!cfg.enabled) {
            reset();
            return;
        }
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (player.isFallFlying() || player.isSpectator() || player.getAbilities().flying) {
            reset();
            return;
        }
        if (cooldown > 0) {
            cooldown--;
        }

        switch (step) {
            case AIM_PLACE -> {
                player.setPitch(AIM_DOWN_PITCH);
                if (++stepTicks >= 2) {
                    pressUse(mc);
                    moveTo(USE_PLACE);
                }
            }
            case USE_PLACE -> {
                if (++stepTicks >= 2) {
                    releaseUse(mc);
                    moveTo(VERIFY_PLACE);
                }
            }
            case VERIFY_PLACE -> {
                BlockPos feet = player.getBlockPos();
                if (player.getEntityWorld().getFluidState(feet).isIn(FluidTags.WATER)) {
                    placedWater = feet;
                    waterTicks = 0;
                    launched = false;
                    cooldown = 2;
                    debug("water placed at " + feet);
                } else {
                    debug("place failed at " + feet);
                    cooldown = 10;
                }
                moveTo(IDLE);
            }
            case CHARGE -> {
                player.setPitch(AIM_UP_PITCH);
                stepTicks++;
                if (stepTicks >= MAX_CHARGE_TICKS) {
                    releaseUse(mc);
                    launched = true;
                    cooldown = 8;
                    debug("released riptide after " + stepTicks + " ticks");
                    moveTo(IDLE);
                }
            }
            case AIM_PICKUP -> {
                player.setPitch(AIM_DOWN_PITCH);
                if (++stepTicks >= 2) {
                    pressUse(mc);
                    moveTo(USE_PICKUP);
                }
            }
            case USE_PICKUP -> {
                if (++stepTicks >= 2) {
                    releaseUse(mc);
                    moveTo(VERIFY_PICKUP);
                }
            }
            case VERIFY_PICKUP -> {
                boolean gotIt = InvUtil.findHotbar(player, stack -> stack.isOf(Items.WATER_BUCKET)) >= 0;
                if (gotIt) {
                    debug("water picked back up");
                    placedWater = null;
                    launched = false;
                } else {
                    debug("pickup failed at " + placedWater);
                }
                cooldown = 6;
                moveTo(IDLE);
            }
            default -> idle(mc, player, cfg);
        }
    }

    private static void idle(MinecraftClient mc, ClientPlayerEntity player, AegisConfig.RiptideSettings cfg) {
        if (cooldown > 0) {
            return;
        }
        boolean wet = player.isTouchingWaterOrRain();
        boolean grounded = player.isOnGround() || player.getVelocity().y < 0.18D;

        // 1) 飞完落地：先用空桶把水收回来。
        if (launched && placedWater != null && canPickupWater(player)) {
            int emptySlot = InvUtil.findHotbar(player, stack -> stack.isOf(Items.BUCKET));
            if (emptySlot >= 0) {
                player.getInventory().selectedSlot = emptySlot;
                moveTo(AIM_PICKUP);
                return;
            }
        }

        // 2) 干燥地面：放水。
        if (!wet && grounded && cfg.autoWater && canPlaceWater(player)) {
            int bucketSlot = InvUtil.findHotbar(player, stack -> stack.isOf(Items.WATER_BUCKET));
            if (bucketSlot >= 0 && player.getInventory().selectedSlot != bucketSlot) {
                player.getInventory().selectedSlot = bucketSlot;
                cooldown = 2;
                return;
            }
            if (bucketSlot >= 0) {
                moveTo(AIM_PLACE);
                return;
            }
        }

        // 3) 在水里：抬头用激流三叉戟。
        if (!wet) {
            return;
        }
        int tridentSlot = InvUtil.findHotbar(player, InvUtil::isRiptideTrident);
        if (tridentSlot < 0) {
            return;
        }
        if (player.getInventory().selectedSlot != tridentSlot) {
            player.getInventory().selectedSlot = tridentSlot;
            cooldown = 2;
            debug("switch to trident slot " + tridentSlot);
            return;
        }
        if (!mc.options.useKey.isPressed()) {
            player.setPitch(AIM_UP_PITCH);
            pressUse(mc);
            moveTo(CHARGE);
            debug("start charging");
        }
    }

    private static boolean canPlaceWater(ClientPlayerEntity player) {
        World world = player.getEntityWorld();
        BlockPos feet = player.getBlockPos();
        BlockPos floor = feet.down();
        if (world.getBlockState(floor).getCollisionShape(world, floor).isEmpty()) {
            return false;
        }
        BlockState atFeet = world.getBlockState(feet);
        return atFeet.isAir() || atFeet.isReplaceable();
    }

    private static boolean canPickupWater(ClientPlayerEntity player) {
        waterTicks++;
        if (waterTicks > WATER_TIMEOUT) {
            placedWater = null;
            return false;
        }
        if (!player.isOnGround() && !player.isTouchingWaterOrRain()) {
            return false;
        }
        if (!player.getEntityWorld().getFluidState(placedWater).isIn(FluidTags.WATER)) {
            placedWater = null;
            return false;
        }
        return player.getPos().squaredDistanceTo(Vec3d.ofCenter(placedWater)) <= WATER_PICKUP_RANGE * WATER_PICKUP_RANGE;
    }

    private static void pressUse(MinecraftClient mc) {
        if (!useSimulated) {
            mc.options.useKey.setPressed(true);
            useSimulated = true;
        }
    }

    private static void releaseUse(MinecraftClient mc) {
        if (useSimulated && mc != null) {
            mc.options.useKey.setPressed(false);
            useSimulated = false;
        }
    }

    private static void moveTo(int next) {
        step = next;
        stepTicks = 0;
    }

    private static void debug(String message) {
        if (Boolean.getBoolean("aegis.debug")) {
            AegisClient.LOGGER.info("[Riptide] {}", message);
        }
    }
}
