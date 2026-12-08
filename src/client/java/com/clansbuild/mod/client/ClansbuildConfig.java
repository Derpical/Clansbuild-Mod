package com.clansbuild.mod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** {@code config/clansbuild.json}. Edited in game through Mod Menu ({@link ConfigScreen}). */
public final class ClansbuildConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(ClansbuildClient.MOD_ID + ".json");
    private static ClansbuildConfig instance = new ClansbuildConfig();

    public boolean visBar = true;
    public Orientation cooldownOrientation = Orientation.HORIZONTAL;
    public Anchor cooldownAnchor = Anchor.BOTTOM_CENTER;
    /** Default: just right of the hotbar. */
    public int cooldownOffsetX = 120;
    public int cooldownOffsetY = -1;

    public enum Orientation { HORIZONTAL, VERTICAL }

    /** Where on the screen the cooldown bar is placed, before the offsets: fractions of the free width and height. */
    public enum Anchor {
        TOP_LEFT(0, 0), TOP_CENTER(0.5f, 0), TOP_RIGHT(1, 0),
        MIDDLE_LEFT(0, 0.5f), MIDDLE_RIGHT(1, 0.5f),
        BOTTOM_LEFT(0, 1), BOTTOM_CENTER(0.5f, 1), BOTTOM_RIGHT(1, 1);

        public final float x;
        public final float y;

        Anchor(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    public static ClansbuildConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.notExists(PATH)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(PATH)) {
            ClansbuildConfig loaded = GSON.fromJson(reader, ClansbuildConfig.class);
            instance = loaded != null ? loaded.validated() : new ClansbuildConfig();
        } catch (IOException | JsonParseException e) {
            // keep the user's file as it is so they can fix it; it is only overwritten when they save in game
            ClansbuildClient.LOGGER.error("Invalid config {}, using defaults", PATH, e);
            instance = new ClansbuildConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Path tmp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tmp)) {
                GSON.toJson(instance, writer);
            }
            try {
                Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            ClansbuildClient.LOGGER.error("Could not save config {}", PATH, e);
        }
    }

    /** Gson leaves an enum null when the file has an unknown name. */
    private ClansbuildConfig validated() {
        ClansbuildConfig defaults = new ClansbuildConfig();
        if (cooldownOrientation == null) {
            cooldownOrientation = defaults.cooldownOrientation;
        }
        if (cooldownAnchor == null) {
            cooldownAnchor = defaults.cooldownAnchor;
        }
        return this;
    }
}
