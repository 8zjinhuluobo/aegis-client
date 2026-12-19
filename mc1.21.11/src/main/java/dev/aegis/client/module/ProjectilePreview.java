package dev.aegis.client.module;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 投掷物落点预览：完全在客户端模拟抛物线，再把世界坐标投影到 HUD。
 * 不发送任何数据包，也不依赖服务端。
 */
public final class ProjectilePreview {
    private static int lastPointCount;
    private static boolean lastHasLanding;
    private static int[] lastFirstScreen;
    private static int[] lastLastScreen;

    private ProjectilePreview() {
    }

    public static int lastPointCount() {
        return lastPointCount;
    }

    public static boolean lastHasLanding() {
        return lastHasLanding;
    }

    /** 供开发自测使用：第一个/最后一个成功投影到屏幕的点。 */
    public static int[] lastFirstScreen() {
        return lastFirstScreen == null ? null : lastFirstScreen.clone();
    }

    public static int[] lastLastScreen() {
        return lastLastScreen == null ? null : lastLastScreen.clone();
    }

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        lastPointCount = 0;
        lastHasLanding = false;
        lastFirstScreen = null;
        lastLastScreen = null;

        AegisConfig.ProjectileSettings cfg = AegisConfig.get().projectile;
        if (!cfg.enabled || mc.player == null || mc.world == null || mc.currentScreen != null
                || mc.options.hudHidden) {
            return;
        }

        PlayerEntity player = mc.player;
        ItemStack stack = player.getMainHandStack();
        Launch launch = launchFor(stack);
        if (launch == null) {
            return;
        }

        Simulation sim = simulate(mc, player, launch, cfg.maxTicks);
        if (sim.points.size() < 2) {
            return;
        }
        lastPointCount = sim.points.size();
        lastHasLanding = sim.landing != null;

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();
        // Camera#getRotation 是“相机局部 -> 世界”的旋转；投影需要它的逆。
        Quaternionf inverseRotation = new Quaternionf(camera.getRotation()).conjugate();
        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        float fov = (float) Math.toRadians(mc.options.getFov().getValue());
        float scale = (height / 2.0F) / (float) Math.tan(fov / 2.0F);
        int rgb = cfg.color & 0xFFFFFF;

        int total = sim.points.size();
        for (int i = 0; i < total; i++) {
            int[] screen = project(sim.points.get(i), cameraPos, inverseRotation, width, height, scale);
            if (screen == null) {
                continue;
            }
            if (lastFirstScreen == null) {
                lastFirstScreen = screen;
            }
            lastLastScreen = screen;

            int alpha = 220 - (i * 150 / Math.max(1, total));
            alpha = Math.max(45, alpha);
            int color = (alpha << 24) | rgb;
            int size = i % 4 == 0 ? 1 : 0;
            context.fill(screen[0] - size, screen[1] - size,
                    screen[0] + size + 1, screen[1] + size + 1, color);
        }

        if (sim.landing != null) {
            int[] screen = project(sim.landing, cameraPos, inverseRotation, width, height, scale);
            if (screen != null) {
                lastLastScreen = screen;
                drawLanding(context, screen[0], screen[1], rgb);
            }
        }
    }

    private static void drawLanding(DrawContext context, int x, int y, int rgb) {
        int solid = 0xE8000000 | rgb;
        int translucent = 0x50000000 | rgb;
        context.fill(x - 6, y, x + 7, y + 1, solid);
        context.fill(x, y - 6, x + 1, y + 7, solid);
        context.fill(x - 2, y - 2, x + 3, y + 3, translucent);
        context.fill(x - 1, y - 1, x + 2, y + 2, solid);
    }

    private static Simulation simulate(MinecraftClient mc, PlayerEntity player, Launch launch, int maxTicks) {
        World world = mc.world;
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d pos = player.getEyePos().add(look.multiply(0.1D));
        Vec3d velocity = look.multiply(launch.speed);
        List<Vec3d> points = new ArrayList<>();
        points.add(pos);
        Vec3d landing = null;

        int ticks = Math.max(20, Math.min(400, maxTicks));
        for (int tick = 0; tick < ticks; tick++) {
            // 与 Minecraft 投射物每 tick 的顺序一致：先阻力，再重力，再位移。
            velocity = velocity.multiply(launch.drag);
            velocity = velocity.add(0.0D, -launch.gravity, 0.0D);
            Vec3d next = pos.add(velocity);

            HitResult hit = world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
            if (hit.getType() != HitResult.Type.MISS) {
                landing = hit.getPos();
                points.add(landing);
                break;
            }

            pos = next;
            points.add(pos);

            if (pos.y < world.getBottomY() - 32) {
                landing = pos;
                break;
            }
        }
        return new Simulation(points, landing);
    }

    private static Launch launchFor(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG) || stack.isOf(Items.ENDER_PEARL)
                || stack.isOf(Items.EXPERIENCE_BOTTLE)) {
            return new Launch(1.5D, 0.03D, 0.99D);
        }
        if (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION)) {
            return new Launch(0.5D, 0.05D, 0.99D);
        }
        if (stack.isOf(Items.TRIDENT)) {
            return new Launch(2.5D, 0.05D, 0.99D);
        }
        if (stack.isOf(Items.WIND_CHARGE)) {
            return new Launch(1.5D, 0.0D, 0.99D);
        }
        return null;
    }

    /**
     * 世界点 -> 屏幕点。返回 GUI 缩放后的坐标；在相机后方时返回 null。
     */
    private static int[] project(Vec3d point, Vec3d cameraPos, Quaternionf inverseRotation,
                                 int width, int height, float scale) {
        Vector3f p = new Vector3f((float) (point.x - cameraPos.x),
                (float) (point.y - cameraPos.y), (float) (point.z - cameraPos.z));
        p.rotate(inverseRotation);
        if (p.z() > -0.05F) {
            return null;
        }
        float x = width / 2.0F + (p.x() / -p.z()) * scale;
        float y = height / 2.0F - (p.y() / -p.z()) * scale;
        if (x < -2000 || x > width + 2000 || y < -2000 || y > height + 2000) {
            return null;
        }
        return new int[]{Math.round(x), Math.round(y)};
    }

    private record Launch(double speed, double gravity, double drag) {
    }

    private record Simulation(List<Vec3d> points, Vec3d landing) {
    }
}
