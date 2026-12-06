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
package dev.zellys.zaynr.gametest;

import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrAuthScreen;
import dev.zellys.zaynr.gui.ZaynrConfigScreen;
import dev.zellys.zaynr.gui.ZaynrCreditsScreen;
import dev.zellys.zaynr.gui.ZaynrInGameMenuScreen;
import dev.zellys.zaynr.gui.ZaynrTitleScreen;
import dev.zellys.zaynr.gui.ZaynrWelcomeScreen;
import dev.zellys.zaynr.keybind.ZaynrKeybinds;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import dev.zellys.zaynr.anim.ChatAnimManager;
import dev.zellys.zaynr.anim.HandSwap;
import dev.zellys.zaynr.anim.HotbarAnimManager;
import dev.zellys.zaynr.anim.SlotGlow;
import dev.zellys.zaynr.gui.AlphaNotice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ZaynrClientGameTest implements FabricClientGameTest {

    /** Chat, hotbar, slot glow, hand swap and the alpha notice must visibly act in a real client. */
    private static void checkAnimations(ClientGameTestContext context) {
        context.runOnClient(client -> {
            ZaynrConfig config = ZaynrConfig.get();
            config.menu.reduceMotion = false;
            config.animations.enabled = true;
            config.animations.respectExternalMods = false;
            config.animations.chatFadeDurationMs = 2000;
            config.animations.hotbarSpeed = 1.0f;
            config.animations.hotbarResetMs = 5000;
            config.animations.smoothSwapping = true;
            config.animations.swappingSpeed = 9.0f;
            client.gui.setScreen(null);
            client.player.getInventory().setSelectedSlot(0);
        });
        context.waitTicks(5);
        float start = context.computeOnClient(client -> HotbarAnimManager.drawnSelectorX());
        context.runOnClient(client -> {
            client.player.getInventory().setSelectedSlot(8);
            client.player.sendSystemMessage(Component.literal("Zaynr chat animation"));
        });
        context.waitTicks(2);
        context.runOnClient(client -> {
            float x = HotbarAnimManager.drawnSelectorX();
            if (!(x > start && x < start + 160.0f)) {
                throw new AssertionError("Expected the hotbar selector between slots, start=" + start + " now=" + x);
            }
            if (Math.abs(HandSwap.lastStep() - 0.16f) > 1e-6f) {
                throw new AssertionError("Expected the hand to swap at the chosen speed, step=" + HandSwap.lastStep());
            }
            if (ChatAnimManager.lastDrawnOffsetY() <= 0.0f) {
                throw new AssertionError("Expected the chat to be drawn sliding in");
            }
        });
        context.takeScreenshot("zaynr_hotbar_and_chat_animation");

        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        context.waitForScreen(InventoryScreen.class);
        int before = context.computeOnClient(client -> SlotGlow.framesDrawn());
        // First hotbar slot of the 176x166 survival inventory, centred in the 854x480 window.
        double scale = context.computeOnClient(client -> (double) client.getWindow().getGuiScale());
        double guiWidth = context.computeOnClient(client -> (double) client.getWindow().getGuiScaledWidth());
        double guiHeight = context.computeOnClient(client -> (double) client.getWindow().getGuiScaledHeight());
        context.getInput().setCursorPos(((guiWidth - 176) / 2 + 16) * scale, ((guiHeight - 166) / 2 + 150) * scale);
        context.waitTicks(3);
        context.runOnClient(client -> {
            if (SlotGlow.framesDrawn() <= before) {
                throw new AssertionError("Expected a glow on the hovered inventory slot");
            }
        });
        context.takeScreenshot("zaynr_slot_glow");

        context.runOnClient(client -> {
            ZaynrConfig.get().menu.showAlphaDisclaimer = true;
            client.gui.setScreen(null);
        });
        context.setScreen(ZaynrTitleScreen::new);
        context.waitForScreen(ZaynrTitleScreen.class);
        context.waitTicks(2);
        context.runOnClient(client -> {
            if (AlphaNotice.framesDrawn() == 0) {
                throw new AssertionError("Expected the alpha notice on the title screen");
            }
        });
        context.takeScreenshot("zaynr_title_alpha_notice");
        context.runOnClient(client -> {
            ZaynrConfig.get().menu.showAlphaDisclaimer = false;
            ZaynrConfig.get().menu.reduceMotion = true;
            client.gui.setScreen(null);
        });
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            ZaynrUiManager.resetSessionState();
            ZaynrConfig config = ZaynrConfig.get();
            config.menu.enabled = true;
            config.menu.mode = "custom";
            config.menu.reduceMotion = true;

            ClientLanguage enLang = ClientLanguage.loadFrom(client.getResourceManager(), List.of("en_us"), false);
            if (!"PLAY".equals(enLang.getOrDefault("zaynr.menu.play"))) {
                throw new AssertionError("Expected PLAY for en_us, got: " + enLang.getOrDefault("zaynr.menu.play"));
            }
            if (!"Credits".equals(enLang.getOrDefault("zaynr.hub.tab.credits"))) {
                throw new AssertionError("Expected Credits for en_us, got: " + enLang.getOrDefault("zaynr.hub.tab.credits"));
            }

            ClientLanguage unknownLang = ClientLanguage.loadFrom(client.getResourceManager(), List.of("en_us", "fr_fr"), false);
            if (!"JUGAR".equals(unknownLang.getOrDefault("zaynr.menu.play"))) {
                throw new AssertionError("Expected Spanish fallback JUGAR for fr_fr, got: " + unknownLang.getOrDefault("zaynr.menu.play"));
            }
            if (!"Créditos".equals(unknownLang.getOrDefault("zaynr.hub.tab.credits"))) {
                throw new AssertionError("Expected Spanish fallback Créditos for fr_fr, got: " + unknownLang.getOrDefault("zaynr.hub.tab.credits"));
            }
            if (!"Botones del título (Jugar, Opciones, Salir) e ideas de funciones - CC BY 4.0".equals(unknownLang.getOrDefault("zaynr.credits.gian.role"))) {
                throw new AssertionError("Expected exact Spanish role for Gian under fr_fr fallback");
            }
            if (!"Pack de recursos y arte de la pantalla principal - CC BY 4.0".equals(unknownLang.getOrDefault("zaynr.credits.zizlar.role"))) {
                throw new AssertionError("Expected exact Spanish role for Zizlar under fr_fr fallback");
            }

            ClientLanguage esLang = ClientLanguage.loadFrom(client.getResourceManager(), List.of("en_us", "es_es"), false);
            if (!"JUGAR".equals(esLang.getOrDefault("zaynr.menu.play"))) {
                throw new AssertionError("Expected JUGAR for es_es, got: " + esLang.getOrDefault("zaynr.menu.play"));
            }
            Language.inject(esLang);
        });

        context.getInput().resizeWindow(854, 480);
        context.waitTicks(2);

        context.runOnClient(client -> {
            ZaynrConfig config = ZaynrConfig.get();
            config.menu.creditsShown = false;
            ZaynrCreditsScreen.resetSessionFirstRunFlag();
            client.gui.setScreen(new TitleScreen());
            Screen current = client.gui != null ? client.gui.screen() : null;
            if (!(current instanceof ZaynrWelcomeScreen)) {
                throw new AssertionError("Expected first-run ZaynrWelcomeScreen on startup, got: " + current);
            }
        });
        context.waitTicks(2);
        context.takeScreenshot("zaynr_credits_first_run_854x480");

        context.runOnClient(client -> {
            Screen current = client.gui != null ? client.gui.screen() : null;
            if (!(current instanceof ZaynrWelcomeScreen welcomeScreen)) {
                throw new AssertionError("Expected ZaynrWelcomeScreen before accept");
            }
            welcomeScreen.accept();
            if (!ZaynrConfig.get().menu.creditsShown) {
                throw new AssertionError("Expected creditsShown=true after dismissing first-run credits");
            }
            if (!(client.gui.screen() instanceof ZaynrTitleScreen)) {
                throw new AssertionError("Expected ZaynrTitleScreen after dismissing first-run credits");
            }
            client.gui.setScreen(new TitleScreen());
            if (client.gui.screen() instanceof ZaynrWelcomeScreen) {
                throw new AssertionError("First-run welcome must not show a second time");
            }
        });
        context.waitTicks(2);
        context.takeScreenshot("zaynr_title_screen");

        context.setScreen(ZaynrWelcomeScreen::new);
        context.waitForScreen(ZaynrWelcomeScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_welcome_854x480");

        context.setScreen(() -> new ZaynrConfigScreen(new ZaynrTitleScreen()));
        context.waitForScreen(ZaynrConfigScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_config_screen");

        context.runOnClient(client -> {
            ZaynrUiManager.applyAuthStatusPayload("{\"active\":true,\"authenticated\":false,\"registered\":false}");
            if (!ZaynrUiManager.isAuthGateActive()) {
                throw new AssertionError("Expected auth gate active while unauthenticated");
            }
            if (ZaynrKeybinds.resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()) != ZaynrKeybinds.KeyActionTarget.AUTH_SCREEN) {
                throw new AssertionError("Expected K keybind to route to AUTH_SCREEN while auth gate is active");
            }
            if (ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), true) != ZaynrKeybinds.KeyActionTarget.AUTH_SCREEN) {
                throw new AssertionError("Expected M keybind to route to AUTH_SCREEN while auth gate is active");
            }
        });

        context.setScreen(() -> new ZaynrAuthScreen(ZaynrUiManager.isAuthRegistered(), ZaynrUiManager.getAuthError()));
        context.waitForScreen(ZaynrAuthScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_auth_register_screen");

        context.runOnClient(client -> {
            ZaynrUiManager.applyAuthStatusPayload("{\"active\":true,\"authenticated\":false,\"registered\":true,\"error\":\"Invalid password\"}");
            Screen current = client.gui != null ? client.gui.screen() : null;
            if (!(current instanceof ZaynrAuthScreen authScreen)) {
                throw new AssertionError("Expected ZaynrAuthScreen to remain open");
            }
            authScreen.updateStatus(ZaynrUiManager.isAuthRegistered(), ZaynrUiManager.getAuthError());
            if (!authScreen.isRegistered()) {
                throw new AssertionError("Expected ZaynrAuthScreen to switch to login mode");
            }
        });
        context.waitTicks(2);
        context.takeScreenshot("zaynr_auth_login_screen");

        context.runOnClient(client -> {
            ZaynrUiManager.applyAuthStatusPayload("{\"active\":true,\"authenticated\":true,\"registered\":true}");
            if (ZaynrUiManager.isAuthGateActive()) {
                throw new AssertionError("Expected auth gate to lift after authentication");
            }
            if (ZaynrKeybinds.resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()) != ZaynrKeybinds.KeyActionTarget.HUB_MENU) {
                throw new AssertionError("Expected K keybind to route to HUB_MENU after authentication");
            }
            if (ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), true) != ZaynrKeybinds.KeyActionTarget.TOGGLE_MODE) {
                throw new AssertionError("Expected M keybind to route to TOGGLE_MODE after authentication");
            }
        });

        context.setScreen(() -> new ZaynrInGameMenuScreen(null));
        context.waitForScreen(ZaynrInGameMenuScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_ingame_menu_screen");

        context.runOnClient(client -> {
            Screen current = client.gui != null ? client.gui.screen() : null;
            if (!(current instanceof ZaynrInGameMenuScreen menu)) {
                throw new AssertionError("Expected ZaynrInGameMenuScreen");
            }
            menu.selectTabByKey("zaynr.hub.tab.credits");
        });
        context.waitTicks(2);
        context.takeScreenshot("zaynr_hub_credits_854x480");

        context.setScreen(() -> new ZaynrCreditsScreen(null, false));
        context.waitForScreen(ZaynrCreditsScreen.class);
        context.getInput().resizeWindow(1920, 1080);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_credits_first_run_1920x1080");

        context.setScreen(() -> new ZaynrInGameMenuScreen(null));
        context.waitForScreen(ZaynrInGameMenuScreen.class);
        context.runOnClient(client -> {
            if (client.gui.screen() instanceof ZaynrInGameMenuScreen menu) {
                menu.selectTabByKey("zaynr.hub.tab.credits");
            }
        });
        context.waitTicks(2);
        context.takeScreenshot("zaynr_hub_credits_1920x1080");

        context.setScreen(ZaynrWelcomeScreen::new);
        context.waitForScreen(ZaynrWelcomeScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("zaynr_welcome_1920x1080");

        context.getInput().resizeWindow(854, 480);
        context.waitTicks(2);

        context.setScreen(TitleScreen::new);
        context.waitTicks(2);

        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            context.waitFor(client -> client.player != null && client.level != null, 200);
            context.waitTicks(2);

            context.setScreen(() -> new PauseScreen(true));
            context.waitForScreen(PauseScreen.class);
            context.waitTicks(2);
            context.runOnClient(client -> {
                Screen current = client.gui != null ? client.gui.screen() : null;
                if (!(current instanceof PauseScreen pauseScreen)) {
                    throw new AssertionError("Expected PauseScreen");
                }
                String expectedLabel = Component.translatable("zaynr.credits.button").getString();
                boolean foundCreditsButton = pauseScreen.children().stream()
                    .filter(child -> child instanceof Button)
                    .map(child -> (Button) child)
                    .anyMatch(btn -> expectedLabel.equals(btn.getMessage().getString()));
                if (!foundCreditsButton) {
                    throw new AssertionError("Expected Credits button '" + expectedLabel + "' on PauseScreen");
                }
            });
            context.takeScreenshot("zaynr_pause_menu_854x480");

            context.clickScreenButton("zaynr.credits.button");
            context.waitForScreen(ZaynrCreditsScreen.class);
            context.waitTicks(2);
            context.takeScreenshot("zaynr_credits_from_pause_854x480");

            context.setScreen(() -> new PauseScreen(true));
            context.waitForScreen(PauseScreen.class);
            context.getInput().resizeWindow(1920, 1080);
            context.waitTicks(2);
            context.takeScreenshot("zaynr_pause_menu_1920x1080");

            context.getInput().resizeWindow(854, 480);
            context.waitTicks(2);
            checkAnimations(context);
        }

        context.runOnClient(client -> {
            ZaynrUiManager.resetSessionState();
            ZaynrConfig.get().menu.mode = "vanilla";
        });
        context.setScreen(TitleScreen::new);
        context.waitForScreen(TitleScreen.class);
    }
}
