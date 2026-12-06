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
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The warp list of the Teleports tab: two columns of warp buttons, pages and the Back button. */
final class HubWarpsTab {

    private static final int WARPS_PER_PAGE = 6;
    private static final int PAGE_BTN_W = 22;
    private static final int PAGE_BTN_H = 16;

    private final ZaynrInGameMenuScreen screen;
    private int page = 0;

    HubWarpsTab(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    private List<String> warps() {
        HubDataModel data = this.screen.hubData();
        return data != null && data.warps != null ? data.warps : List.of();
    }

    void build(HubLayout layout, String activeTab, List<String> tabs, HubTravelTab travel) {
        int leftX = layout.leftX();
        int colW = layout.colW();
        List<String> warps = warps();
        int totalWarps = warps.size();
        int maxWarpPages = HubPaging.pageCount(totalWarps, WARPS_PER_PAGE);
        this.page = HubPaging.clampPage(this.page, maxWarpPages);

        int startIndex = this.page * WARPS_PER_PAGE;
        int endIndex = Math.min(startIndex + WARPS_PER_PAGE, totalWarps);

        HubDataModel data = this.screen.hubData();
        boolean warpsEnabled = data == null || data.isModuleEnabled("warps");
        for (int i = startIndex; i < endIndex; i++) {
            String warpName = warps.get(i);
            int visualIdx = i - startIndex;
            int col = visualIdx % 2;
            int row = visualIdx / 2;

            int wx = leftX + col * (colW + 6);
            int wy = layout.warpStartY() + row * layout.warpRowStride();

            Button warpBtn = new ZaynrButton(
                wx, wy, colW, layout.warpBtnH(),
                Component.translatable("zaynr.hub.warps.btn", warpName),
                b -> this.screen.executeServerCommand(HubCommands.warpCommand(warpName))
            );
            if (!warpsEnabled) {
                warpBtn.active = false;
                warpBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.warps.disabled")));
            } else {
                warpBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.warps.teleport_tooltip", warpName)));
            }
            this.screen.addContent(warpBtn);
        }

        if (totalWarps > WARPS_PER_PAGE) {
            if (this.page > 0) {
                this.screen.addContent(new ZaynrButton(
                    leftX, layout.warpPageY(), PAGE_BTN_W, PAGE_BTN_H,
                    Component.translatable("zaynr.hub.page_prev"),
                    b -> {
                        this.page--;
                        this.screen.rebuildContent();
                    }
                ));
            }
            if (this.page < maxWarpPages - 1) {
                this.screen.addContent(new ZaynrButton(
                    leftX + layout.innerWidth() - PAGE_BTN_W, layout.warpPageY(), PAGE_BTN_W, PAGE_BTN_H,
                    Component.translatable("zaynr.hub.page_next"),
                    b -> {
                        this.page++;
                        this.screen.rebuildContent();
                    }
                ));
            }
        }

        boolean legacyTravel = HubTabs.TAB_TRAVEL.equals(activeTab);
        String target = legacyTravel ? HubTabs.TAB_HOMES : this.screen.backTarget(tabs, activeTab);
        if (target != null) {
            this.screen.addContent(new ZaynrButton(
                leftX, layout.warpBackY(), layout.innerWidth(), layout.travelActionBtnH(),
                Component.translatable("zaynr.hub.back_to", Component.translatable(target)),
                button -> {
                    if (legacyTravel) {
                        travel.showHomes();
                        this.screen.rebuildContent();
                    } else {
                        this.screen.goBack(target);
                    }
                }
            ));
        }
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        int leftX = layout.leftX();
        extractor.text(font, Component.translatable("zaynr.hub.warps.title"), leftX, layout.contentY() + 2, 0xFFFFFFFF);
        List<String> warps = warps();
        if (warps.isEmpty()) {
            String emptyText = Component.translatable("zaynr.hub.warps.empty").getString();
            extractor.text(font, font.plainSubstrByWidth(emptyText, layout.innerWidth()), leftX, layout.warpStartY() + 6, 0xFF8A92A0);
        } else if (warps.size() > WARPS_PER_PAGE) {
            int maxWarpPages = HubPaging.pageCount(warps.size(), WARPS_PER_PAGE);
            String pageStr = (this.page + 1) + " / " + maxWarpPages;
            extractor.centeredText(font, pageStr, layout.panelX() + layout.panelWidth() / 2, layout.warpPageY() + 4, 0xFFA4ACB9);
        }
    }
}
