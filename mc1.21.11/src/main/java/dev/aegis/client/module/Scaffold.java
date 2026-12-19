package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.util.InvUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class Scaffold {
    private static int delay;

    private Scaffold() {
    }

    public static void reset() {
        delay = 0;
    }

    public static void tick(MinecraftClient mc) {
        AegisConfig.ScaffoldSettings cfg = AegisConfig.get().scaffold;
        if (!cfg.enabled) {
            reset();
            return;
        }
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (player.isGliding() || player.getAbilities().flying || player.isTouchingWater() || player.isUsingItem()) {
            return;
        }
        if (delay > 0) {
            delay--;
            return;
        }

        BlockPos target = player.getBlockPos().down();
        BlockState targetState = mc.world.getBlockState(target);
        if (!targetState.isReplaceable() || !targetState.getFluidState().isEmpty()) {
            return;
        }

        int slot = InvUtil.isBlock(player.getMainHandStack())
                ? player.getInventory().getSelectedSlot()
                : InvUtil.findHotbar(player, InvUtil::isBlock);
        if (slot < 0) {
            return;
        }
        if (!InvUtil.ensureSelected(player, slot)) {
            delay = 1;
            return;
        }

        BlockHitResult hit = findPlacement(mc, target, player);
        if (hit == null) {
            return;
        }
        mc.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
        player.swingHand(Hand.MAIN_HAND);
        delay = (int) Math.max(0, cfg.delayTicks);
    }

    private static BlockHitResult findPlacement(MinecraftClient mc, BlockPos target, ClientPlayerEntity player) {
        Vec3d eye = player.getEyePos();
        BlockHitResult best = null;
        double bestScore = -Double.MAX_VALUE;
        for (Direction direction : Direction.values()) {
            if (direction == Direction.UP) {
                continue;
            }
            BlockPos neighbor = target.offset(direction);
            BlockState state = mc.world.getBlockState(neighbor);
            if (state.isAir() || state.isReplaceable()) {
                continue;
            }
            if (state.getCollisionShape(mc.world, neighbor).isEmpty()) {
                continue;
            }
            Vec3d hitPos = Vec3d.ofCenter(neighbor).add(Vec3d.of(direction.getOpposite().getVector()).multiply(0.5D));
            double distance = eye.squaredDistanceTo(hitPos);
            if (distance > 20.25D) {
                continue;
            }
            double score = -distance;
            if (score > bestScore) {
                bestScore = score;
                best = new BlockHitResult(hitPos, direction.getOpposite(), neighbor, false);
            }
        }
        return best;
    }
}
