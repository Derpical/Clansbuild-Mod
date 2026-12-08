package com.clansbuild.mod.client.runes;

import com.clansbuild.mod.client.ClansbuildClient;
import com.clansbuild.mod.runes.RunesPayloads;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * Runes plugin integration: the {@code /r1} {@code /r2} key mappings, and the vis and cooldown state the plugin
 * sends (see {@link RunesPayloads}). Registering the receivers is what tells the server we listen, so vanilla
 * clients and other servers never send or get any of this.
 */
public final class RunesClient {

    /** One equipped rune. {@code readyAtMillis} is in {@link Util#getMillis()} time. */
    public record RuneSlot(String runeId, Identifier sprite, long cooldownTotalMillis, long readyAtMillis, boolean enabled) {
    }

    static final Identifier VIS_BAR = ClansbuildClient.id("vis_bar");
    static final Identifier COOLDOWNS = ClansbuildClient.id("rune_cooldowns");
    private static final Identifier UNKNOWN_RUNE_SPRITE = ClansbuildClient.id("rune/unknown");

    /** Slot 1 and 2; null = empty. */
    static final @Nullable RuneSlot[] slots = new RuneSlot[2];
    /** -1 until the server sends vis: not a Runes server. */
    static int vis = -1;
    static int maxVis;
    static String visText = "";

    private static KeyMapping useRune1;
    private static KeyMapping useRune2;
    private static boolean warnedProtocol;

    private RunesClient() {
    }

    public static void init() {
        KeyMapping.Category category = KeyMapping.Category.register(ClansbuildClient.id("main"));
        useRune1 = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clansbuild.use_rune_1",
                InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        useRune2 = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clansbuild.use_rune_2",
                InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(RunesClient::onTick);

        PayloadTypeRegistry.clientboundPlay().register(RunesPayloads.Vis.TYPE, RunesPayloads.Vis.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RunesPayloads.Loadout.TYPE, RunesPayloads.Loadout.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RunesPayloads.Cooldown.TYPE, RunesPayloads.Cooldown.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(RunesPayloads.Vis.TYPE, (payload, context) -> onVis(payload));
        ClientPlayNetworking.registerGlobalReceiver(RunesPayloads.Loadout.TYPE, (payload, context) -> onLoadout(payload));
        ClientPlayNetworking.registerGlobalReceiver(RunesPayloads.Cooldown.TYPE, (payload, context) -> onCooldown(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());

        HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, VIS_BAR, RunesHud::extractVisBar);
        // Reserves the row so vanilla's air bubbles and other mods' right-side bars stack above the vis bar.
        HudStatusBarHeightRegistry.addRight(VIS_BAR, player -> RunesHud.visBarShown() ? 10 : 0);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, COOLDOWNS, RunesHud::extractCooldowns);
    }

    private static void onTick(Minecraft minecraft) {
        while (useRune1.consumeClick()) {
            sendCommand(minecraft, "r1");
        }
        while (useRune2.consumeClick()) {
            sendCommand(minecraft, "r2");
        }
    }

    private static void sendCommand(Minecraft minecraft, String command) {
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            connection.sendCommand(command);
        }
    }

    private static void onVis(RunesPayloads.Vis payload) {
        if (!supported(payload.version())) {
            return;
        }
        vis = payload.vis();
        maxVis = payload.max();
        visText = vis + "/" + maxVis;
    }

    private static void onLoadout(RunesPayloads.Loadout payload) {
        if (!supported(payload.version())) {
            return;
        }
        long now = Util.getMillis();
        slots[0] = toSlot(payload.slot1(), now);
        slots[1] = toSlot(payload.slot2(), now);
    }

    private static void onCooldown(RunesPayloads.Cooldown payload) {
        if (!supported(payload.version()) || payload.slot() < 1 || payload.slot() > slots.length) {
            return;
        }
        int index = payload.slot() - 1;
        RuneSlot slot = slots[index];
        // a cooldown can end after the rune was unequipped; that slot now holds something else
        if (slot != null && slot.runeId().equals(payload.runeId())) {
            slots[index] = new RuneSlot(slot.runeId(), slot.sprite(), payload.totalMillis(),
                    Util.getMillis() + payload.remainingMillis(), slot.enabled());
        }
    }

    private static @Nullable RuneSlot toSlot(RunesPayloads.@Nullable Slot slot, long now) {
        if (slot == null) {
            return null;
        }
        return new RuneSlot(slot.runeId(), sprite(slot.runeId()), slot.cooldownTotalMillis(),
                now + slot.cooldownRemainingMillis(), slot.enabled());
    }

    /** {@code clansbuild:rune/<id>}, or the "unknown" sprite for a rune this mod has no art for yet. */
    private static Identifier sprite(String runeId) {
        Identifier sprite = Identifier.tryBuild(ClansbuildClient.MOD_ID, "rune/" + runeId);
        if (sprite == null) {
            return UNKNOWN_RUNE_SPRITE;
        }
        Identifier file = sprite.withPath(path -> "textures/gui/sprites/" + path + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(file).isPresent() ? sprite : UNKNOWN_RUNE_SPRITE;
    }

    private static boolean supported(int version) {
        if (version == RunesPayloads.PROTOCOL_VERSION) {
            return true;
        }
        if (!warnedProtocol) {
            warnedProtocol = true;
            ClansbuildClient.LOGGER.warn("The server's Runes plugin speaks protocol {}, this mod speaks {}: update the mod",
                    version, RunesPayloads.PROTOCOL_VERSION);
        }
        return false;
    }

    private static void reset() {
        slots[0] = null;
        slots[1] = null;
        vis = -1;
        maxVis = 0;
        visText = "";
    }
}
