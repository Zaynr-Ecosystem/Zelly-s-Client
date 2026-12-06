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

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The Credits tab: the two contributor cards and the button that opens the full credits screen. */
final class HubCreditsTab {

    private static final int OPEN_BTN_MAX_W = 200;

    private final ZaynrInGameMenuScreen screen;

    HubCreditsTab(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    void build(HubLayout layout) {
        int openBtnW = Math.min(OPEN_BTN_MAX_W, layout.innerWidth());
        int openBtnX = layout.leftX() + (layout.innerWidth() - openBtnW) / 2;
        this.screen.addContent(new ZaynrButton(
            openBtnX, layout.creditsBtnY(), openBtnW, layout.creditsBtnH(),
            Component.translatable("zaynr.hub.credits.open_screen"),
            button -> this.screen.openCredits()
        ));
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        int leftX = layout.leftX();
        extractor.centeredText(
            font,
            Component.translatable("zaynr.hub.credits.header"),
            layout.panelX() + layout.panelWidth() / 2,
            layout.contentY() + 2,
            0xFFFFFFFF
        );
        ZaynrCreditsScreen.drawContributorCard(
            extractor, font,
            leftX, layout.creditsCard1Y(), layout.innerWidth(), layout.creditsCardH(),
            Component.translatable(ZaynrCreditsScreen.GIAN_NAME_KEY),
            Component.translatable(ZaynrCreditsScreen.GIAN_ROLE_KEY)
        );
        ZaynrCreditsScreen.drawContributorCard(
            extractor, font,
            leftX, layout.creditsCard2Y(), layout.innerWidth(), layout.creditsCardH(),
            Component.translatable(ZaynrCreditsScreen.ZIZLAR_NAME_KEY),
            Component.translatable(ZaynrCreditsScreen.ZIZLAR_ROLE_KEY)
        );
    }
}
