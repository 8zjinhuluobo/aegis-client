package dev.aegis.client.gui;

import dev.aegis.client.config.AegisConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class AegisConfigScreen extends Screen {
    private static final int TAB_COMBAT = 0;
    private static final int TAB_VISUAL = 1;

    private final Screen parent;
    private final int tab;
    private int left;
    private int top;

    public AegisConfigScreen(Screen parent) {
        this(parent, TAB_COMBAT);
    }

    public AegisConfigScreen(Screen parent, int tab) {
        super(Text.literal("AEGIS 设置"));
        this.parent = parent;
        this.tab = tab;
    }

    @Override
    protected void init() {
        this.left = this.width / 2 - 204;
        this.top = 44;
        AegisConfig cfg = AegisConfig.get();

        addDrawableChild(ButtonWidget.builder(Text.literal((tab == TAB_COMBAT ? "§b● " : "   ") + "战斗与移动"),
                b -> switchTab(TAB_COMBAT)).dimensions(left, 18, 196, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal((tab == TAB_VISUAL ? "§b● " : "   ") + "视觉与界面"),
                b -> switchTab(TAB_VISUAL)).dimensions(left + 212, 18, 196, 20).build());

        if (tab == TAB_COMBAT) {
            initCombat(cfg);
        } else {
            initVisual(cfg);
        }

        String hint = tab == TAB_COMBAT ? "更多视觉功能在“视觉与界面”标签" : "战斗功能在“战斗与移动”标签";
        addDrawableChild(ButtonWidget.builder(Text.literal("完成"), b -> close())
                .dimensions(this.width / 2 - 100, top + 6, 200, 20).build());
        this.hint = hint;
    }

    private String hint;

    private void initCombat(AegisConfig cfg) {
        // 杀戮光环
        addDrawableChild(toggle(left, top + 14, 128, "杀戮光环", () -> cfg.killAura.enabled, v -> cfg.killAura.enabled = v));
        addDrawableChild(new ConfigSlider(left + 136, top + 14, 128, 20, "范围", 2.0D, 6.0D,
                () -> cfg.killAura.range, v -> cfg.killAura.range = v, false));
        addDrawableChild(new ConfigSlider(left + 272, top + 14, 128, 20, "CPS", 1.0D, 20.0D,
                () -> cfg.killAura.cps, v -> cfg.killAura.cps = v, true));
        addDrawableChild(toggle(left, top + 40, 128, "攻击玩家", () -> cfg.killAura.players, v -> cfg.killAura.players = v));
        addDrawableChild(toggle(left + 136, top + 40, 128, "攻击怪物", () -> cfg.killAura.mobs, v -> cfg.killAura.mobs = v));
        addDrawableChild(toggle(left + 272, top + 40, 128, "仅手持武器", () -> cfg.killAura.onlyWeapon, v -> cfg.killAura.onlyWeapon = v));
        addDrawableChild(toggle(left, top + 66, 196, "隔墙攻击（不转视角）", () -> cfg.killAura.wallAttack, v -> cfg.killAura.wallAttack = v));
        addDrawableChild(new ConfigSlider(left + 204, top + 66, 196, 20, "隔墙范围", 1.0D, 6.0D,
                () -> cfg.killAura.wallRange, v -> cfg.killAura.wallRange = v, false));
        addDrawableChild(toggle(left, top + 92, 408, "界面打开时继续攻击（背包/ESC 也照打）",
                () -> cfg.killAura.keepOnScreen, v -> cfg.killAura.keepOnScreen = v));
        top += 116;

        // 水桶激流
        addDrawableChild(toggle(left, top + 14, 196, "水桶激流飞行", () -> cfg.riptide.enabled, v -> cfg.riptide.enabled = v));
        addDrawableChild(toggle(left + 204, top + 14, 196, "自动放水", () -> cfg.riptide.autoWater, v -> cfg.riptide.autoWater = v));
        top += 40;

        // 鞘翅换甲
        addDrawableChild(toggle(left, top + 14, 128, "鞘翅自动换甲", () -> cfg.elytraSwap.enabled, v -> cfg.elytraSwap.enabled = v));
        addDrawableChild(toggle(left + 136, top + 14, 128, "落地自动换回", () -> cfg.elytraSwap.swapBack, v -> cfg.elytraSwap.swapBack = v));
        addDrawableChild(ButtonWidget.builder(weaponText(), button -> {
            cfg.elytraSwap.weapon = switch (cfg.elytraSwap.weapon) {
                case "MACE" -> "TRIDENT";
                case "TRIDENT" -> "BOTH";
                default -> "MACE";
            };
            AegisConfig.save();
            button.setMessage(weaponText());
        }).dimensions(left + 272, top + 14, 128, 20).build());
        addDrawableChild(new ConfigSlider(left, top + 40, 196, 20, "触发距离", 2.0D, 6.0D,
                () -> cfg.elytraSwap.range, v -> cfg.elytraSwap.range = v, false));
        addDrawableChild(new ConfigSlider(left + 204, top + 40, 196, 20, "换回延迟(刻)", 0.0D, 200.0D,
                () -> cfg.elytraSwap.delayTicks, v -> cfg.elytraSwap.delayTicks = (int) Math.round(v), true));
        top += 64;

        // 搭路
        addDrawableChild(toggle(left, top + 14, 196, "基岩版搭路", () -> cfg.scaffold.enabled, v -> cfg.scaffold.enabled = v));
        addDrawableChild(new ConfigSlider(left + 204, top + 14, 196, 20, "放置间隔(刻)", 0.0D, 10.0D,
                () -> cfg.scaffold.delayTicks, v -> cfg.scaffold.delayTicks = v, true));
        top += 40;
    }

    private void initVisual(AegisConfig cfg) {
        // 实体高光
        addDrawableChild(toggle(left, top + 14, 196, "实体高光边线", () -> cfg.highlight.enabled, v -> cfg.highlight.enabled = v));
        addDrawableChild(ButtonWidget.builder(Text.literal("编辑自选生物…"), b -> {
            if (this.client != null) {
                this.client.setScreen(new AegisHighlightScreen(this));
            }
        }).dimensions(left + 204, top + 14, 196, 20).build());
        addDrawableChild(ButtonWidget.builder(colorText(), b -> {
            int[] colors = {0x35E0FF, 0xFF4D4D, 0xFFC83D, 0x54FF7A, 0xFFFFFF};
            int current = cfg.highlight.color;
            int next = colors[0];
            for (int i = 0; i < colors.length; i++) {
                if (colors[i] == current) {
                    next = colors[(i + 1) % colors.length];
                    break;
                }
            }
            cfg.highlight.color = next;
            AegisConfig.save();
            b.setMessage(colorText());
        }).dimensions(left, top + 40, 196, 20).build());
        top += 64;

        // 玩家定位条（1.21.11 原生已有，仅改位置）
        addDrawableChild(ButtonWidget.builder(locatorText(), b -> {
            String[] anchors = {"VANILLA", "TOP", "TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "CUSTOM"};
            String current = cfg.locator.anchor == null ? "VANILLA" : cfg.locator.anchor;
            int index = 0;
            for (int i = 0; i < anchors.length; i++) {
                if (anchors[i].equals(current)) {
                    index = i;
                    break;
                }
            }
            cfg.locator.anchor = anchors[(index + 1) % anchors.length];
            AegisConfig.save();
            b.setMessage(locatorText());
        }).dimensions(left, top + 14, 196, 20).build());
        addDrawableChild(new ConfigSlider(left + 204, top + 14, 196, 20, "自定义 X", 0.0D, 1.0D,
                () -> cfg.locator.x, v -> cfg.locator.x = v, false));
        addDrawableChild(new ConfigSlider(left, top + 40, 196, 20, "自定义 Y", 0.0D, 1.0D,
                () -> cfg.locator.y, v -> cfg.locator.y = v, false));
        addDrawableChild(ButtonWidget.builder(Text.literal("重置定位条"), b -> {
            cfg.locator.anchor = "VANILLA";
            cfg.locator.x = 0.5D;
            cfg.locator.y = 0.82D;
            AegisConfig.save();
        }).dimensions(left + 204, top + 40, 196, 20).build());
        top += 64;

        // 投掷物落点预览
        addDrawableChild(toggle(left, top + 14, 196, "投掷物落点预览",
                () -> cfg.projectile.enabled, v -> cfg.projectile.enabled = v));
        addDrawableChild(new ConfigSlider(left + 204, top + 14, 196, 20, "预览时长(刻)", 40.0D, 300.0D,
                () -> cfg.projectile.maxTicks, v -> cfg.projectile.maxTicks = (int) Math.round(v), true));
        top += 40;

        // 面板位置
        addDrawableChild(ButtonWidget.builder(Text.literal("靠左"), b -> setAnchor("LEFT"))
                .dimensions(left, top + 14, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("靠右"), b -> setAnchor("RIGHT"))
                .dimensions(left + 102, top + 14, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("自由拖动"), b -> setAnchor("CUSTOM"))
                .dimensions(left + 204, top + 14, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("重置位置"), b -> {
            cfg.menu.anchor = "LEFT";
            cfg.menu.x = 0.02D;
            cfg.menu.y = 0.18D;
            AegisConfig.save();
        }).dimensions(left + 306, top + 14, 96, 20).build());
        top += 46;
    }

    private void switchTab(int newTab) {
        if (this.client != null && newTab != this.tab) {
            this.client.setScreen(new AegisConfigScreen(this.parent, newTab));
        }
    }

    private void setAnchor(String anchor) {
        AegisConfig.MenuSettings menu = AegisConfig.get().menu;
        menu.anchor = anchor;
        if ("LEFT".equals(anchor)) {
            menu.x = 0.02D;
            menu.y = 0.18D;
        } else if ("RIGHT".equals(anchor)) {
            menu.x = 0.82D;
            menu.y = 0.18D;
        }
        AegisConfig.save();
    }

    private Text colorText() {
        int color = AegisConfig.get().highlight.color & 0xFFFFFF;
        String name = switch (color) {
            case 0xFF4D4D -> "红";
            case 0xFFC83D -> "金";
            case 0x54FF7A -> "绿";
            case 0xFFFFFF -> "白";
            default -> "青";
        };
        return Text.literal("边线颜色：" + name);
    }

    private Text locatorText() {
        String anchor = AegisConfig.get().locator.anchor == null ? "VANILLA" : AegisConfig.get().locator.anchor;
        String name = switch (anchor) {
            case "TOP" -> "顶部居中";
            case "TOP_LEFT" -> "左上角";
            case "TOP_RIGHT" -> "右上角";
            case "BOTTOM_LEFT" -> "左下角";
            case "CUSTOM" -> "自定义";
            default -> "原生位置";
        };
        return Text.literal("定位条：" + name);
    }

    private Text weaponText() {
        String mode = AegisConfig.get().elytraSwap.weapon;
        String text = switch (mode == null ? "BOTH" : mode) {
            case "MACE" -> "重锤";
            case "TRIDENT" -> "三叉戟";
            default -> "重锤/三叉戟";
        };
        return Text.literal("武器：" + text);
    }

    private ButtonWidget toggle(int x, int y, int width, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        return ButtonWidget.builder(toggleText(label, getter.getAsBoolean()), button -> {
            setter.accept(!getter.getAsBoolean());
            AegisConfig.save();
            button.setMessage(toggleText(label, getter.getAsBoolean()));
        }).dimensions(x, y, width, 20).build();
    }

    private static Text toggleText(String label, boolean enabled) {
        return Text.literal(label + "：" + (enabled ? "开" : "关"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 5, 0xFFFFFFFF);

        int y = 44;
        if (tab == TAB_COMBAT) {
            drawSection(context, "杀戮光环", y);
            y += 116;
            drawSection(context, "水桶激流", y);
            y += 40;
            drawSection(context, "鞘翅换甲", y);
            y += 64;
            drawSection(context, "基岩版搭路", y);
            y += 40;
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(hint),
                    this.width / 2, y + 30, 0xFF66707F);
        } else {
            drawSection(context, "实体高光", y);
            y += 64;
            drawSection(context, "玩家定位条", y);
            y += 64;
            drawSection(context, "投掷物落点预览", y);
            y += 40;
            drawSection(context, "ESC 设置面板", y);
            AegisConfig.MenuSettings menu = AegisConfig.get().menu;
            String anchor = switch (menu.anchor == null ? "LEFT" : menu.anchor) {
                case "RIGHT" -> "靠右";
                case "CUSTOM" -> "自由位置";
                default -> "靠左";
            };
            context.drawTextWithShadow(this.textRenderer, Text.literal("当前：" + anchor),
                    left + 300, y, 0xFF8C99AC);
        }
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("纯客户端模组 · config/aegis-client.json"), this.width / 2, this.height - 6, 0xFF66707F);
    }

    private void drawSection(DrawContext context, String text, int y) {
        context.drawTextWithShadow(this.textRenderer, Text.literal(text), left, y, 0xFF63E0F0);
        context.fill(left, y + 10, left + 408, y + 11, 0xFF2C3543);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        // 开了“界面打开时继续攻击”就别暂停世界，否则在单人里看不到效果。
        AegisConfig.KillAuraSettings cfg = AegisConfig.get().killAura;
        return !(cfg.enabled && cfg.keepOnScreen);
    }

    private static class ConfigSlider extends SliderWidget {
        private final String label;
        private final double min;
        private final double max;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;
        private final boolean integer;

        ConfigSlider(int x, int y, int width, int height, String label, double min, double max,
                     DoubleSupplier getter, DoubleConsumer setter, boolean integer) {
            super(x, y, width, height, Text.empty(),
                    (Math.max(min, Math.min(max, getter.getAsDouble())) - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.getter = getter;
            this.setter = setter;
            this.integer = integer;
            this.updateMessage();
        }

        private double currentValue() {
            double raw = this.min + this.value * (this.max - this.min);
            return this.integer ? Math.round(raw) : Math.round(raw * 10.0D) / 10.0D;
        }

        @Override
        protected void updateMessage() {
            String value = this.integer ? String.valueOf((int) currentValue()) : String.format("%.1f", currentValue());
            this.setMessage(Text.literal(this.label + "：" + value));
        }

        @Override
        protected void applyValue() {
            this.setter.accept(this.currentValue());
            AegisConfig.save();
        }

        @SuppressWarnings("unused")
        public double getConfigValue() {
            return this.getter.getAsDouble();
        }
    }
}
