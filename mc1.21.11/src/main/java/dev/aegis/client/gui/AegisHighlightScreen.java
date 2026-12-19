package dev.aegis.client.gui;

import dev.aegis.client.config.AegisConfig;
import dev.aegis.client.module.EntityHighlight;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class AegisHighlightScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget idsField;
    private ButtonWidget addButton;

    public AegisHighlightScreen(Screen parent) {
        super(Text.literal("实体高光 · 自选生物"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.idsField = new TextFieldWidget(this.textRenderer, center - 180, 56, 360, 20,
                Text.literal("minecraft:zombie,minecraft:skeleton"));
        this.idsField.setMaxLength(2048);
        this.idsField.setText(AegisConfig.get().highlight.entities == null ? "" : AegisConfig.get().highlight.entities);
        this.idsField.setChangedListener(value -> {
            AegisConfig.get().highlight.entities = value;
            EntityHighlight.invalidate();
            AegisConfig.save();
        });
        addDrawableChild(this.idsField);

        addDrawableChild(ButtonWidget.builder(Text.literal("添加准星生物"), b -> {
            if (EntityHighlight.addLookingAt(this.client)) {
                this.idsField.setText(AegisConfig.get().highlight.entities);
            }
        }).dimensions(center - 180, 84, 140, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("清空列表"), b -> {
            EntityHighlight.clear();
            this.idsField.setText("");
        }).dimensions(center - 32, 84, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("恢复默认"), b -> {
            AegisConfig.get().highlight.entities = "minecraft:zombie,minecraft:skeleton,minecraft:creeper";
            EntityHighlight.invalidate();
            AegisConfig.save();
            this.idsField.setText(AegisConfig.get().highlight.entities);
        }).dimensions(center + 76, 84, 104, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("完成"), b -> close())
                .dimensions(center - 100, 116, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, center, 20, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("填实体注册名，逗号分隔；也可用准星对准生物后点“添加准星生物”"),
                center, 34, 0xFF9AA6B2);
        int count = EntityHighlight.ids().size();
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("已选 " + count + " 种 · 仅影响本地渲染，不改服务器"), center, 140, 0xFF63E0F0);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("例：minecraft:zombie,minecraft:skeleton,minecraft:creeper,minecraft:enderman"),
                center, 154, 0xFF66707F);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("边线颜色在上一页切换"), center, 168, 0xFF66707F);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return true;
    }
}
