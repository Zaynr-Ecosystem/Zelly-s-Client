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

import com.mojang.blaze3d.platform.InputConstants;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shots of the Nexus configuration screens and search, vanilla and mod, at 1920x1080 and GUI Scale 3. */
public final class ConfigSearchShotGameTest implements FabricClientGameTest {
    private final List<String> report = new ArrayList<>();

    @Override
    public void runTest(ClientGameTestContext context) {
        String address = System.getenv("ZC_F10_SHOTS");
        if (address == null || address.isBlank()) {
            return;
        }
        String previousMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        context.getInput().resizeWindow(1920, 1080);
        context.runOnClient(client -> {
            client.options.guiScale().set(3);
            client.resizeGui();
        });
        context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client,
            ServerAddress.parseString(address), new ServerData("f10", address, ServerData.Type.OTHER), false, null));
        context.waitFor(client -> client.player != null && client.level != null, 1200);
        context.waitTicks(100);
        for (String mode : List.of("vanilla", "custom")) {
            context.runOnClient(client -> {
                ZaynrConfig.get().menu.mode = mode;
                dev.zellys.zaynr.ui.ZaynrUiManager.sendMenuMode();
            });
            context.waitTicks(20);
            String prefix = "f10_" + ("custom".equals(mode) ? "mod" : "vanilla") + "_";
            shot(context, prefix + "hub", "zn admin", null);
            shot(context, prefix + "config", "zn config", null);
            shot(context, prefix + "config_page2", "zn config", "custom".equals(mode) ? "►" : "next");
            shot(context, prefix + "module", "zn config chat", null);
            shot(context, prefix + "results", "zn config search time", null);
            shot(context, prefix + "empty", "zn config search zzzz", null);
            shot(context, prefix + "form", "zn config chat", "edit this page");
            shot(context, prefix + "global", "zn config core", null);
            shot(context, prefix + "toggled", "zn config chat", "chat system");
            shot(context, prefix + "recent", "zn config", "recent");
            if ("custom".equals(mode)) {
                typed(context, prefix + "live_results", "time");
                typed(context, prefix + "live_empty", "zzzz");
            }
        }
        context.runOnClient(client -> {
            try {
                Files.write(client.gameDirectory.toPath().resolve("screenshots").resolve("f10_report.txt"), report);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot write the screenshot report", e);
            }
        });
        context.runOnClient(client -> ZaynrConfig.get().menu.mode = previousMode);
        context.runOnClient(client -> client.disconnect(new TitleScreen(), false));
        context.waitFor(client -> client.level == null, 1200);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(5);
    }

    private void shot(ClientGameTestContext context, String name, String command, String click) {
        close(context);
        context.runOnClient(client -> client.player.connection.sendCommand(command));
        if (!waitForMenu(context)) {
            report.add(name + ": no menu after /" + command);
            context.takeScreenshot(name + "_failed");
            return;
        }
        if (click != null) {
            boolean clicked = context.computeOnClient(client -> {
                for (int scroll = 0; scroll < 20; scroll++) {
                    if (press(client.gui.screen(), click)) {
                        return true;
                    }
                    if (client.gui.screen() instanceof ZaynrMenuScreen menu) {
                        menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, -1);
                    }
                }
                return false;
            });
            context.waitTicks(20);
            boolean open = waitForMenu(context);
            if (!clicked || !open) {
                report.add(name + ": clicked=" + clicked + " menu=" + open + " screen=" + context.computeOnClient(client -> String.valueOf(client.gui.screen())));
                context.takeScreenshot(name + "_failed");
                return;
            }
        }
        take(context, name);
    }

    private void typed(ClientGameTestContext context, String name, String text) {
        close(context);
        context.runOnClient(client -> client.player.connection.sendCommand("zn config"));
        if (!waitForMenu(context)) {
            report.add(name + ": no menu");
            return;
        }
        context.waitTicks(10);
        context.getInput().typeChars(text);
        context.waitTicks(10);
        take(context, name);
    }

    private void take(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(10);
        report.add(name + ": ok " + context.computeOnClient(client -> client.gui.screen().getClass().getSimpleName()));
        context.takeScreenshot(name);
    }

    private static boolean press(GuiEventListener parent, String label) {
        if (parent instanceof AbstractButton button && button.getMessage().getString().toLowerCase(Locale.ROOT).contains(label)) {
            return button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
        }
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                if (press(child, label)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean waitForMenu(ClientGameTestContext context) {
        context.waitTicks(20);
        for (int tick = 0; tick < 100; tick += 5) {
            if (context.computeOnClient(client -> client.gui.screen() instanceof DialogScreen<?>
                    || client.gui.screen() instanceof ZaynrMenuScreen)) {
                return true;
            }
            context.waitTicks(5);
        }
        return false;
    }

    private static void close(ClientGameTestContext context) {
        for (int attempt = 0; attempt < 5 && context.computeOnClient(client -> client.gui.screen() != null); attempt++) {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(10);
        }
    }
}
