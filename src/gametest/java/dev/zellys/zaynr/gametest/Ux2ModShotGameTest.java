/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr.gametest;

import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrConfigScreen;
import dev.zellys.zaynr.gui.ZaynrInGameMenuScreen;
import dev.zellys.zaynr.ui.ModChat;
import dev.zellys.zaynr.ui.model.MenuItem;
import dev.zellys.zaynr.ui.model.MenuModel;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Shots and checks of the UX-2 mod fixes at 1920x1080, GUI Scale 3, with no server: the mouse wheel on a vanilla scroll
 * area, the form screen, the footer, the console and the settings. Runs only with {@code ZC_UX2_SHOTS=<es|en>}; the
 * report is {@code screenshots/ux2_<lang>.txt}.
 */
public final class Ux2ModShotGameTest implements FabricClientGameTest {
    private final List<String> report = new ArrayList<>();

    @Override
    public void runTest(ClientGameTestContext context) {
        String lang = System.getenv("ZC_UX2_SHOTS");
        if (lang == null || lang.isBlank()) {
            return;
        }
        String code = lang.equals("es") ? "es_es" : "en_us";
        context.getInput().resizeWindow(1920, 1080);
        context.runOnClient(client -> {
            client.options.guiScale().set(3);
            client.options.languageCode = code;
            client.getLanguageManager().setSelected(code);
            client.resizeGui();
        });
        context.runOnClient(client -> client.reloadResourcePacks());
        context.waitTicks(60);
        String previousMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(10);

        wheelScroll(context, lang);
        form(context, lang);
        footer(context, lang);
        console(context, lang);
        settings(context, lang);
        title(context, lang);

        context.runOnClient(client -> {
            ZaynrConfig.get().menu.mode = previousMode;
            try {
                Files.write(client.gameDirectory.toPath().resolve("screenshots").resolve("ux2_" + lang + ".txt"), report);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot write the screenshot report", e);
            }
        });
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
    }

    /** M-03: the wheel must move a vanilla scroll area (video settings list), not only its scroll bar. */
    private void wheelScroll(ClientGameTestContext context, String lang) {
        context.runOnClient(client -> {
            ZaynrConfig config = ZaynrConfig.get();
            config.animations.enabled = true;
            config.animations.smoothScroll = true;
            config.animations.respectExternalMods = false;
            config.menu.reduceMotion = false;
        });
        context.setScreen(ScrollProbeScreen::new);
        context.waitTicks(10);
        double before = context.computeOnClient(client -> scrollAmount(client.gui.screen()));
        context.getInput().setCursorPos(960, 250);
        context.waitTicks(5);
        context.getInput().scroll(-4);
        context.waitTicks(30);
        double after = context.computeOnClient(client -> scrollAmount(client.gui.screen()));
        context.takeScreenshot("ux2_" + lang + "_wheel_after");
        report.add("smooth scroll enabled: " + dev.zellys.zaynr.anim.ScrollAnimManager.isEnabled());
        report.add("wheel: scrollAmount " + before + " -> " + after + (after > before ? " OK" : " FAIL (did not move)"));
    }

    private static double scrollAmount(Screen screen) {
        return find(screen);
    }

