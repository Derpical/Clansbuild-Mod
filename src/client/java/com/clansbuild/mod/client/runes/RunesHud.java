package com.clansbuild.mod.client.runes;

import com.clansbuild.mod.client.ClansbuildClient;
import com.clansbuild.mod.client.ClansbuildConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/** Draws the rune cooldown bar and the vis bar from {@link RunesClient}'s state. Sprites: {@code textures/gui/sprites}. */
final class RunesHud {

    private static final Identifier FRAME_SPRITE = ClansbuildClient.id("rune_frame");
    private static final Identifier VIS_BACKGROUND_SPRITE = ClansbuildClient.id("vis_bar_background");
    private static final Identifier VIS_FILL_SPRITE = ClansbuildClient.id("vis_bar_fill");

    private static final int FRAME_SIZE = 24;
    private static final int ICON_SIZE = 16;
    private static final int ICON_INSET = (FRAME_SIZE - ICON_SIZE) / 2;
    private static final int GAP = 2;
    /** The same overlay vanilla draws on items on cooldown (ender pearls). */
    private static final int COOLDOWN_OVERLAY = 0x7FFFFFFF;
    private static final int DISABLED_OVERLAY = 0x99FF0000;

    /** Same width and right edge as the hunger bar. */
    private static final int VIS_WIDTH = 81;
    private static final int VIS_HEIGHT = 9;
    private static final int VIS_FILL_WIDTH = VIS_WIDTH - 2;
    private static final int VIS_FILL_HEIGHT = VIS_HEIGHT - 2;

    private RunesHud() {
    }

    static boolean visBarShown() {
        return ClansbuildConfig.get().visBar && RunesClient.vis >= 0;
    }

    static void extractVisBar(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!visBarShown() || minecraft.player == null || minecraft.gui.hud.isHidden()) {
            return;
        }
        int x = graphics.guiWidth() / 2 + 91 - VIS_WIDTH;
        int y = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(RunesClient.VIS_BAR);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, VIS_BACKGROUND_SPRITE, x, y, VIS_WIDTH, VIS_HEIGHT);
        int fill = RunesClient.maxVis <= 0 ? 0 : Math.min(VIS_FILL_WIDTH, VIS_FILL_WIDTH * RunesClient.vis / RunesClient.maxVis);
        if (fill > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, VIS_FILL_SPRITE, VIS_FILL_WIDTH, VIS_FILL_HEIGHT, 0, 0,
                    x + 1, y + 1, fill, VIS_FILL_HEIGHT);
        }
        graphics.centeredText(minecraft.font, RunesClient.visText, x + VIS_WIDTH / 2 + 1, y + 1, 0xFFFFFFFF);
    }

    static void extractCooldowns(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden()
                || (RunesClient.slots[0] == null && RunesClient.slots[1] == null)) {
            return;
        }
        ClansbuildConfig config = ClansbuildConfig.get();
        boolean horizontal = config.cooldownOrientation == ClansbuildConfig.Orientation.HORIZONTAL;
        int length = RunesClient.slots.length * FRAME_SIZE + (RunesClient.slots.length - 1) * GAP;
        int width = horizontal ? length : FRAME_SIZE;
        int height = horizontal ? FRAME_SIZE : length;
        int x = Math.round((graphics.guiWidth() - width) * config.cooldownAnchor.x) + config.cooldownOffsetX;
        int y = Math.round((graphics.guiHeight() - height) * config.cooldownAnchor.y) + config.cooldownOffsetY;
        long now = Util.getMillis();

        // slots keep their place even when one is empty, so rune 1 is always first
        for (int i = 0; i < RunesClient.slots.length; i++) {
            RunesClient.RuneSlot slot = RunesClient.slots[i];
            int step = i * (FRAME_SIZE + GAP);
            if (slot != null) {
                extractSlot(graphics, minecraft, slot, horizontal ? x + step : x, horizontal ? y : y + step, now);
            }
        }
    }

    private static void extractSlot(GuiGraphicsExtractor graphics, Minecraft minecraft, RunesClient.RuneSlot slot,
                                    int x, int y, long now) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME_SPRITE, x, y, FRAME_SIZE, FRAME_SIZE);
        int iconX = x + ICON_INSET;
        int iconY = y + ICON_INSET;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, slot.sprite(), iconX, iconY, ICON_SIZE, ICON_SIZE);

        if (!slot.enabled()) {
            graphics.fill(iconX, iconY, iconX + ICON_SIZE, iconY + ICON_SIZE, DISABLED_OVERLAY);
            return;
        }
        long remaining = slot.readyAtMillis() - now;
        if (remaining <= 0) {
            return;
        }
        long total = Math.max(remaining, slot.cooldownTotalMillis());
        int overlay = (int) Math.ceil(ICON_SIZE * (double) remaining / total);
        graphics.fill(iconX, iconY + ICON_SIZE - overlay, iconX + ICON_SIZE, iconY + ICON_SIZE, COOLDOWN_OVERLAY);
        String seconds = Long.toString((remaining + 999) / 1000);
        // bottom-right, like an item count
        graphics.text(minecraft.font, seconds, iconX + ICON_SIZE + 1 - minecraft.font.width(seconds), iconY + ICON_SIZE - 7, 0xFFFFFFFF);
    }
}
