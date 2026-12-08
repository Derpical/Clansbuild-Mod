package com.clansbuild.mod.runes;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Payloads written field by field as the Runes plugin's PacketWriter writes them. */
class RunesPayloadsTest {

    private static FriendlyByteBuf buf() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    @Test
    void vis() {
        FriendlyByteBuf buf = buf();
        buf.writeVarInt(2).writeVarInt(75).writeVarInt(150).writeBoolean(true);

        assertEquals(new RunesPayloads.Vis(2, 75, 150, true), RunesPayloads.Vis.CODEC.decode(buf));
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void loadoutWithEmptySecondSlot() {
        FriendlyByteBuf buf = buf();
        buf.writeVarInt(2);
        buf.writeBoolean(true).writeUtf("capacita").writeUtf("{\"text\":\"Capacita\"}").writeUtf("{\"text\":\"Discharge\"}");
        buf.writeVarInt(100).writeVarLong(120_000).writeVarLong(30_500).writeBoolean(true);
        buf.writeBoolean(false);

        RunesPayloads.Loadout loadout = RunesPayloads.Loadout.CODEC.decode(buf);
        assertEquals(new RunesPayloads.Slot("capacita", "{\"text\":\"Capacita\"}", "{\"text\":\"Discharge\"}", 100,
                120_000, 30_500, true), loadout.slot1());
        assertNull(loadout.slot2());
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void cooldown() {
        FriendlyByteBuf buf = buf();
        buf.writeVarInt(2).writeVarInt(2).writeUtf("inferno").writeVarLong(0).writeVarLong(90_000);

        assertEquals(new RunesPayloads.Cooldown(2, 2, "inferno", 0, 90_000), RunesPayloads.Cooldown.CODEC.decode(buf));
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void otherProtocolVersionIsSkippedNotThrown() {
        FriendlyByteBuf buf = buf();
        buf.writeVarInt(3).writeVarInt(75).writeVarInt(150).writeBoolean(true).writeVarInt(99);

        RunesPayloads.Vis vis = RunesPayloads.Vis.CODEC.decode(buf);
        assertEquals(3, vis.version());
        assertFalse(vis.inCombat());
        assertEquals(0, buf.readableBytes());
        assertNull(RunesPayloads.Loadout.CODEC.decode(buf().writeVarInt(1).writeBoolean(true)).slot1());
    }
}
