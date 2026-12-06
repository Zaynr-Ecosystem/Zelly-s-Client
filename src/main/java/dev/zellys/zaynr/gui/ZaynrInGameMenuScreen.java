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
package dev.zellys.zaynr.gui;

import dev.zellys.zaynr.ui.ZaynrTheme;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.model.HubDataModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** The in-game hub: a panel of tabs that runs the server's commands. Each tab lives in its own Hub class. */
public final class ZaynrInGameMenuScreen extends Screen {

    private static final int ENTER_KEY = 257;
    private static final int KEYPAD_ENTER_KEY = 335;
    private static final int REFRESH_DELAY_TICKS = 10;

    private final Screen parent;
    private HubDataModel hubData;
    private int currentTab = 0;
    private int pendingHubRefreshTicks = 0;

    private final Deque<String> tabHistory = new ArrayDeque<>();
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();
    private final HubConsole console = new HubConsole();

    private final HubHomesTab homesTab = new HubHomesTab(this);
    private final HubWarpsTab warpsTab = new HubWarpsTab(this);
    private final HubTravelTab travelTab = new HubTravelTab(this, homesTab, warpsTab);
    private final HubClansTab clansTab = new HubClansTab(this);
    private final HubGuardTabs guardTabs = new HubGuardTabs(this);
    private final HubCreditsTab creditsTab = new HubCreditsTab(this);
    private final HubModSettingsTab modSettingsTab = new HubModSettingsTab(this);

    public ZaynrInGameMenuScreen(Screen parent) {
        super(Component.translatable("zaynr.hub.title"));
        this.parent = parent;
        this.hubData = ZaynrUiManager.getLastHubData();
    }

    public void setFeedbackMessage(String message, int color) {
        this.console.set(message, color);
    }

    public void handleServerMessage(String message, String status) {
        this.console.setFromServer(message, status);
    }

    public void updateHubData(HubDataModel updated) {
        if (updated != null) {
            this.hubData = updated;
            this.rebuildAll();
        }
    }

    public void selectTabByKey(String tabKey) {
        int idx = buildTabIds().indexOf(tabKey);
        switchTab(idx);
    }

    // What the tab classes of this package use; the screen keeps the widgets, the data and the command line.

    HubDataModel hubData() {
        return this.hubData;
    }

    Font font() {
        return this.font;
    }

    void addContent(AbstractWidget widget) {
        this.contentWidgets.add(widget);
        this.addRenderableWidget(widget);
    }

    void refreshHubSoon() {
        this.pendingHubRefreshTicks = REFRESH_DELAY_TICKS;
    }

