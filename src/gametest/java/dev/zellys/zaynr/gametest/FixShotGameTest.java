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
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/**
 * Shots of menu screens at 1920x1080, GUI Scale 3, vanilla and mod, with a check for cut or off screen labels.
 * Runs only with {@code ZC_FIX_SHOTS=<host:port>}; the report is {@code screenshots/fix_<lang>.txt}. The server
 * operator promotes the player after the two administration commands it first runs without permission.
 */
public final class FixShotGameTest implements FabricClientGameTest {
    private static final String PASSWORD = "Fix-" + Long.toHexString(System.nanoTime()) + "-pw1!";
    private static final List<String> MODULES = List.of("core", "auth", "antibot", "toolkit", "ban", "join", "chat",
        "inventory", "clans", "itemedit", "tab", "integrations", "updater", "debug", "servercontrol", "motd", "jail",
        "homes", "warps", "economy", "trades");
    private static final List<String> NEXT = List.of("next", "siguiente", "\u25ba");
    private static final int MAX_PAGES = 15;

    private final List<String> messages = new CopyOnWriteArrayList<>();
    private final List<String> report = new ArrayList<>();
    private String lang;
    private String mode;

    @Override
    public void runTest(ClientGameTestContext context) {
        String address = System.getenv("ZC_FIX_SHOTS");
        if (address == null || address.isBlank()) {
            return;
        }
        lang = System.getenv().getOrDefault("ZC_FIX_LANG", "en");
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> messages.add((overlay ? "[bar] " : "") + message.getString()));
        ActionBar.listen(text -> messages.add("[bar] " + text));
        String previousMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        context.getInput().resizeWindow(1920, 1080);
        context.runOnClient(client -> {
            client.options.guiScale().set(3);
            client.resizeGui();
        });
        join(context, address);
        send(context, "zn auth register " + PASSWORD);
        context.waitTicks(40);
        send(context, "zn auth login " + PASSWORD);
        context.waitTicks(40);
        close(context);

        for (String command : List.of("zn admin", "zn config")) {
            context.waitTicks(60);
            messages.clear();
            send(context, command);
            context.waitTicks(30);
            report.add("denied /" + command + ": " + String.join(" / ", messages));
            context.takeScreenshot("fix_" + lang + "_denied_" + command.replace(' ', '_'));
        }
        // The server operator promotes the player once it sees the second command.
        context.waitTicks(100);

        for (String current : List.of("vanilla", "custom")) {
            mode = current;
            context.runOnClient(client -> {
                ZaynrConfig.get().menu.mode = current;
                dev.zellys.zaynr.ui.ZaynrUiManager.sendMenuMode();
            });
            context.waitTicks(10);
            if (open(context, "zn auth")) {
                inspect(context, "auth_security");
                if (press(context, List.of("persisten"))) {
                    context.waitTicks(30);
                    inspect(context, "auth_security_toggled");
                }
            }
            if (open(context, "zn admin")) {
                inspect(context, "admin_hub");
                if (press(context, List.of("message delivery", "entrega de mensajes"))) {
                    context.waitTicks(20);
                    inspect(context, "delivery");
                    if (press(context, List.of("per message", "por mensaje"))) {
                        context.waitTicks(20);
                        pages(context, "delivery_per_message");
                    }
                    if (open(context, "zn admin") && press(context, List.of("message delivery", "entrega de mensajes"))) {
                        context.waitTicks(20);
                        if (press(context, List.of("per message", "por mensaje"))) {
                            context.waitTicks(20);
                            // The first group of the list: its messages, one button each.
                            if (press(context, List.of("("))) {
                                context.waitTicks(20);
                                pages(context, "delivery_messages");
                            }
                        }
                    }
                }
            }
            for (String module : MODULES) {
                if (open(context, "zn config " + module)) {
                    pages(context, "config_" + module);
                }
            }
        }

        context.runOnClient(client -> {
            ZaynrConfig.get().menu.mode = previousMode;
            try {
                Path out = client.gameDirectory.toPath().resolve("screenshots");
                Files.createDirectories(out);
                Files.write(out.resolve("fix_" + lang + ".txt"), report);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        context.runOnClient(client -> client.disconnect(new TitleScreen(), false));
        context.waitFor(client -> client.level == null, 1200);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(5);
    }

    private void join(ClientGameTestContext context, String address) {
        context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client,
            ServerAddress.parseString(address), new ServerData("fix", address, ServerData.Type.OTHER), false, null));
        for (int tick = 0; tick < 1200 && !context.computeOnClient(client -> client.player != null && client.level != null); tick++) {
            context.waitTick();
            if (tick % 60 == 59) {
                answerGate(context);
            }
        }
        context.waitFor(client -> client.player != null && client.level != null, 1200);
        context.waitTicks(100);
    }

