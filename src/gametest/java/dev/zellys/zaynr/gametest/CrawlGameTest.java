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
import com.mojang.brigadier.suggestion.Suggestions;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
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
 * Persona walk: every command the player's own tab completion offers and every button reachable from the root
 * menus, in vanilla and mod rendering. Rows go to {@code screenshots/crawl_<persona>.tsv}
 * (time, mode, kind, path, outcome, screen, notes); one shot per distinct screen.
 */
public final class CrawlGameTest implements FabricClientGameTest {
    private static final String SERVER_ENV = "ZC_CRAWL_SERVER";
    private static final int JOIN_TICKS = 1200;
    /** The server kicks a non-op who sends commands faster than one per 20 ticks ("Kicked for spamming"). */
    private static final int COMMAND_PACE_TICKS = 20;
    private static final Pattern PLUGIN_LINE = Pattern.compile("\\[(ZN|ZG|BPR)]");
    private static final int TREE_DEPTH = 4;
    private static final int WIDE_LEVEL = 12;
    private static final int MAX_PATH = 5;
    private static final int MAX_BUTTONS_PER_SCREEN = 40;
    private static final List<String> ROOTS = List.of("zn", "zg", "bp");
    private static final List<String> MENU_ROOTS = List.of("zn", "zn admin", "zg", "zg admin", "bp user", "bp admin",
        "zn config", "zg config", "zn guide", "zg claim");
    private static final Pattern NOT_WALKED = Pattern.compile("^(zg debug e2e|zn zellysguard)\\b|debug e2e|updater (download|install)");
    private static final Pattern ENDS_SESSION = Pattern.compile("^zn (servercontrol (stop|restart)|auth (logout|unregister|changepassword))");
    private static final Pattern DESTRUCTIVE = Pattern.compile("\\b(ban|banip|tempban|tempbanip|kick|kickall|suspend|jail|togglejail|kill|burn|mute|nuke|sudo|data|authdata|erase)\\b");
    private static final Pattern LATE = Pattern.compile("\\b(recommended|reload|import|lang|language|setup|disable|toggle|data|authdata)\\b");
    private static final Pattern SKIP_BUTTON = Pattern.compile("(?i)(stop server|restart server|shut ?down|apagar|reiniciar|detener el servidor|disconnect|desconectar|log ?out|cerrar sesi|unregister|delete (my )?account|eliminar (mi )?cuenta)");
    private static final Pattern RAW_KEY = Pattern.compile("(?<![\\w./:-])(?:[a-z][a-z0-9_]*\\.){2,}[a-z][a-z0-9_]*|\\b[A-Z]{3,}(?:_[A-Z0-9]+){2,}\\b|%s|\\{[a-z_]+\\}|</?(?:red|gray|gold|green|yellow|white|aqua)>");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final List<String> MESSAGES = new CopyOnWriteArrayList<>();
    private static final String PASSWORD = "E1-crawl-pass7";
    private static final Pattern SUBMIT = Pattern.compile("(?i)(regist|log ?in|sign|iniciar|entrar|acceder|confirm|submit|enviar|continu)");

    private String persona;
    private String address;
    private String mode;
    private Path rows;
    private final Set<String> shot = new HashSet<>();
    private int shots;

    private record Step(String label, int occurrence) {
    }

