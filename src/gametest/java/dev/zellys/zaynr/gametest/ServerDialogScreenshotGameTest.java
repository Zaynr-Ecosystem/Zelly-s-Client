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

import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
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
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ServerDialogScreenshotGameTest implements FabricClientGameTest {
    private static final String SERVER_ENV = "ZC_SHOT_SERVER";
    private static final int JOIN_TIMEOUT_TICKS = 1200;
    private static final int DIALOG_TIMEOUT_TICKS = 100;

    private record Shot(String name, String command, List<String> clickLabels) {
    }

    private static final List<String> SETUP_COMMANDS = List.of("gamemode creative", "zn homes set base", "zn warps set plaza", "tp @s 300 90 300", "/pos1", "tp @s 305 95 305", "/pos2", "zg region create wetest", "tp @s 80 100 -16");

    private static final String STEP = "->";
    private static final String KEY_K = "key:K";

    private static final List<Shot> SHOTS = List.of(
        new Shot("cfg_nexus_inventory", "zn config", List.of("Inventor")),
        new Shot("cfg_nexus_homes", "zn config", List.of("Chat")),
        new Shot("cfg_nexus_toolkit", "zn config", List.of("Toolkit", "Herramientas")),
        new Shot("cfg_guard_claims", "zg config", List.of("Claims", "Parcelas")),
        new Shot("cfg_guard_logging", "zg config", List.of("Logging", "Registro")),
        new Shot("cfg_guard_graves", "zg config", List.of("Graves &", "Tumbas y")),
        new Shot("nexus_main", "zn", List.of()),
        new Shot("nexus_config", "zn config", List.of()),
        new Shot("nexus_module_settings", "zn config", List.of("Inventor")),
        new Shot("nexus_inventory", "zn inventory", List.of()),
        new Shot("nexus_join", "zn join", List.of()),
        new Shot("nexus_guide", "zn guide", List.of()),
        new Shot("guard_config_claims", "zg config", List.of("Claims", "Parcelas")),
        new Shot("nexus_admin_hub", "zn admin", List.of()),
        new Shot("nexus_admin_itemedit", "zn admin", List.of("Item editor", "Editor de")),
        new Shot("nexus_admin_inventory", "zn admin", List.of("Inventor")),
        new Shot("nexus_about", "zn admin", List.of("About", "Acerca")),
        new Shot("nexus_debug", "zn admin", List.of("System Diagnostics", "Diagnósticos del")),
        new Shot("nexus_guide_wiki", "zn guide", List.of("More help", "Más ayuda")),
        new Shot("nexus_mod_k_screen", KEY_K, List.of()),
        new Shot("nexus_teleport", "zn", List.of("Teletransporte", "Teleportation")),
        new Shot("nexus_homes", "zn homes menu", List.of()),
        new Shot("nexus_warps", "zn warps", List.of()),
        new Shot("nexus_clans", "zn clans", List.of()),
        new Shot("guard_user_hub", "zg", List.of()),
        new Shot("guard_regions", "zg", List.of("Regiones y claims", "Regions & Claims")),
                new Shot("guard_stones", "zg", List.of("Piedras de protección", "Protection Stones")),
        new Shot("guard_graves", "zg", List.of("Tumbas y Recuperación", "Graves & Recovery")),
        new Shot("guard_combat", "zg", List.of("Combate y PvP", "Combat & PvP")),
        new Shot("guard_admin_hub", "zg admin", List.of()),
        new Shot("guard_logging", "zg log", List.of()),
        new Shot("guard_blacklist", "zg blacklist", List.of()),
        new Shot("guard_antixray", "zg antixray", List.of()),
        new Shot("guard_language", "zg lang menu", List.of()),
        new Shot("guard_log_purge", "zg log", List.of("Purgar registros antiguos", "Purge Old Logs")),
        new Shot("guard_blacklist_add_name", "zg blacklist", List.of("Añadir por nombre", "Add by name")),
        new Shot("guard_region_flags", "zg", List.of("Regiones y claims", "Regions & Claims", STEP, "Flags de región", "Region Flags")),
        new Shot("guard_region_delete", "zg", List.of("Regiones y claims", "Regions & Claims", STEP, "Borrar región", "Delete Region")),
        new Shot("guard_blacklist_remove_confirm", "zg blacklist", List.of("Quitar TNT", "Remove TNT")),
        new Shot("claim_menu", "zg claim menu", List.of()),
        new Shot("claim_permissions", "zg claim menu", List.of("Permisos", "Permissions")),
        new Shot("claim_selector", "zg claim locate", List.of()),
        new Shot("claim_world_borders", "zg claim borders", List.of()),
        new Shot("claim_world_locate", "zg claim locate", List.of()),
        new Shot("claim_world_rename", "zg claim rename Mi base", List.of()),
        new Shot("claim_world_greeting", "zg claim greeting Bienvenido a mi base", List.of()),
        new Shot("claim_world_wand", "zg claim wand", List.of()),
        new Shot("claim_world_cancel", "zg claim cancel", List.of())
    );

    private static final List<String> CLAIM_PLATFORM = List.of("fill 398 200 398 409 200 409 stone", "tp @s 400 201 400 0 90", "zg claim create");

    @Override
    public void runTest(ClientGameTestContext context) {
        String address = System.getenv(SERVER_ENV);
        if (address == null || address.isBlank()) {
            return;
        }
        String previousMode = context.computeOnClient(client -> dev.zellys.zaynr.config.ZaynrConfig.get().menu.mode);
        context.runOnClient(client -> dev.zellys.zaynr.config.ZaynrConfig.get().menu.mode = "custom");
        context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client,
            ServerAddress.parseString(address), new ServerData("screenshots", address, ServerData.Type.OTHER), false, null));
        context.waitFor(client -> client.player != null && client.level != null, JOIN_TIMEOUT_TICKS);
        context.waitTicks(40);
        String onlyJoin = System.getenv("ZC_SHOT_ONLY");
        if (onlyJoin != null && onlyJoin.startsWith("nexus")) {
            context.takeScreenshot("nexus_join_quit_chat");
        }
        context.waitTicks(60);
        for (String command : SETUP_COMMANDS) {
            context.runOnClient(client -> client.player.connection.sendCommand(command));
            context.waitTicks(20);
        }
        closeScreen(context);
        String only0 = System.getenv("ZC_SHOT_ONLY");
        if (only0 != null && only0.startsWith("claim")) {
            for (String command : CLAIM_PLATFORM) {
                context.runOnClient(client -> client.player.connection.sendCommand(command));
                context.waitTicks(20);
            }
            context.getInput().pressMouse(1);
            context.waitTicks(10);
            context.runOnClient(client -> client.player.connection.sendCommand("tp @s 407 201 407 0 90"));
            context.waitTicks(20);
            context.getInput().pressMouse(1);
            context.waitTicks(20);
            context.runOnClient(client -> client.player.connection.sendCommand("zg claim confirm"));
            context.waitTicks(30);
        }

        List<String> report = new ArrayList<>();
        report.add("handshake: hello_sent=" + dev.zellys.zaynr.ui.ZaynrUiManager.isHelloSent()
            + " can_send=" + context.computeOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(dev.zellys.zaynr.ui.network.ZaynrPayload.TYPE))
            + " connected=" + dev.zellys.zaynr.ui.ZaynrUiManager.isConnectedToNexus()
            + " ui_menus=" + dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("ui_menus"));
        String only = System.getenv("ZC_SHOT_ONLY");
        for (Shot shot : SHOTS) {
            if (only != null && !only.isBlank() && !shot.name().startsWith(only)) {
                continue;
            }
            report.add(shot.name() + ": " + capture(context, shot));
            closeScreen(context);
        }
        context.runOnClient(client -> {
            try {
                Files.write(client.gameDirectory.toPath().resolve("screenshots").resolve("dialog_report.txt"), report);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot write the screenshot report", e);
            }
        });
        context.runOnClient(client -> dev.zellys.zaynr.config.ZaynrConfig.get().menu.mode = previousMode);
        context.runOnClient(client -> client.disconnect(new TitleScreen(), false));
        context.waitFor(client -> client.level == null, JOIN_TIMEOUT_TICKS);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(5);
    }

    private static String capture(ClientGameTestContext context, Shot shot) {
        if (KEY_K.equals(shot.command())) {
            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitTicks(40);
            context.runOnClient(client -> client.gui.toastManager().clear());
            return "ok " + context.takeScreenshot(shot.name()).getFileName();
        }
        context.runOnClient(client -> client.player.connection.sendCommand(shot.command()));
        if (shot.name().startsWith("claim_world")) {
            context.waitTicks(30);
            return "ok " + context.takeScreenshot(shot.name()).getFileName();
        }
        if (!waitForDialog(context)) {
            return "no dialog after /" + shot.command() + " screen=" + context.computeOnClient(client -> String.valueOf(client.gui.screen()));
        }
        List<List<String>> steps = new java.util.ArrayList<>();
        List<String> current = new java.util.ArrayList<>();
        for (String label : shot.clickLabels()) {
            if (STEP.equals(label)) {
                steps.add(current);
                current = new java.util.ArrayList<>();
            } else {
                current.add(label);
            }
        }
        if (!current.isEmpty()) {
            steps.add(current);
        }
        for (List<String> step : steps) {
            boolean clicked = context.computeOnClient(client -> {
                for (int scroll = 0; scroll < 20; scroll++) {
                    if (pressButton(client.gui.screen(), step)) {
                        return true;
                    }
                    if (!(client.gui.screen() instanceof ZaynrMenuScreen menu)) {
                        return false;
                    }
                    menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, -1);
                }
                return false;
            });
            if (!clicked) {
                return "button not found: " + step;
            }
            context.waitTicks(10);
            if (!waitForDialog(context)) {
                return "no dialog after clicking " + step;
            }
        }
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(10);
        Path file = context.takeScreenshot(shot.name());
        return "ok " + file.getFileName();
    }

    private static boolean pressButton(GuiEventListener parent, List<String> labels) {
        if (parent instanceof AbstractButton button && labels.stream().anyMatch(l -> button.getMessage().getString().toLowerCase().contains(l.toLowerCase()))) {
            return button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
        }
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                if (pressButton(child, labels)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean waitForDialog(ClientGameTestContext context) {
        for (int tick = 0; tick < DIALOG_TIMEOUT_TICKS; tick += 5) {
            if (context.computeOnClient(client -> client.gui != null && (client.gui.screen() instanceof DialogScreen<?>
                    || client.gui.screen() instanceof ZaynrMenuScreen))) {
                return true;
            }
            context.waitTicks(5);
        }
        return false;
    }

    private static void closeScreen(ClientGameTestContext context) {
        for (int attempt = 0; attempt < 5 && context.computeOnClient(client -> client.gui != null && client.gui.screen() != null); attempt++) {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(10);
        }
    }
}