    void openCredits() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(new ZaynrCreditsScreen(this, false));
        }
    }

    String backTarget(List<String> tabs, String active) {
        return HubTabs.backTab(this.tabHistory, tabs, active);
    }

    void goBack(String target) {
        while (!this.tabHistory.isEmpty() && !this.tabHistory.pop().equals(target)) {
            // drops the tabs visited after the target
        }
        showTab(buildTabIds().indexOf(target));
    }

    void executeServerCommand(String command) {
        Minecraft client = Minecraft.getInstance();
        ZaynrTheme.click();
        if (client.player != null) {
            this.setFeedbackMessage(Component.translatable("zaynr.hub.sent_prefix", command).getString(), HubConsole.COLOR_SENT);
            ZaynrUiManager.sendOrigin("zc_hub");
            client.player.connection.sendCommand(command);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fill(0, 0, this.width, this.height, 0xB0080A0E);
    }

    @Override
    protected void init() {
        super.init();
        this.rebuildAll();
    }

    private List<String> buildTabIds() {
        return HubTabs.tabKeysFor(ZaynrUiManager.getActiveProfile(), this.hubData);
    }

    private void rebuildAll() {
        for (AbstractWidget widget : this.contentWidgets) {
            this.removeWidget(widget);
        }
        this.contentWidgets.clear();
        this.clearWidgets();

        HubLayout layout = HubLayout.compute(this.width, this.height);
        addHeaderButtons(layout);

        List<String> tabs = buildTabIds();
        if (this.currentTab >= tabs.size()) {
            this.currentTab = 0;
        }
        addTabButtons(layout, tabs);
        this.initTabContent();
    }

    private void addHeaderButtons(HubLayout layout) {
        if (this.hubData != null && this.hubData.isAdmin) {
            Button znAdminBtn = new ZaynrButton(
                layout.panelRight() - 134, layout.headerBtnY(), 52, 16,
                Component.translatable("zaynr.hub.header.zn_admin"),
                button -> this.executeServerCommand("zn admin")
            );
            znAdminBtn.setTooltip(HubEntries.entryTooltip("zaynr.hub.header.zn_admin", "zn admin"));
            this.addRenderableWidget(znAdminBtn);

            Button zgAdminBtn = new ZaynrButton(
                layout.panelRight() - 78, layout.headerBtnY(), 52, 16,
                Component.translatable("zaynr.hub.header.zg_admin"),
                button -> this.executeServerCommand("zg admin")
            );
            zgAdminBtn.setTooltip(HubEntries.entryTooltip("zaynr.hub.header.zg_admin", "zg admin"));
            this.addRenderableWidget(zgAdminBtn);
        }

        this.addRenderableWidget(new ZaynrButton(
            layout.panelRight() - 22, layout.headerBtnY(), 16, 16,
            Component.translatable("zaynr.hub.close_symbol"),
            button -> this.onClose()
        ));
    }

    private void addTabButtons(HubLayout layout, List<String> tabs) {
        int[] tabWidths = HubTabs.tabWidths(tabs.stream().mapToInt(key -> this.font.width(Component.translatable(key)) + 10).toArray(),
            layout.panelWidth() - 28 - 4 * (tabs.size() - 1));
        int tabX = layout.panelX() + 14;

        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            Button tabBtn = new ZaynrTabButton(
                tabX, layout.tabY(), tabWidths[i], layout.tabH(),
                Component.translatable(tabs.get(i)),
                index == this.currentTab,
                button -> switchTab(index)
            );
            tabBtn.setTooltip(Tooltip.create(Component.translatable(tabs.get(i) + ".tooltip")));
            tabX += tabWidths[i] + 4;
            this.addRenderableWidget(tabBtn);
        }
    }

    void rebuildContent() {
        for (AbstractWidget widget : this.contentWidgets) {
            this.removeWidget(widget);
        }
        this.contentWidgets.clear();
        this.homesTab.clearInput();
        this.clansTab.clearInputs();
        this.initTabContent();
    }

    private void initTabContent() {
        HubLayout layout = HubLayout.compute(this.width, this.height);
        List<String> tabs = buildTabIds();
        String activeTab = HubTabs.activeKey(tabs, this.currentTab);

        switch (activeTab) {
            case HubTabs.TAB_HOMES, HubTabs.TAB_TELEPORTS, HubTabs.TAB_TRAVEL -> this.travelTab.build(layout, activeTab, tabs);
            case HubTabs.TAB_CLANS -> this.clansTab.build(layout);
            case HubTabs.TAB_PROTECTION -> this.guardTabs.buildProtection(layout);
            case HubTabs.TAB_PRANKS -> this.guardTabs.buildPranks(layout);
            case HubTabs.TAB_CREDITS -> this.creditsTab.build(layout);
            default -> this.modSettingsTab.build(layout);
        }
    }

    /** Shows another tab and remembers the one left, so Back returns to it. */
    private void switchTab(int index) {
        List<String> tabs = buildTabIds();
        if (index == this.currentTab || index < 0 || index >= tabs.size()) {
            return;
        }
        if (this.currentTab >= 0 && this.currentTab < tabs.size()) {
            this.tabHistory.push(tabs.get(this.currentTab));
        }
        showTab(index);
    }

    private void showTab(int index) {
        this.currentTab = index;
        this.clansTab.resetPending();
        this.homesTab.resetPending();
        this.rebuildAll();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.pendingHubRefreshTicks > 0) {
            this.pendingHubRefreshTicks--;
            if (this.pendingHubRefreshTicks == 0) {
                ZaynrUiManager.requestHubData();
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == ENTER_KEY || event.key() == KEYPAD_ENTER_KEY) {
            if (this.homesTab.inputFocused()) {
                this.homesTab.submitCreate();
                return true;
            }
            if (this.clansTab.submitFocused()) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        HubLayout layout = HubLayout.compute(this.width, this.height);
        int panelX = layout.panelX();
        int panelWidth = layout.panelWidth();

        DialogThemeRenderer.window(extractor, panelX, layout.panelY(), panelWidth, layout.panelHeight(), layout.headerSepY());
        extractHeader(extractor, layout);
        extractActiveTab(extractor, layout);

        this.console.drawBar(extractor, this.font, layout, Component.translatable("zaynr.hub.console_hint").getString());
        extractor.centeredText(
            this.font,
            Component.translatable("zaynr.menu.footer_credit", ZaynrUiManager.modVersion()),
            panelX + panelWidth / 2,
            layout.footerY(),
            0xFF7B8494
        );

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
        this.console.drawOverlay(extractor, this.font, layout, mouseX, mouseY);
    }

    private void extractHeader(GuiGraphicsExtractor extractor, HubLayout layout) {
        int panelX = layout.panelX();
        int panelWidth = layout.panelWidth();
        Component headerComp = Component.translatable("zaynr.hub.header");
        extractor.text(this.font, headerComp, panelX + 14, layout.headerTextY(), 0xFFFFFFFF);

        String playerName = this.minecraft != null && this.minecraft.player != null
            ? this.minecraft.player.getName().getString()
            : Component.translatable("zaynr.hub.default_player").getString();
        String worldName = this.minecraft != null && this.minecraft.level != null
            ? this.minecraft.level.dimension().identifier().getPath()
            : Component.translatable("zaynr.hub.default_world").getString();
        boolean isSyncing = this.hubData == null || this.hubData.player == null || this.hubData.player.uuid == null || this.hubData.player.uuid.isBlank();
        String status = isSyncing
            ? Component.translatable("zaynr.hub.status.syncing", playerName).getString()
            : Component.translatable("zaynr.hub.status.online", playerName, worldName).getString();
        int statusRight = (this.hubData != null && this.hubData.isAdmin) ? panelX + panelWidth - 140 : panelX + panelWidth - 30;
        int maxStatusW = Math.max(0, statusRight - (panelX + 14 + this.font.width(headerComp) + 8));
        String displayStatus = this.font.width(status) > maxStatusW ? this.font.plainSubstrByWidth(status, maxStatusW) : status;
        int statusW = this.font.width(displayStatus);
        extractor.text(this.font, displayStatus, statusRight - statusW, layout.headerTextY(), isSyncing ? 0xFFD8DDE6 : 0xFFA4ACB9);
    }

    private void extractActiveTab(GuiGraphicsExtractor extractor, HubLayout layout) {
        String drawTab = HubTabs.activeKey(buildTabIds(), this.currentTab);
        switch (drawTab) {
            case HubTabs.TAB_HOMES, HubTabs.TAB_TELEPORTS, HubTabs.TAB_TRAVEL -> this.travelTab.draw(extractor, this.font, layout);
            case HubTabs.TAB_CLANS -> this.clansTab.draw(extractor, this.font, layout);
            case HubTabs.TAB_PROTECTION -> this.guardTabs.drawProtection(extractor, this.font, layout);
            case HubTabs.TAB_PRANKS -> this.guardTabs.drawPranks(extractor, this.font, layout);
            case HubTabs.TAB_MOD_SETTINGS -> this.modSettingsTab.draw(extractor, this.font, layout);
            case HubTabs.TAB_CREDITS -> this.creditsTab.draw(extractor, this.font, layout);
            default -> {
                // an unknown tab key draws nothing
            }
        }
    }

    /** Clicking the console copies its full message. */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.minecraft != null
            && this.console.copyOnClick(event.button(), event.x(), event.y(), this.minecraft.keyboardHandler::setClipboard)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