    private record Button(String label, int occurrence, boolean active) {
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        address = System.getenv(SERVER_ENV);
        if (address == null || address.isBlank()) {
            return;
        }
        persona = System.getenv().getOrDefault("ZC_CRAWL_PERSONA", "player");
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> MESSAGES.add(message.getString()));
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> MESSAGES.add(message.getString()));
        // Only our prefixed lines count: a HUD that refreshes the action bar must not look like a reply.
        ActionBar.listen(line -> {
            if (PLUGIN_LINE.matcher(line).find()) {
                MESSAGES.add(line);
            }
        });
        String previousMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        // Recommended client setup (documented in the wiki): 1920x1080 window, GUI Scale 3.
        context.getInput().resizeWindow(1920, 1080);
        context.runOnClient(client -> {
            client.options.guiScale().set(3);
            client.resizeGui();
        });
        rows = context.computeOnClient(client -> client.gameDirectory.toPath().resolve("screenshots").resolve("crawl_" + persona + ".tsv"));
        try {
            Files.createDirectories(rows.getParent());
            Files.writeString(rows, "");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        join(context);
        shootNow(context, persona + "_join");
        send(context, "zn auth register " + PASSWORD);
        context.waitTicks(40);
        send(context, "zn auth login " + PASSWORD);
        context.waitTicks(40);
        close(context);

        String only = System.getenv("ZC_CRAWL_MODES");
        List<String> modes = only == null || only.isBlank() ? List.of("vanilla", "custom") : List.of(only.split(","));
        LinkedHashSet<String> screenCommands = new LinkedHashSet<>();
        for (String m : modes) {
            mode = m;
            setMode(context, m);
            close(context);
            send(context, "zn auth login " + PASSWORD);
            context.waitTicks(40);
            List<String> roots = new ArrayList<>(MENU_ROOTS);
            crawlMenus(context, roots);
            List<String> commands = "vanilla".equals(m) || screenCommands.isEmpty() ? commandLines(context) : new ArrayList<>(screenCommands);
            walkCommands(context, commands, screenCommands);
        }
        row("-", "done", persona, "PASS", "", "shots=" + shots);
        setMode(context, previousMode);
        context.runOnClient(client -> client.disconnect(new TitleScreen(), false));
        context.waitFor(client -> client.level == null, JOIN_TICKS);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(5);
    }

    private void join(ClientGameTestContext context) {
        context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client,
            ServerAddress.parseString(address), new ServerData("crawl", address, ServerData.Type.OTHER), false, null));
        for (int tick = 0; tick < JOIN_TICKS && !context.computeOnClient(client -> client.player != null && client.level != null); tick++) {
            context.waitTick();
            if (tick % 60 == 59) {
                answerGate(context);
            }
        }
        context.waitFor(client -> client.player != null && client.level != null, JOIN_TICKS);
        context.waitTicks(100);
    }

    /** The auth module asks to register or log in before the player is in the world: shoot it, fill it, submit. */
    private void answerGate(ClientGameTestContext context) {
        String screen = context.computeOnClient(client -> client.gui.screen() == null ? "none"
            : client.gui.screen().getClass().getSimpleName() + " " + client.gui.screen().getTitle().getString());
        shootNow(context, persona + "_gate_" + (++shots));
        if (screen.startsWith("DisconnectedScreen")) {
            row("-", "gate", screen, "FAIL", screen, "the server refused the join; see the shot");
            throw new AssertionError("disconnected while joining: " + screen);
        }
        String result = context.computeOnClient(client -> {
            if (client.gui.screen() == null) {
                return "no screen";
            }
            List<GuiEventListener> all = new ArrayList<>();
            flatten(client.gui.screen(), all);
            int filled = 0;
            for (GuiEventListener widget : all) {
                if (widget instanceof EditBox box) {
                    // Generated test password for the throwaway localhost server.
                    box.setValue(PASSWORD);
                    filled++;
                }
            }
            StringBuilder labels = new StringBuilder();
            for (GuiEventListener widget : all) {
                if (widget instanceof AbstractButton button) {
                    labels.append('[').append(button.getMessage().getString()).append(']');
                }
            }
            if (filled > 0) {
                for (GuiEventListener widget : all) {
                    if (widget instanceof AbstractButton button && SUBMIT.matcher(button.getMessage().getString()).find()) {
                        button.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
                        return "submitted " + filled + " fields with '" + button.getMessage().getString() + "'";
                    }
                }
            }
            return "fields=" + filled + " buttons=" + labels;
        });
        row("-", "gate", screen, result.startsWith("submitted") ? "PASS" : "CHECK", screen, result);
        context.waitTicks(40);
    }

    private static void flatten(GuiEventListener parent, List<GuiEventListener> out) {
        out.add(parent);
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                flatten(child, out);
            }
        }
    }

    /** Keeps the walk alive: respawn after a death, rejoin after a kick. Returns a note when it had to. */
    private String recover(ClientGameTestContext context) {
        if (context.computeOnClient(client -> client.level == null || client.player == null)) {
            String reason = context.computeOnClient(client -> String.valueOf(client.gui.screen() == null ? "?" : client.gui.screen().getTitle().getString()));
            context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
            context.waitTicks(40);
            join(context);
            send(context, "zn auth login " + PASSWORD);
            context.waitTicks(40);
            close(context);
            setMode(context, mode);
            return "disconnected: " + reason;
        }
        if (context.computeOnClient(client -> !client.player.isAlive())) {
            context.runOnClient(client -> client.player.respawn());
            context.waitTicks(60);
            close(context);
            return "player died";
        }
        return "";
    }

    // ------------------------------------------------------------------ commands

    private List<String> commandLines(ClientGameTestContext context) {
        List<String> out = new ArrayList<>();
        for (String root : ROOTS) {
            walkTree(context, root, TREE_DEPTH, out);
        }
        out.sort((a, b) -> Boolean.compare(LATE.matcher(a).find(), LATE.matcher(b).find()));
        return out;
    }

    private void walkTree(ClientGameTestContext context, String line, int depth, List<String> out) {
        if (NOT_WALKED.matcher(line).find()) {
            return;
        }
        out.add(line);
        if (depth == 0) {
            return;
        }
        CompletableFuture<Suggestions> future = context.computeOnClient(client -> {
            var connection = client.player.connection;
            var dispatcher = connection.getCommands();
            return dispatcher.getCompletionSuggestions(dispatcher.parse(line + " ", connection.getSuggestionsProvider()));
        });
        for (int i = 0; i < 40 && !future.isDone(); i++) {
            context.waitTick();
        }
        if (!future.isDone()) {
            return;
        }
        String self = context.computeOnClient(client -> client.player.getGameProfile().name());
        List<String> words = future.join().getList().stream().map(s -> s.getText()).filter(w -> !w.startsWith("<")).toList();
        boolean wide = words.size() > WIDE_LEVEL;
        for (String word : wide ? words.subList(0, 2) : words) {
            String arg = word.equals(self) && DESTRUCTIVE.matcher(line).find() ? "E1Nobody" : word;
            walkTree(context, line + " " + arg, wide ? 0 : depth - 1, out);
        }
    }

    private void walkCommands(ClientGameTestContext context, List<String> commands, Set<String> screenCommands) {
        for (String command : commands) {
            if (ENDS_SESSION.matcher(command).find()) {
                row(mode, "command", command, "SKIP", "", "ends the server; run by the server pass");
                continue;
            }
            close(context);
            MESSAGES.clear();
            send(context, command);
            String screen = await(context, null);
            String notes = "";
            String outcome;
            if (screen != null) {
                screenCommands.add(command);
                outcome = "PASS";
                notes = inspect(context, command);
            } else if (!MESSAGES.isEmpty()) {
                outcome = "PASS";
                notes = rawKeys(String.join(" ", MESSAGES));
            } else {
                outcome = "NOREPLY";
            }
            String reply = MESSAGES.isEmpty() ? "" : MESSAGES.get(0);
            String recovered = recover(context);
            row(mode, "command", command, notes.isEmpty() ? outcome : "CHECK", screen == null ? reply : screen,
                (notes + " " + recovered).trim());
        }
        close(context);
    }

    // ------------------------------------------------------------------ menus

    private void crawlMenus(ClientGameTestContext context, List<String> roots) {
        Set<String> seen = new HashSet<>();
        for (String root : roots) {
            recover(context);
            close(context);
            MESSAGES.clear();
            send(context, root);
            String title = await(context, null);
            if (title == null) {
                row(mode, "menu", root, MESSAGES.isEmpty() ? "NOREPLY" : "PASS", String.join(" / ", MESSAGES), "no screen");
                continue;
            }
            String rootNotes = inspect(context, root);
            row(mode, "menu", root, rootNotes.isEmpty() ? "PASS" : "CHECK", title, rootNotes);
            if (!seen.add(signature(context))) {
                continue;
            }
            Deque<List<Step>> queue = new ArrayDeque<>();
            queue.add(List.of());
            while (!queue.isEmpty()) {
                List<Step> path = queue.poll();
                if (!open(context, root, path)) {
                    row(mode, "button", describe(root, path), "CHECK", "", "path could not be replayed");
                    continue;
                }
                List<Button> buttons = buttons(context);
                int pressed = 0;
                for (Button button : buttons) {
                    List<Step> next = new ArrayList<>(path);
                    next.add(new Step(button.label(), button.occurrence()));
                    String name = describe(root, next);
                    if (!button.active()) {
                        row(mode, "button", name, "SKIP", "", "greyed out");
                        continue;
                    }
                    if (SKIP_BUTTON.matcher(button.label()).find() || ++pressed > MAX_BUTTONS_PER_SCREEN) {
                        row(mode, "button", name, "SKIP", "", pressed > MAX_BUTTONS_PER_SCREEN ? "same kind as the first " + MAX_BUTTONS_PER_SCREEN : "ends the session");
                        continue;
                    }
                    if (!open(context, root, path)) {
                        row(mode, "button", name, "CHECK", "", "parent could not be reopened");
                        break;
                    }
                    String before = signature(context);
                    Screen screen = context.computeOnClient(client -> client.gui.screen());
                    MESSAGES.clear();
                    if (!press(context, next.get(next.size() - 1))) {
                        row(mode, "button", name, "CHECK", "", "button not pressable");
                        continue;
                    }
                    String after = await(context, screen);
                    String outcome = "PASS";
                    String notes = "";
                    boolean closed = context.computeOnClient(client -> client.gui.screen() == null);
                    if (after != null) {
                        String signature = signature(context);
                        notes = inspect(context, name);
                        if (signature.equals(before) && MESSAGES.isEmpty()) {
                            outcome = "SAME";
                        } else if (!signature.equals(before) && seen.add(signature) && next.size() < MAX_PATH) {
                            queue.add(next);
                        }
                    } else if (!closed) {
                        String other = context.computeOnClient(client -> client.gui.screen().getClass().getSimpleName());
                        if (context.computeOnClient(client -> client.gui.screen() == screen)) {
                            outcome = MESSAGES.isEmpty() ? "SAME" : "PASS";
                        } else {
                            after = other;
                        }
                    } else if (MESSAGES.isEmpty()) {
                        notes = "closed without a message";
                    }
                    notes = (notes + " " + recover(context)).trim();
                    row(mode, "button", name, "PASS".equals(outcome) && !notes.isEmpty() ? "CHECK" : outcome,
                        after != null ? after : String.join(" / ", MESSAGES), notes);
                }
            }
        }
        close(context);
    }

    private boolean open(ClientGameTestContext context, String root, List<Step> path) {
        close(context);
        send(context, root);
        if (await(context, null) == null) {
            return false;
        }
        for (Step step : path) {
            Screen screen = context.computeOnClient(client -> client.gui.screen());
            if (!press(context, step) || await(context, screen) == null) {
                return false;
            }
        }
        return true;
    }

    private static String describe(String root, List<Step> path) {
        StringBuilder out = new StringBuilder(root);
        path.forEach(s -> out.append(" > ").append(s.label()).append(s.occurrence() > 0 ? " #" + (s.occurrence() + 1) : ""));
        return out.toString();
    }

    /** Buttons by label (and occurrence among equal labels), scrolling the mod screen to reach all of them. */
    private List<Button> buttons(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            List<AbstractButton> found = new ArrayList<>();
            collect(client.gui.screen(), found);
            Map<String, Integer> count = new HashMap<>();
            List<Button> out = new ArrayList<>();
            for (AbstractButton b : found) {
                if (vanillaIcon(b)) {
                    continue;
                }
                String label = b.getMessage().getString().trim();
                int n = count.merge(label, 1, Integer::sum) - 1;
                out.add(new Button(label, n, b.active));
            }
            if (client.gui.screen() instanceof ZaynrMenuScreen menu) {
                Set<String> labels = new HashSet<>(count.keySet());
                for (int scroll = 0; scroll < 30; scroll++) {
                    menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, -1);
                    List<AbstractButton> more = new ArrayList<>();
                    collect(menu, more);
                    for (AbstractButton b : more) {
                        if (labels.add(b.getMessage().getString().trim())) {
                            out.add(new Button(b.getMessage().getString().trim(), 0, b.active));
                        }
                    }
                }
                menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, 100);
            }
            return out;
        });
    }

    private boolean press(ClientGameTestContext context, Step step) {
        boolean ok = context.computeOnClient(client -> {
            for (int scroll = 0; scroll < 30; scroll++) {
                List<AbstractButton> found = new ArrayList<>();
                collect(client.gui.screen(), found);
                // Exact label first; a toggle changes the text after the colon, so fall back to the text before it.
                AbstractButton hit = pick(found, step, false);
                if (hit == null) {
                    hit = pick(found, step, true);
                }
                if (hit != null) {
                    return hit.active && hit.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
                }
                if (!(client.gui.screen() instanceof ZaynrMenuScreen menu)) {
                    return false;
                }
                menu.mouseScrolled(menu.width / 2.0, menu.height / 2.0, 0, -1);
            }
            return false;
        });
        // A dialog button may run a command: same pace as typed commands.
        context.waitTicks(COMMAND_PACE_TICKS);
        return ok;
    }

    private static AbstractButton pick(List<AbstractButton> buttons, Step step, boolean stem) {
        int n = 0;
        for (AbstractButton b : buttons) {
            String label = b.getMessage().getString().trim();
            boolean match = stem ? stem(label).equals(stem(step.label())) : label.equals(step.label());
            if (match && n++ == step.occurrence()) {
                return b;
            }
        }
        return null;
    }

    private static String stem(String label) {
        int colon = label.indexOf(':');
        return colon > 0 ? label.substring(0, colon) : label;
    }

    private static void collect(GuiEventListener parent, List<AbstractButton> out) {
        if (parent instanceof AbstractButton button) {
            out.add(button);
        }
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                collect(child, out);
            }
        }
    }

    // ------------------------------------------------------------------ screens

    /** Waits for a menu screen other than {@code previous}, or for a reply; null when no menu screen appeared. */
    private String await(ClientGameTestContext context, Screen previous) {
        for (int tick = 0; tick < 30; tick++) {
            context.waitTick();
            boolean menu = context.computeOnClient(client -> client.gui.screen() != previous && isMenu(client.gui.screen()));
            if (menu) {
                context.waitTicks(4);
                if (context.computeOnClient(client -> isMenu(client.gui.screen()))) {
                    return context.computeOnClient(client -> client.gui.screen().getTitle().getString());
                }
            }
            if (!menu && !MESSAGES.isEmpty() && tick > 8) {
                break;
            }
        }
        // A button may redisplay the same screen instance (server refresh).
        return previous != null && context.computeOnClient(client -> client.gui.screen() == previous) && !MESSAGES.isEmpty()
            ? context.computeOnClient(client -> client.gui.screen().getTitle().getString()) : null;
    }

    private static boolean isMenu(Screen screen) {
        return screen instanceof DialogScreen<?> || screen instanceof ZaynrMenuScreen;
    }

    private String signature(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            if (client.gui.screen() == null) {
                return "none";
            }
            List<AbstractButton> found = new ArrayList<>();
            collect(client.gui.screen(), found);
            StringBuilder out = new StringBuilder(client.gui.screen().getTitle().getString());
            found.forEach(b -> out.append('|').append(b.getMessage().getString()));
            return out.toString().replaceAll("\\d+", "#");
        });
    }

    /** Shot of a screen not seen yet in this mode, plus cut-off labels and raw keys found on it. */
    private String inspect(ClientGameTestContext context, String path) {
        if (!context.computeOnClient(client -> isMenu(client.gui.screen()))) {
            return "";
        }
        String signature = signature(context);
        if (!shot.add(mode + signature)) {
            return "";
        }
        String slug = path.toLowerCase().replaceAll("[^a-z0-9]+", "_");
        shootNow(context, String.format("%s_%s_%03d_%s", persona, "custom".equals(mode) ? "mod" : "vanilla", ++shots,
            slug.substring(0, Math.min(60, slug.length()))));
        String cut = context.computeOnClient(client -> {
            List<AbstractButton> found = new ArrayList<>();
            collect(client.gui.screen(), found);
            StringBuilder out = new StringBuilder();
            for (AbstractButton b : found) {
                String label = b.getMessage().getString();
                if (!vanillaIcon(b) && client.font.width(b.getMessage()) > b.getWidth() - 4) {
                    out.append(" cut label '").append(label).append("';");
                }
                if (b.getX() < 0 || b.getX() + b.getWidth() > client.gui.screen().width) {
                    out.append(" off screen '").append(label).append("';");
                }
            }
            return out.toString();
        });
        return (cut + " " + rawKeys(signature.replace('|', ' '))).trim();
    }

    /** The client's own 20px "custom screen" warning button: its label is narration, not a server label. */
    private static boolean vanillaIcon(AbstractButton button) {
        return button.getWidth() <= 24 && button.getMessage().getString().length() > 20;
    }

    private static String rawKeys(String text) {
        var matcher = RAW_KEY.matcher(text);
        return matcher.find() ? "raw text '" + matcher.group() + "'" : "";
    }

    private void shootNow(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(2);
        context.takeScreenshot(name);
    }

    private void send(ClientGameTestContext context, String command) {
        context.runOnClient(client -> client.player.connection.sendCommand(command));
        context.waitTicks(COMMAND_PACE_TICKS);
    }

    private void setMode(ClientGameTestContext context, String value) {
        context.runOnClient(client -> {
            ZaynrConfig.get().menu.mode = value;
            dev.zellys.zaynr.ui.ZaynrUiManager.sendMenuMode();
        });
        context.waitTicks(10);
    }

    private void close(ClientGameTestContext context) {
        for (int attempt = 0; attempt < 6 && context.computeOnClient(client -> client.level != null && client.gui.screen() != null); attempt++) {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(3);
        }
        if (context.computeOnClient(client -> client.level != null && client.gui.screen() != null)) {
            context.runOnClient(client -> client.gui.setScreen(null));
            context.waitTicks(2);
        }
    }

    private void row(String m, String kind, String path, String outcome, String screen, String notes) {
        String line = String.join("\t", LocalTime.now().format(TIME), "custom".equals(m) ? "mod" : m, kind, clean(path), outcome, clean(screen), clean(notes)) + "\n";
        try {
            Files.writeString(rows, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String clean(String text) {
        String flat = text == null ? "" : text.replaceAll("[\\t\\r\\n]+", " ");
        return flat.substring(0, Math.min(220, flat.length()));
    }
}
