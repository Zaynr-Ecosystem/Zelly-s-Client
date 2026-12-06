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
import net.minecraft.network.chat.Component;

import java.util.List;

/** The Homes and Teleports tabs (and the old single Travel tab): picks between the homes view and the warps view. */
final class HubTravelTab {

    private static final int TOGGLE_BTN_W = 110;
    private static final int TOGGLE_BTN_H = 16;

    private final ZaynrInGameMenuScreen screen;
    private final HubHomesTab homes;
    private final HubWarpsTab warps;
    private boolean showingWarps = false;

    HubTravelTab(ZaynrInGameMenuScreen screen, HubHomesTab homes, HubWarpsTab warps) {
        this.screen = screen;
        this.homes = homes;
        this.warps = warps;
    }

    void showHomes() {
        this.showingWarps = false;
    }

    void build(HubLayout layout, String activeTab, List<String> tabs) {
        boolean legacyTravel = HubTabs.TAB_TRAVEL.equals(activeTab);
        if (!legacyTravel) {
            this.showingWarps = HubTabs.TAB_TELEPORTS.equals(activeTab);
        } else {
            addToggle(layout);
        }
        if (!this.showingWarps) {
            this.homes.build(layout);
        } else {
            this.warps.build(layout, activeTab, tabs, this);
        }
    }

    private void addToggle(HubLayout layout) {
        HubDataModel data = this.screen.hubData();
        int warpCount = data != null && data.warps != null ? data.warps.size() : 0;
        this.screen.addContent(new ZaynrButton(
            layout.panelRight() - layout.innerMargin() - TOGGLE_BTN_W, layout.toggleBtnY(), TOGGLE_BTN_W, TOGGLE_BTN_H,
            this.showingWarps
                ? Component.translatable("zaynr.hub.travel.view_homes")
                : Component.translatable("zaynr.hub.travel.view_warps", Integer.toString(warpCount)),
            b -> {
                this.homes.resetPending();
                this.showingWarps = !this.showingWarps;
                this.screen.rebuildContent();
            }
        ));
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        if (this.showingWarps) {
            this.warps.draw(extractor, font, layout);
        } else {
            this.homes.draw(extractor, font, layout);
        }
    }
}
