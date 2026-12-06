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
package dev.zellys.zaynr.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zellys.zaynr.ZaynrClient;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrAuthScreen;
import dev.zellys.zaynr.gui.ZaynrInGameMenuScreen;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Path;

public final class ZaynrKeybinds {

    public enum KeyActionTarget {
        AUTH_SCREEN,
        HUB_MENU,
        TOGGLE_MODE,
        IGNORE
    }

    private static KeyMapping openMenuKey;
    private static KeyMapping toggleModeKey;

    private ZaynrKeybinds() {
    }

    public static KeyActionTarget resolveOpenMenuAction(boolean authGateActive) {
        return authGateActive ? KeyActionTarget.AUTH_SCREEN : KeyActionTarget.HUB_MENU;
    }

    public static KeyActionTarget resolveToggleModeAction(boolean authGateActive, boolean validScreenForModeToggle) {
        if (authGateActive) {
            return KeyActionTarget.AUTH_SCREEN;
        }
        return validScreenForModeToggle ? KeyActionTarget.TOGGLE_MODE : KeyActionTarget.IGNORE;
    }

    private static void openOrRefreshAuthScreen(Minecraft client) {
        if (client == null || client.gui == null) {
            return;
        }
        Screen current = client.gui.screen();
        boolean registered = ZaynrUiManager.isAuthRegistered();
        String error = ZaynrUiManager.getAuthError();
        if (current instanceof ZaynrAuthScreen authScreen) {
            authScreen.updateStatus(registered, error);
            return;
        }
        if (current instanceof ZaynrMenuScreen menuScreen) {
            menuScreen.onClose();
        }
        client.gui.setScreen(new ZaynrAuthScreen(registered, error));
    }

    public static void init() {
        migrateOldKeys();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zaynr", "main"));

        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.zaynr.open_menu",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K,
            category
        ));

        toggleModeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.zaynr.toggle_menu_mode",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_M,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null && client.gui != null) {
                    if (resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()) == KeyActionTarget.AUTH_SCREEN) {
                        openOrRefreshAuthScreen(client);
                    } else if (ZaynrUiManager.isFeatureEnabled("hub")) {
                        Screen current = client.gui.screen();
                        if (current instanceof ZaynrMenuScreen menuScreen) {
                            menuScreen.onClose();
                            current = null;
                        }
                        ZaynrUiManager.requestHubData();
                        client.gui.setScreen(new ZaynrInGameMenuScreen(current));
                    }
                }
            }
            while (toggleModeKey.consumeClick()) {
                Screen currentScreen = client.gui != null ? client.gui.screen() : null;
                boolean validScreen = currentScreen == null
                        || currentScreen instanceof ZaynrMenuScreen
                        || currentScreen instanceof ZaynrInGameMenuScreen;
                KeyActionTarget target = resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), validScreen);
                if (client.player == null) {
                    continue;
                }
                if (target == KeyActionTarget.AUTH_SCREEN) {
                    openOrRefreshAuthScreen(client);
                } else if (target == KeyActionTarget.TOGGLE_MODE) {
                    ZaynrConfig config = ZaynrConfig.get();
                    boolean wasVanilla = "vanilla".equalsIgnoreCase(config.menu.mode);
                    config.menu.mode = wasVanilla ? "custom" : "vanilla";
                    ZaynrConfig.save();
                    if (currentScreen instanceof ZaynrMenuScreen && "vanilla".equals(config.menu.mode)) {
                        client.gui.setScreen(null);
                    }
                    Component modeLabel = Component.translatable(
                        "vanilla".equals(config.menu.mode)
                            ? "zaynr.menu.mode.vanilla"
                            : "zaynr.menu.mode.custom"
                    );
                    Component feedbackMsg = dev.zellys.zaynr.ui.ModChat.say("zaynr.menu.mode_toggled", modeLabel);
                    client.player.sendOverlayMessage(feedbackMsg);
                    if (currentScreen instanceof ZaynrInGameMenuScreen hubScreen) {
                        hubScreen.handleServerMessage(feedbackMsg.getString(), "ok");
                    }
                }
            }
        });
    }

    private static void migrateOldKeys() {
        Path options = FabricLoader.getInstance().getGameDir().resolve("options.txt");
        try {
            KeyBindingMigration.run(options).ifPresent(backup ->
                    ZaynrClient.LOGGER.info("[Zaynr] Key bindings migrated, old options.txt kept in {}", backup));
        } catch (IOException e) {
            ZaynrClient.LOGGER.error("[Zaynr] Key binding migration failed, keys keep their defaults", e);
        }
    }

    public static KeyMapping getOpenMenuKey() {
        return openMenuKey;
    }

    public static KeyMapping getOpenConfigKey() {
        return openMenuKey;
    }
}
