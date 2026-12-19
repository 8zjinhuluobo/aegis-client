package dev.aegis.client.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtil {
    private RotationUtil() {
    }

    public static void lookAt(PlayerEntity player, Vec3d target) {
        Vec3d eye = player.getEyePos();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) (-(MathHelper.atan2(dy, horizontal) * 180.0 / Math.PI));
        player.setYaw(yaw);
        player.setPitch(MathHelper.clamp(pitch, -90.0F, 90.0F));
    }

    public static boolean isLookingAt(PlayerEntity player, Entity target, double minDot) {
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d to = target.getBoundingBox().getCenter().subtract(player.getEyePos());
        if (to.lengthSquared() < 1.0E-4) {
            return true;
        }
        return look.dotProduct(to.normalize()) >= minDot;
    }
}
