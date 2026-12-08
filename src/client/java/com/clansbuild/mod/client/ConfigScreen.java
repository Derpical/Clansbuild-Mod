package com.clansbuild.mod.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.IntConsumer;

/** The Mod Menu "Configure" screen. Changes apply live and are saved when the screen closes. */
public class ConfigScreen extends Screen {

    private static final int ROW = 24;
    private static final int WIDTH = 200;

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("config.clansbuild.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ClansbuildConfig config = ClansbuildConfig.get();
        int x = this.width / 2 - WIDTH / 2;
        int y = 40;

        addRenderableWidget(CycleButton.onOffBuilder(config.visBar)
                .create(x, y, WIDTH, 20, Component.translatable("config.clansbuild.vis_bar"), (button, value) -> config.visBar = value));
        addRenderableWidget(CycleButton.builder(ConfigScreen::name, config.cooldownOrientation)
                .withValues(ClansbuildConfig.Orientation.values())
                .create(x, y + ROW, WIDTH, 20, Component.translatable("config.clansbuild.cooldown_orientation"),
                        (button, value) -> config.cooldownOrientation = value));
        addRenderableWidget(CycleButton.builder(ConfigScreen::name, config.cooldownAnchor)
                .withValues(ClansbuildConfig.Anchor.values())
                .create(x, y + 2 * ROW, WIDTH, 20, Component.translatable("config.clansbuild.cooldown_anchor"),
                        (button, value) -> config.cooldownAnchor = value));
        addRenderableWidget(intBox(x + WIDTH / 2, y + 3 * ROW, config.cooldownOffsetX, value -> config.cooldownOffsetX = value,
                "config.clansbuild.cooldown_offset_x"));
        addRenderableWidget(intBox(x + WIDTH / 2, y + 4 * ROW, config.cooldownOffsetY, value -> config.cooldownOffsetY = value,
                "config.clansbuild.cooldown_offset_y"));

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x, this.height - 28, WIDTH, 20)
                .build());
    }

    /** A number box; text that isn't a whole number yet ("-", "") is left out of the config. */
    private EditBox intBox(int x, int y, int value, IntConsumer setter, String key) {
        EditBox box = new EditBox(this.font, x, y, WIDTH / 2, 20, Component.translatable(key));
        box.setMaxLength(6);
        box.setValue(Integer.toString(value));
        box.setResponder(text -> {
            try {
                setter.accept(Integer.parseInt(text));
            } catch (NumberFormatException ignored) {
                // still typing
            }
        });
        return box;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
        int x = this.width / 2 - WIDTH / 2;
        graphics.text(this.font, Component.translatable("config.clansbuild.cooldown_offset_x"), x, 40 + 3 * ROW + 6, 0xFFFFFFFF);
        graphics.text(this.font, Component.translatable("config.clansbuild.cooldown_offset_y"), x, 40 + 4 * ROW + 6, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        ClansbuildConfig.save();
        this.minecraft.gui.setScreen(this.parent);
    }

    private static Component name(Enum<?> value) {
        return Component.translatable("config.clansbuild." + value.getDeclaringClass().getSimpleName().toLowerCase(Locale.ROOT)
                + "." + value.name().toLowerCase(Locale.ROOT));
    }
}
