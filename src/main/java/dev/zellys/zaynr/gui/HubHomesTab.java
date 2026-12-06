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

import dev.zellys.zaynr.ui.model.HubDataModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The homes list: the name field, one row of Go, Relocate, Rename and Delete per home, pages and the quick actions. */
final class HubHomesTab {

    private static final int HOMES_PER_PAGE = 3;
    private static final int NAME_MAX_LENGTH = 24;
    private static final int PAGE_BTN_W = 22;
    private static final int PAGE_BTN_H = 16;

    private final ZaynrInGameMenuScreen screen;
    private int page = 0;
    private String nameDraft = Component.translatable("zaynr.hub.homes.default_name").getString();
    private String pendingDelete = null;
    private EditBox nameInput;

    HubHomesTab(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    private List<HubDataModel.HomeEntry> homes() {
        HubDataModel data = this.screen.hubData();
        return data != null && data.homes != null ? data.homes : List.of();
    }

    void resetPending() {
        this.pendingDelete = null;
    }

    void clearInput() {
        this.nameInput = null;
    }

    boolean inputFocused() {
        return this.nameInput != null && this.nameInput.isFocused();
    }

    void submitCreate() {
        String name = HubCommands.sanitizeToken(this.nameDraft);
        if (name.isEmpty()) {
            name = Component.translatable("zaynr.hub.homes.default_name").getString();
        }
        this.pendingDelete = null;
        this.screen.executeServerCommand(HubCommands.homeSetCommand(name));
        this.screen.refreshHubSoon();
    }

    /** A home button that is greyed out, with the "homes are off" tooltip, when the module is disabled. */
    private Button homeButton(boolean homesEnabled, int x, int y, int w, int h, String labelKey, Button.OnPress press,
                              Component enabledTooltip) {
        Button btn = new ZaynrButton(x, y, w, h, Component.translatable(labelKey), press);
        if (!homesEnabled) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.homes.disabled")));
        } else {
            btn.setTooltip(Tooltip.create(enabledTooltip));
        }
        this.screen.addContent(btn);
        return btn;
    }

    void build(HubLayout layout) {
        int leftX = layout.leftX();
        HubDataModel data = this.screen.hubData();
        boolean homesEnabled = data == null || data.isModuleEnabled("homes");
        int inputRowY = layout.homeInputY();
        int inputRowH = layout.homeInputH();

        this.nameInput = new EditBox(
            this.screen.font(), leftX, inputRowY, layout.homeInputW(), inputRowH,
            Component.translatable("zaynr.hub.homes.input_hint")
        );
        this.nameInput.setMaxLength(NAME_MAX_LENGTH);
        this.nameInput.setHint(Component.translatable("zaynr.hub.homes.input_hint"));
        this.nameInput.setValue(this.nameDraft != null ? this.nameDraft : "");
        this.nameInput.setResponder(val -> this.nameDraft = val);
        this.screen.addContent(this.nameInput);

        Button createHomeBtn = new ZaynrButton(
            layout.homeCreateX(), inputRowY, layout.homeCreateW(), inputRowH,
            Component.translatable("zaynr.hub.homes.create_btn"),
            b -> submitCreate()
        );
        if (!homesEnabled) {
            createHomeBtn.active = false;
            createHomeBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.homes.disabled")));
        }
        this.screen.addContent(createHomeBtn);

        List<HubDataModel.HomeEntry> homes = homes();
        int totalHomes = homes.size();
        int maxPages = HubPaging.pageCount(totalHomes, HOMES_PER_PAGE);
        this.page = HubPaging.clampPage(this.page, maxPages);

        int startIndex = this.page * HOMES_PER_PAGE;
        int endIndex = Math.min(startIndex + HOMES_PER_PAGE, totalHomes);
        for (int i = startIndex; i < endIndex; i++) {
            addRow(layout, homes.get(i), layout.homeStartY() + (i - startIndex) * layout.homeRowStride(), homesEnabled);
        }

        if (totalHomes > HOMES_PER_PAGE) {
            addPager(layout, maxPages);
        }

        int actionBtnH = layout.travelActionBtnH();
        int rightColX = layout.rightColX();
        int colW = layout.colW();
        HubEntries.addAction(this.screen, leftX, layout.travelActionsY1(), colW, actionBtnH, "zaynr.hub.btn.spawn", "zn spawn", "toolkit");
        HubEntries.addAction(this.screen, rightColX, layout.travelActionsY1(), colW, actionBtnH, "zaynr.hub.btn.back", "zn back", "toolkit");
        HubEntries.addAction(this.screen, leftX, layout.travelActionsY2(), colW, actionBtnH, "zaynr.hub.btn.warps", "zn warps", "warps");
        HubEntries.addAction(this.screen, rightColX, layout.travelActionsY2(), colW, actionBtnH, "zaynr.hub.homes.menu_btn", "zn homes menu", "homes");
    }

