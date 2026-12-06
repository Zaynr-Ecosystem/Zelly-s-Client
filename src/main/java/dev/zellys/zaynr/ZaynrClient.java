/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 *
 * You may view, study, and modify this file for any noncommercial purpose.
 * You may not use it, or any modified version of it, for commercial purposes,
 * in a closed-source product, or for passive monetization. See LICENSE for
 * the complete terms, including the rules on forks and independent projects.
 */
package dev.zellys.zaynr;

import dev.zellys.zaynr.anim.ChatAnimManager;
import dev.zellys.zaynr.command.ZaynrCommand;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrInGameMenuScreen;
import dev.zellys.zaynr.keybind.ZaynrKeybinds;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZaynrClient implements ClientModInitializer {

    public static final String MOD_ID = "zaynr";
    public static final String CHANNEL_ID = "zelly:clientmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private int configPollTicks = 0;

    @Override
    public void onInitializeClient() {
        BuildInfo build = BuildInfo.load();
        LOGGER.info("[Zaynr] Build of {}: {} compiled, {} published", build.version(), build.compiled(), build.published());
        ZaynrUiManager.init();
        ZaynrCommand.register();
        ZaynrKeybinds.init();

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            ChatAnimManager.recordMessage();
            Minecraft client = Minecraft.getInstance();
            if (client.gui != null && client.gui.screen() instanceof ZaynrInGameMenuScreen menu) {
                menu.handleServerMessage(message.getString(), "info");
            }
        });

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            ChatAnimManager.recordMessage();
            Minecraft client = Minecraft.getInstance();
            if (client.gui != null && client.gui.screen() instanceof ZaynrInGameMenuScreen menu) {
                menu.handleServerMessage(message.getString(), "info");
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            this.configPollTicks++;
            if (this.configPollTicks >= 60) {
                this.configPollTicks = 0;
                ZaynrConfig.reloadIfModified();
            }
        });

        LOGGER.info("[Zaynr] Client initialized (channel {}, subprotocol ui/v1 active)", CHANNEL_ID);
    }
}
