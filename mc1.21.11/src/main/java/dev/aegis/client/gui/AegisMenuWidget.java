package dev.aegis.client.gui;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public class AegisMenuWidget extends ClickableWidget {
    private static final int WIDTH = 178;
    private static final int HEIGHT = 128;
    private static final int TITLE_HEIGHT = 20;
    private static final int ROW_HEIGHT = 17;
    private static final int ROW_START = 24;

    private final GameMenuScreen screen;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public AegisMenuWidget(GameMenuScreen screen) {
        super(0, 0, WIDTH, HEIGHT, Text.empty());
        this.screen = screen;
        this.setWidth(WIDTH);
        this.setHeight(HEIGHT);
        this.applyPosition();
    }

    private void applyPosition() {
        AegisConfig.MenuSettings menu = AegisConfig.get().menu;
        int sw = Math.max(1, screen.width);
        int sh = Math.max(1, screen.height);
        int x;
        if ("RIGHT".equalsIgnoreCase(menu.anchor)) {
            x = sw - WIDTH - 8;
        } else if ("CUSTOM".equalsIgnoreCase(menu.anchor)) {
            x = (int) Math.round(menu.x * sw);
        } else {
            x = 8;
        }
        int y = (int) Math.round(menu.y * sh);
        this.setX(clamp(x, 0, Math.max(0, sw - WIDTH)));
        this.setY(clamp(y, 0, Math.max(0, sh - HEIGHT)));
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = getX();
        int y = getY();
        int right = x + WIDTH;
        int bottom = y + HEIGHT;

        context.fill(x, y, right, bottom, 0xE812151B);
        context.fill(x, y, right, y + TITLE_HEIGHT, 0xFF1B2230);
        context.fill(x, y + TITLE_HEIGHT, right, y + TITLE_HEIGHT + 1, 0xFF37C6DC);
        drawBorder(context, x, y, right - x, bottom - y, 0xFF3A4553);

        context.drawTextWithShadow(mc.textRenderer, Text.literal("AEGIS 客户端"), x + 8, y + 6, 0xFF79E6F2);
        context.drawTextWithShadow(mc.textRenderer, Text.literal("v1.0"), right - 26, y + 6, 0xFF67788C);

        AegisConfig cfg = AegisConfig.get();
        drawRow(context, mc, 0, "杀戮光环", cfg.killAura.enabled, x, y, mouseX, mouseY);
        drawRow(context, mc, 1, "水桶激流", cfg.riptide.enabled, x, y, mouseX, mouseY);
        drawRow(context, mc, 2, "鞘翅换甲", cfg.elytraSwap.enabled, x, y, mouseX, mouseY);
        drawRow(context, mc, 3, "基岩搭路", cfg.scaffold.enabled, x, y, mouseX, mouseY);

        int dividerY = y + ROW_START + 4 * ROW_HEIGHT + 2;
        context.fill(x + 6, dividerY, right - 6, dividerY + 1, 0xFF2B3442);

        int settingsY = dividerY + 4;
        boolean hoveredSettings = mouseX >= x && mouseX < right && mouseY >= settingsY && mouseY < settingsY + ROW_HEIGHT;
        if (hoveredSettings) {
            context.fill(x + 3, settingsY, right - 3, settingsY + ROW_HEIGHT, 0x3337C6DC);
        }
        context.drawTextWithShadow(mc.textRenderer, Text.literal("详细设置…"), x + 10, settingsY + 4, hoveredSettings ? 0xFFFFFFFF : 0xFFCBD3DF);
        context.drawTextWithShadow(mc.textRenderer, Text.literal(">"), right - 14, settingsY + 4, 0xFF7D8A9C);

        context.drawTextWithShadow(mc.textRenderer, Text.literal("拖动标题栏移动"), x + 8, bottom - 12, 0xFF5E6B7C);
    }

    private void drawRow(DrawContext context, MinecraftClient mc, int index, String label, boolean enabled, int x, int y, int mouseX, int mouseY) {
        int rowY = y + ROW_START + index * ROW_HEIGHT;
        int right = x + WIDTH;
        boolean hovered = mouseX >= x && mouseX < right && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
        if (hovered) {
            context.fill(x + 3, rowY, right - 3, rowY + ROW_HEIGHT, 0x22FFFFFF);
        }
        context.drawTextWithShadow(mc.textRenderer, Text.literal(label), x + 10, rowY + 4, 0xFFD8E0EA);
        String state = enabled ? "开" : "关";
        int color = enabled ? 0xFF5FE3A1 : 0xFF7C8797;
        context.drawTextWithShadow(mc.textRenderer, Text.literal(state), right - 12 - mc.textRenderer.getWidth(state), rowY + 4, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0 || !isMouseOver(mouseX, mouseY)) {
            return false;
        }
        int x = getX();
        int y = getY();
        if (mouseY < y + TITLE_HEIGHT) {
            dragging = true;
            dragOffsetX = mouseX - x;
            dragOffsetY = mouseY - y;
            return true;
        }

        int row = (int) ((mouseY - (y + ROW_START)) / ROW_HEIGHT);
        if (mouseY >= y + ROW_START && row >= 0 && row < 4) {
            AegisConfig cfg = AegisConfig.get();
            switch (row) {
                case 0 -> cfg.killAura.enabled = !cfg.killAura.enabled;
                case 1 -> cfg.riptide.enabled = !cfg.riptide.enabled;
                case 2 -> cfg.elytraSwap.enabled = !cfg.elytraSwap.enabled;
                case 3 -> cfg.scaffold.enabled = !cfg.scaffold.enabled;
                default -> {
                }
            }
            AegisConfig.save();
            return true;
        }

        int dividerY = y + ROW_START + 4 * ROW_HEIGHT + 2;
        int settingsY = dividerY + 4;
        if (mouseY >= settingsY && mouseY < settingsY + ROW_HEIGHT) {
            MinecraftClient.getInstance().setScreen(new AegisConfigScreen(screen));
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging) {
            int newX = (int) Math.round(click.x() - dragOffsetX);
            int newY = (int) Math.round(click.y() - dragOffsetY);
            setX(clamp(newX, 0, Math.max(0, screen.width - WIDTH)));
            setY(clamp(newY, 0, Math.max(0, screen.height - HEIGHT)));
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging) {
            dragging = false;
            AegisConfig.MenuSettings menu = AegisConfig.get().menu;
            menu.anchor = "CUSTOM";
            menu.x = (double) getX() / Math.max(1, screen.width);
            menu.y = (double) getY() / Math.max(1, screen.height);
            AegisConfig.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + WIDTH
                && mouseY >= getY() && mouseY < getY() + HEIGHT;
    }

    private static void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
