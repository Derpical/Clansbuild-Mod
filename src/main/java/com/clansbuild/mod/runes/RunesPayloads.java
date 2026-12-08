package com.clansbuild.mod.runes;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * The Runes plugin's client-mod protocol: see "Client mod protocol" in the Runes README and {@code net/ClientSync}
 * in the plugin. All three payloads are server-to-client; abilities are used by running {@code /r1} and {@code /r2}.
 *
 * <p>Every payload starts with the protocol version. A payload with another version is skipped (its {@code version}
 * is kept so the client can tell), because throwing while decoding would disconnect the player.</p>
 */
public final class RunesPayloads {

    /** Must equal {@code ClientSync.PROTOCOL_VERSION} in the Runes plugin. */
    public static final int PROTOCOL_VERSION = 2;

    private RunesPayloads() {
    }

    /** {@code runes:vis}: sent when vis changes and when the player enters or leaves combat. */
    public record Vis(int version, int vis, int max, boolean inCombat) implements CustomPacketPayload {
        public static final Type<Vis> TYPE = new Type<>(Identifier.fromNamespaceAndPath("runes", "vis"));
        public static final StreamCodec<FriendlyByteBuf, Vis> CODEC = CustomPacketPayload.codec(RunesPayloads::clientNeverSends, Vis::read);

        static Vis read(FriendlyByteBuf buf) {
            int version = buf.readVarInt();
            if (!supported(version, buf)) {
                return new Vis(version, 0, 0, false);
            }
            return new Vis(version, buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
        }

        @Override
        public Type<Vis> type() {
            return TYPE;
        }
    }

    /** One equipped rune in {@link Loadout}. Names are text component JSON. */
    public record Slot(String runeId, String nameJson, String abilityNameJson, int visCost, long cooldownTotalMillis,
                       long cooldownRemainingMillis, boolean enabled) {

        static @Nullable Slot read(FriendlyByteBuf buf) {
            if (!buf.readBoolean()) {
                return null;
            }
            return new Slot(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarLong(),
                    buf.readVarLong(), buf.readBoolean());
        }
    }

    /** {@code runes:loadout}: the two rune slots (null = empty), sent when the loadout or config changes. */
    public record Loadout(int version, @Nullable Slot slot1, @Nullable Slot slot2) implements CustomPacketPayload {
        public static final Type<Loadout> TYPE = new Type<>(Identifier.fromNamespaceAndPath("runes", "loadout"));
        public static final StreamCodec<FriendlyByteBuf, Loadout> CODEC = CustomPacketPayload.codec(RunesPayloads::clientNeverSends, Loadout::read);

        static Loadout read(FriendlyByteBuf buf) {
            int version = buf.readVarInt();
            if (!supported(version, buf)) {
                return new Loadout(version, null, null);
            }
            return new Loadout(version, Slot.read(buf), Slot.read(buf));
        }

        @Override
        public Type<Loadout> type() {
            return TYPE;
        }
    }

    /** {@code runes:cooldown}: an equipped rune's cooldown started or ended ({@code remainingMillis} 0 = ready). */
    public record Cooldown(int version, int slot, String runeId, long remainingMillis, long totalMillis) implements CustomPacketPayload {
        public static final Type<Cooldown> TYPE = new Type<>(Identifier.fromNamespaceAndPath("runes", "cooldown"));
        public static final StreamCodec<FriendlyByteBuf, Cooldown> CODEC = CustomPacketPayload.codec(RunesPayloads::clientNeverSends, Cooldown::read);

        static Cooldown read(FriendlyByteBuf buf) {
            int version = buf.readVarInt();
            if (!supported(version, buf)) {
                return new Cooldown(version, 0, "", 0, 0);
            }
            return new Cooldown(version, buf.readVarInt(), buf.readUtf(), buf.readVarLong(), buf.readVarLong());
        }

        @Override
        public Type<Cooldown> type() {
            return TYPE;
        }
    }

    /** False (and the rest of the payload skipped) when the server speaks another protocol version. */
    private static boolean supported(int version, FriendlyByteBuf buf) {
        if (version == PROTOCOL_VERSION) {
            return true;
        }
        buf.skipBytes(buf.readableBytes());
        return false;
    }

    private static <T> void clientNeverSends(T payload, FriendlyByteBuf buf) {
        throw new UnsupportedOperationException("Runes payloads are server-to-client only");
    }
}
