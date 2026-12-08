package com.clansbuild.mod.client;

import com.clansbuild.mod.client.runes.RunesClient;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entrypoint. Each server plugin gets its own package (runes; clans once that plugin exists). */
public class ClansbuildClient implements ClientModInitializer {

    public static final String MOD_ID = "clansbuild";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ClansbuildConfig.load();
        RunesClient.init();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
