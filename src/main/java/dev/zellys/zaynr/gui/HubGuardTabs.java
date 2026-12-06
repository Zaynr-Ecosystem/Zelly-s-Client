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

import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.model.HubDataModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The Protection and Pranks tabs: plain rows of command buttons for the Guard and toolkit modules. */
final class HubGuardTabs {

    private final ZaynrInGameMenuScreen screen;

    HubGuardTabs(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    void buildProtection(HubLayout layout) {
        int leftX = layout.leftX();
        int rightColX = layout.rightColX();
        int colW = layout.colW();
        int btnY = layout.protBtnY();
        int btnH = layout.protBtnH();
        int stride = layout.protRowStride();
        if (ZaynrUiManager.PROFILE_FOCUSED.equals(ZaynrUiManager.getActiveProfile())) {
            HubEntries.addAction(this.screen, leftX, btnY, layout.innerWidth(), btnH, "zaynr.hub.btn.claim_menu", "zg claim", "claims");
            return;
        }
        if (HubTabs.needsFirstClaim(this.screen.hubData())) {
            // The player needs the tool in hand to click two corners, so the menu closes.
            HubEntries.addAction(this.screen, leftX, btnY, layout.innerWidth(), btnH, "zaynr.hub.btn.claim_start", "zg claim wand", "claims", true);
        } else {
            HubEntries.addAction(this.screen, leftX, btnY, colW, btnH, "zaynr.hub.btn.claim_menu", "zg claim", "claims");
            HubEntries.addAction(this.screen, rightColX, btnY, colW, btnH, "zaynr.hub.btn.claim_list", "zg claim list", "claims");
        }

        HubEntries.addAction(this.screen, leftX, btnY + stride, colW, btnH, "zaynr.hub.btn.graves", "zg graves", "graves");
        HubEntries.addAction(this.screen, rightColX, btnY + stride, colW, btnH, "zaynr.hub.btn.pvp", "zg pvp", "pvp");

        HubEntries.addAction(this.screen, leftX, btnY + (stride * 2), colW, btnH, "zaynr.hub.btn.region_list", "zg region list", "regions");
        HubEntries.addAction(this.screen, rightColX, btnY + (stride * 2), colW, btnH, "zaynr.hub.btn.stone", "zg stone", "stones");

        HubEntries.addAction(this.screen, leftX, btnY + (stride * 3), colW, btnH, "zaynr.hub.btn.guard_settings", "zg settings", "guard");
        HubEntries.addAction(this.screen, rightColX, btnY + (stride * 3), colW, btnH, "zaynr.hub.btn.guard_help", "zg help", "guard");

        HubEntries.addAction(this.screen, leftX, btnY + (stride * 4), layout.innerWidth(), btnH, "zaynr.menu.prot_blockprot", "zg blockprot", "locks");
    }

    void buildPranks(HubLayout layout) {
        HubEntries.addAction(this.screen, layout.leftX(), layout.protBtnY(), layout.innerWidth(), layout.protBtnH(),
            "zaynr.hub.btn.pranks_menu", "zn prank", "toolkit");
    }

    private Component protectionHeader() {
        HubDataModel data = this.screen.hubData();
        HubDataModel.ProtectionInfo summary = data == null ? null : data.protection;
        return summary == null ? Component.translatable("zaynr.hub.protection.header")
            : Component.translatable("zaynr.hub.protection.summary", summary.claims, summary.locks);
    }

    void drawProtection(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        int leftX = layout.leftX();
        extractor.fill(leftX, layout.cardY(), leftX + layout.innerWidth(), layout.cardY() + layout.protCardH(), 0xFF13161F);
        extractor.outline(leftX, layout.cardY(), layout.innerWidth(), layout.protCardH(), 0xFF2C3240);
        extractor.text(font, protectionHeader(), leftX + 8, layout.cardY() + (layout.protCardH() - 8) / 2, 0xFFFFFFFF);
    }

    void drawPranks(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        extractor.text(font, Component.translatable("zaynr.hub.pranks.header"), layout.leftX(), layout.contentY() + 2, 0xFFFFFFFF);
    }
}
