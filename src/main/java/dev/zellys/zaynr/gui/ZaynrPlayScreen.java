/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr.gui;

import dev.zellys.zaynr.config.ZaynrConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/** The menu behind "Play" on the title screen: direct server, server list and singleplayer, each switched on in the settings. */
public final class ZaynrPlayScreen extends Screen {

    public enum Entry {
        DIRECT("zaynr.play.direct", "zaynr.play.direct.tip"),
        SERVER_LIST("zaynr.play.list", "zaynr.play.list.tip"),
        SINGLEPLAYER("zaynr.play.single", "zaynr.play.single.tip");

        final String label;
        final String tip;

        Entry(String label, String tip) {
            this.label = label;
            this.tip = tip;
        }
    }

    private static final int WIDTH = 220;
    private static final int STEP = 26;

    private final Screen parent;

    public ZaynrPlayScreen(Screen parent) {
        super(Component.translatable("zaynr.play.title"));
        this.parent = parent;
    }

    /** The entries the player switched on; a direct server needs an address. */
    public static List<Entry> entries(ZaynrConfig.MenuConfig menu) {
        List<Entry> list = new ArrayList<>();
        if (menu.playDirect && menu.serverAddress != null && !menu.serverAddress.isBlank()) {
            list.add(Entry.DIRECT);
        }
        if (menu.playServerList) {
            list.add(Entry.SERVER_LIST);
        }
        if (menu.playSingleplayer) {
            list.add(Entry.SINGLEPLAYER);
        }
        return list;
    }

    static void run(Screen from, Entry entry) {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        switch (entry) {
            case DIRECT -> {
                ZaynrConfig.MenuConfig menu = ZaynrConfig.get().menu;
                String name = menu.serverName == null || menu.serverName.isBlank()
                    ? Component.translatable("zaynr.server.default_name").getString() : menu.serverName;
                ConnectScreen.startConnecting(from, client, ServerAddress.parseString(menu.serverAddress),
                    new ServerData(name, menu.serverAddress, ServerData.Type.OTHER), false, null);
            }
            case SERVER_LIST -> client.gui.setScreen(new JoinMultiplayerScreen(from));
            default -> client.gui.setScreen(new SelectWorldScreen(from));
        }
    }

    @Override
    protected void init() {
        List<Entry> entries = entries(ZaynrConfig.get().menu);
        int x = (this.width - WIDTH) / 2;
        int top = Math.max(40, (this.height - (entries.size() + 2) * STEP) / 2 + 10);
        int y = top;
        for (Entry entry : entries) {
            this.addRenderableWidget(Button.builder(Component.translatable(entry.label), b -> run(this.parent, entry))
                .bounds(x, y, WIDTH, 20).tooltip(Tooltip.create(Component.translatable(entry.tip))).build());
            y += STEP;
        }
        this.addRenderableWidget(Button.builder(Component.translatable("zaynr.menu.settings_btn"),
            b -> this.minecraft.gui.setScreen(new ZaynrConfigScreen(this)))
            .bounds(x, y, WIDTH, 20).tooltip(Tooltip.create(Component.translatable("zaynr.play.settings.tip"))).build());
        y += STEP;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose())
            .bounds(x, y, WIDTH, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int count = entries(ZaynrConfig.get().menu).size() + 2;
        int top = Math.max(40, (this.height - count * STEP) / 2 + 10);
        int x = (this.width - WIDTH) / 2;
        DialogThemeRenderer.window(extractor, x - 14, top - 36, WIDTH + 28, count * STEP + 46, top - 36 + 24);
        extractor.centeredText(this.font, this.title, this.width / 2, top - 28, 0xFFB79CFF);
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