    private static double find(ContainerEventHandler parent) {
        double best = 0;
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractScrollArea area && area.maxScrollAmount() > 0) {
                best = Math.max(best, area.scrollAmount());
            }
            if (child instanceof ContainerEventHandler nested) {
                best = Math.max(best, find(nested));
            }
        }
        return best;
    }

    private static MenuModel model(String id, String title, List<String> body, List<MenuItem> items, Map<String, String> properties) {
        MenuModel model = new MenuModel(id, title, 3);
        model.setBody(body);
        model.setItems(items);
        model.setProperties(properties);
        return model;
    }

    /** M-04: a form from the server in the custom style, with all four kinds of field. */
    private void form(ClientGameTestContext context, String lang) {
        String fields = "[{\"key\":\"desc\",\"type\":\"text\",\"label\":\"" + ("es".equals(lang) ? "Nueva descripción" : "New description")
            + "\",\"initial\":\"Clan de amigos\",\"maxLength\":64},"
            + "{\"key\":\"open\",\"type\":\"toggle\",\"label\":\"" + ("es".equals(lang) ? "Clan abierto" : "Open clan") + "\",\"initial\":\"true\"},"
            + "{\"key\":\"limit\",\"type\":\"slider\",\"label\":\"" + ("es".equals(lang) ? "Máximo de miembros" : "Member limit")
            + "\",\"min\":2,\"max\":20,\"step\":1,\"initial\":\"8\"},"
            + "{\"key\":\"color\",\"type\":\"dropdown\",\"label\":\"Color\",\"initial\":\"b\",\"options\":[{\"id\":\"a\",\"label\":\"Verde\"},{\"id\":\"b\",\"label\":\"Azul\"}]}]";
        MenuModel model = model("ux2_form", "es".equals(lang) ? "Editar descripción" : "Edit description",
            List.of(("es".equals(lang) ? "Inicio > Clanes" : "Home > Clans")), List.of(),
            Map.of("fields", fields, "inputConfirmLabel", "es".equals(lang) ? "Guardar" : "Save"));
        context.setScreen(() -> new ZaynrMenuScreen(model));
        context.waitTicks(20);
        context.takeScreenshot("ux2_" + lang + "_form");
        report.add("form: shown");
    }

    /** M-05: Prev | Back | Next in the footer and the menu switch in the title bar's corner. */
    private void footer(ClientGameTestContext context, String lang) {
        List<MenuItem> items = new ArrayList<>();
        String[] names = {"Casas", "Warps", "Clanes", "Economía", "Comercio", "Teletransporte", "Chat", "Inventario"};
        for (int i = 0; i < names.length; i++) {
            items.add(new MenuItem(i, "minecraft:paper", names[i], List.of(), 1, "open_" + i));
        }
        MenuItem next = new MenuItem(50, "minecraft:spectral_arrow", "Next", List.of(), 1, "next");
        next.setProperties(Map.of("role", "next"));
        MenuItem prev = new MenuItem(48, "minecraft:spectral_arrow", "Prev", List.of(), 1, "prev");
        prev.setProperties(Map.of("role", "prev", "disabled", "true"));
        MenuItem home = new MenuItem(49, "minecraft:compass", "Home", List.of(), 1, "home");
        home.setProperties(Map.of("role", "home"));
        items.add(prev);
        items.add(home);
        items.add(next);
        MenuModel paged = model("ux2_footer", "es".equals(lang) ? "Menú del servidor" : "Server menu", List.of(), items, Map.of());
        context.setScreen(() -> new ZaynrMenuScreen(paged));
        context.waitTicks(20);
        context.takeScreenshot("ux2_" + lang + "_footer");
        report.add("footer: shown");
    }

    /** M-02: a long answer shows whole in the hub console; M-01: the prefix and wording are neutral. */
    private void console(ClientGameTestContext context, String lang) {
        String long_ = "es".equals(lang)
            ? "§aZizGay miembros: Victorgugug, Alpha, Bravo, Charlie, Delta, Echo, Foxtrot, Golf, Hotel, India, Juliett, Kilo, Lima, Mike"
            : "§aZizGay members: Victorgugug, Alpha, Bravo, Charlie, Delta, Echo, Foxtrot, Golf, Hotel, India, Juliett, Kilo, Lima, Mike";
        context.setScreen(() -> new ZaynrInGameMenuScreen(new TitleScreen()));
        context.waitTicks(20);
        context.runOnClient(client -> {
            if (client.gui.screen() instanceof ZaynrInGameMenuScreen hub) {
                hub.handleServerMessage(long_, "ok");
            }
        });
        context.waitTicks(5);
        context.takeScreenshot("ux2_" + lang + "_console");
        String prefixed = context.computeOnClient(client -> ModChat.say("zaynr.menu.mode_toggled",
            net.minecraft.network.chat.Component.translatable("zaynr.menu.mode.custom")).getString());
        report.add("chat line: " + prefixed);
    }

    /** M-01 and the new settings: the neutral title, the chat prefix box, the colour and console cards. */
    private void settings(ClientGameTestContext context, String lang) {
        context.setScreen(() -> new ZaynrConfigScreen(new TitleScreen()));
        context.waitTicks(15);
        context.takeScreenshot("ux2_" + lang + "_settings");
        context.runOnClient(client -> {
            try {
                java.lang.reflect.Field tab = ZaynrConfigScreen.class.getDeclaredField("activeTab");
                tab.setAccessible(true);
                tab.setInt(client.gui.screen(), 3);
                client.gui.screen().resize(client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        context.waitTicks(10);
        context.takeScreenshot("ux2_" + lang + "_settings_speed");
        report.add("settings: shown");
    }

    /** MOD-1: settings button on the title screen, the Play menu and the Play tab of the settings. */
    private void title(ClientGameTestContext context, String lang) {
        context.setScreen(dev.zellys.zaynr.gui.ZaynrTitleScreen::new);
        context.waitTicks(30);
        context.takeScreenshot("ux2_" + lang + "_title");
        context.setScreen(() -> new dev.zellys.zaynr.gui.ZaynrPlayScreen(new TitleScreen()));
        context.waitTicks(10);
        context.takeScreenshot("ux2_" + lang + "_play");
        context.setScreen(() -> new ZaynrConfigScreen(new TitleScreen()));
        context.waitTicks(10);
        context.runOnClient(client -> {
            try {
                java.lang.reflect.Field tab = ZaynrConfigScreen.class.getDeclaredField("activeTab");
                tab.setAccessible(true);
                tab.setInt(client.gui.screen(), 4);
                client.gui.screen().resize(client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        context.waitTicks(10);
        context.takeScreenshot("ux2_" + lang + "_settings_play");
        report.add("title/play: shown");
    }

    /** Same widget a server dialog uses for its body: a ScrollableLayout holding 40 buttons. */
    private static final class ScrollProbeScreen extends Screen {
        ScrollProbeScreen() {
            super(net.minecraft.network.chat.Component.literal("probe"));
        }

        @Override
        protected void init() {
            net.minecraft.client.gui.layouts.LinearLayout column = net.minecraft.client.gui.layouts.LinearLayout.vertical().spacing(4);
            for (int i = 0; i < 40; i++) {
                column.addChild(net.minecraft.client.gui.components.Button.builder(
                    net.minecraft.network.chat.Component.literal("Button " + i), b -> { }).width(150).build());
            }
            net.minecraft.client.gui.components.ScrollableLayout scroll =
                new net.minecraft.client.gui.components.ScrollableLayout(this.minecraft, column, 120);
            scroll.arrangeElements();
            scroll.setX((this.width - scroll.getWidth()) / 2);
            scroll.setY(20);
            scroll.visitWidgets(this::addRenderableWidget);
        }
    }
}