    /** The auth module may ask to register before the player is in the world: fill every field and submit. */
    private void answerGate(ClientGameTestContext context) {
        context.runOnClient(client -> {
            List<GuiEventListener> all = new ArrayList<>();
            if (client.gui.screen() != null) {
                flatten(client.gui.screen(), all);
            }
            boolean filled = false;
            for (GuiEventListener widget : all) {
                if (widget instanceof EditBox box) {
                    box.setValue(PASSWORD);
                    filled = true;
                }
            }
            for (GuiEventListener widget : all) {
                if (filled && widget instanceof AbstractButton button
                        && button.getMessage().getString().toLowerCase().matches(".*(regist|log ?in|iniciar|entrar|submit|enviar).*")) {
                    button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
                    return;
                }
            }
        });
    }

    private void pages(ClientGameTestContext context, String name) {
        for (int page = 1; page <= MAX_PAGES; page++) {
            inspect(context, name + "_p" + page);
            if (!press(context, NEXT)) {
                return;
            }
            context.waitTicks(20);
        }
    }

    private void inspect(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(10);
        String shot = "fix_" + lang + "_" + ("custom".equals(mode) ? "mod" : mode) + "_" + name;
        context.takeScreenshot(shot);
        String problems = context.computeOnClient(client -> {
            List<GuiEventListener> all = new ArrayList<>();
            flatten(client.gui.screen(), all);
            StringBuilder out = new StringBuilder();
            int labels = 0;
            for (GuiEventListener widget : all) {
                if (!(widget instanceof AbstractButton b)) {
                    continue;
                }
                labels++;
                String label = b.getMessage().getString();
                boolean vanillaIcon = b.getWidth() <= 24 && label.length() > 20;
                if (!vanillaIcon && client.font.width(b.getMessage()) > b.getWidth() - 4) {
                    out.append(" CUT '").append(label).append("'");
                }
                if (b.getX() < 0 || b.getX() + b.getWidth() > client.gui.screen().width) {
                    out.append(" OFFSCREEN '").append(label).append("'");
                }
                if (label.contains("delivery.group.") || label.contains("dialog.value")) {
                    out.append(" RAW '").append(label).append("'");
                }
            }
            return client.gui.screen().getClass().getSimpleName() + " buttons=" + labels + out;
        });
        report.add(shot + ": " + problems);
    }

    private boolean open(ClientGameTestContext context, String command) {
        close(context);
        send(context, command);
        for (int tick = 0; tick < 60; tick++) {
            context.waitTick();
            if (context.computeOnClient(client -> isMenu(client.gui.screen()))) {
                context.waitTicks(10);
                return true;
            }
        }
        report.add("NOSCREEN " + mode + " /" + command + ": " + String.join(" / ", messages));
        return false;
    }

    private boolean press(ClientGameTestContext context, List<String> labels) {
        return context.computeOnClient(client -> {
            for (int scroll = 0; scroll < 20; scroll++) {
                List<GuiEventListener> all = new ArrayList<>();
                flatten(client.gui.screen(), all);
                for (GuiEventListener widget : all) {
                    if (widget instanceof AbstractButton button && button.active && button.visible
                            && labels.stream().anyMatch(button.getMessage().getString().toLowerCase()::contains)) {
                        // A vanilla dialog button without an action is drawn as a disabled page arrow.
                        return button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0))
                            && !disabledArrow(button);
                    }
                }
                if (!(client.gui.screen() instanceof ZaynrMenuScreen menu)) {
                    return false;
                }
                menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, -1);
            }
            return false;
        });
    }

    /** Disabled Prev/Next in vanilla dialogs are dark grey buttons that do nothing. */
    private static boolean disabledArrow(AbstractButton button) {
        var color = button.getMessage().getStyle().getColor();
        return color != null && color.getValue() == 0x555555;
    }

    private static boolean isMenu(Screen screen) {
        return screen instanceof DialogScreen<?> || screen instanceof ZaynrMenuScreen;
    }

    private static void flatten(GuiEventListener parent, List<GuiEventListener> out) {
        out.add(parent);
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                flatten(child, out);
            }
        }
    }

    private void send(ClientGameTestContext context, String command) {
        context.runOnClient(client -> client.player.connection.sendCommand(command));
        context.waitTicks(10);
    }

    private static void close(ClientGameTestContext context) {
        for (int attempt = 0; attempt < 5 && context.computeOnClient(client -> client.gui.screen() != null); attempt++) {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(10);
        }
    }
}