    private void addRow(HubLayout layout, HubDataModel.HomeEntry h, int rowY, boolean homesEnabled) {
        int rowH = layout.homeRowH();
        homeButton(homesEnabled, layout.homeTpX(), rowY, layout.homeTpW(), rowH, "zaynr.hub.homes.go_btn",
            b -> {
                this.screen.executeServerCommand(HubCommands.homeTeleportCommand(h.name));
                this.screen.onClose();
            },
            Component.translatable("zaynr.hub.homes.teleport_tooltip", h.name));

        homeButton(homesEnabled, layout.homeRelocateX(), rowY, layout.homeRelocateW(), rowH, "zaynr.hub.homes.relocate_btn",
            b -> {
                this.pendingDelete = null;
                this.screen.executeServerCommand(HubCommands.homeSetCommand(h.name));
                this.screen.refreshHubSoon();
            },
            Component.translatable("zaynr.hub.homes.relocate_tooltip", h.name));

        homeButton(homesEnabled, layout.homeRenameX(), rowY, layout.homeRenameW(), rowH, "zaynr.hub.homes.rename_btn",
            b -> rename(h),
            Component.translatable("zaynr.hub.homes.rename_tooltip", h.name));

        boolean confirming = h.name.equals(this.pendingDelete);
        homeButton(homesEnabled, layout.homeDelX(), rowY, layout.homeDelW(), rowH,
            confirming ? "zaynr.hub.homes.confirm_delete_btn" : "zaynr.hub.homes.delete_btn",
            b -> delete(h),
            Component.translatable(confirming ? "zaynr.hub.homes.confirm_delete_tooltip" : "zaynr.hub.homes.delete_tooltip", h.name));
    }

    private void rename(HubDataModel.HomeEntry h) {
        this.pendingDelete = null;
        String candidate = HubCommands.sanitizeToken(this.nameDraft);
        String untouched = Component.translatable("zaynr.hub.homes.default_name").getString();
        if (!candidate.isEmpty() && !candidate.equalsIgnoreCase(h.name) && !candidate.equals(untouched)) {
            this.screen.executeServerCommand(HubCommands.homeRenameCommand(h.name, candidate));
            this.screen.refreshHubSoon();
        } else {
            this.screen.executeServerCommand("zn homes menu");
        }
    }

    private void delete(HubDataModel.HomeEntry h) {
        if (h.name.equals(this.pendingDelete)) {
            this.pendingDelete = null;
            this.screen.executeServerCommand(HubCommands.homeDeleteCommand(h.name));
            this.screen.refreshHubSoon();
        } else {
            this.pendingDelete = h.name;
            this.screen.rebuildContent();
        }
    }

    private void addPager(HubLayout layout, int maxPages) {
        if (this.page > 0) {
            this.screen.addContent(new ZaynrButton(
                layout.leftX(), layout.homePageY(), PAGE_BTN_W, PAGE_BTN_H,
                Component.translatable("zaynr.hub.page_prev"),
                b -> {
                    this.pendingDelete = null;
                    this.page--;
                    this.screen.rebuildContent();
                }
            ));
        }
        if (this.page < maxPages - 1) {
            this.screen.addContent(new ZaynrButton(
                layout.homePageNextX(), layout.homePageY(), PAGE_BTN_W, PAGE_BTN_H,
                Component.translatable("zaynr.hub.page_next"),
                b -> {
                    this.pendingDelete = null;
                    this.page++;
                    this.screen.rebuildContent();
                }
            ));
        }
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        int leftX = layout.leftX();
        extractor.text(font, Component.translatable("zaynr.hub.homes.title"), leftX, layout.contentY() + 2, 0xFFFFFFFF);

        List<HubDataModel.HomeEntry> homes = homes();
        if (homes.isEmpty()) {
            String emptyText = Component.translatable("zaynr.hub.homes.empty").getString();
            extractor.text(font, font.plainSubstrByWidth(emptyText, layout.innerWidth()), leftX, layout.homeStartY() + 4, 0xFF8A92A0);
            return;
        }
        int totalHomes = homes.size();
        int maxPages = HubPaging.pageCount(totalHomes, HOMES_PER_PAGE);
        int startIndex = this.page * HOMES_PER_PAGE;
        int endIndex = Math.min(startIndex + HOMES_PER_PAGE, totalHomes);
        int rowH = layout.homeRowH();
        int textOffsetY = (rowH - 8) / 2;

        for (int i = startIndex; i < endIndex; i++) {
            HubDataModel.HomeEntry h = homes.get(i);
            int rowY = layout.homeStartY() + (i - startIndex) * layout.homeRowStride();
            extractor.fill(leftX, rowY, leftX + layout.homeInfoW(), rowY + rowH, 0xFF13161F);
            extractor.outline(leftX, rowY, layout.homeInfoW(), rowH, 0xFF2C3240);
            String coords = h.x + "," + h.y + "," + h.z;
            int coordsW = font.width(coords);
            String rawName = h.name != null ? h.name : "";
            int maxNameW = Math.max(0, layout.homeInfoW() - coordsW - 10);
            String displayName = font.plainSubstrByWidth(rawName, maxNameW);
            if (displayName.length() < rawName.length() && !displayName.isEmpty()) {
                displayName = font.plainSubstrByWidth(rawName, Math.max(0, maxNameW - font.width("…"))) + "…";
            }
            extractor.text(font, displayName, leftX + 4, rowY + textOffsetY, 0xFFFFFFFF);
            extractor.text(font, coords, leftX + layout.homeInfoW() - 4 - coordsW, rowY + textOffsetY, 0xFF8A92A0);
        }

        if (totalHomes > HOMES_PER_PAGE) {
            String pageStr = (this.page + 1) + " / " + maxPages;
            int pageCenterX = (leftX + PAGE_BTN_W + layout.homePageNextX()) / 2;
            extractor.centeredText(font, pageStr, pageCenterX, layout.homePageY() + 4, 0xFFA4ACB9);
        }
    }
}
