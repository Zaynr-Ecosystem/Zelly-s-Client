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

/** Pixel geometry of the in-game hub for one window size; pure arithmetic, no Minecraft state. */
public record HubLayout(
    int panelWidth,
    int panelHeight,
    int panelX,
    int panelY,
    int innerMargin,
    int innerWidth,
    int headerBtnY,
    int headerTextY,
    int headerSepY,
    int tabY,
    int tabH,
    int tabWidth,
    int contentY,
    int colW,
    int toggleBtnY,
    int homeInputY,
    int homeInputH,
    int homeInputW,
    int homeCreateX,
    int homeCreateW,
    int homeStartY,
    int homeRowH,
    int homeRowStride,
    int homeInfoW,
    int homeTpX,
    int homeTpW,
    int homeRelocateX,
    int homeRelocateW,
    int homeRenameX,
    int homeRenameW,
    int homeDelX,
    int homeDelW,
    int homePageY,
    int homePageNextX,
    int travelActionBtnH,
    int travelActionsY1,
    int travelActionsY2,
    int warpStartY,
    int warpBtnH,
    int warpRowStride,
    int warpPageY,
    int warpBackY,
    int cardY,
    int cardH,
    int clanBtnY,
    int clanBtnH,
    int clanRowStride,
    int clanChatInputW,
    int clanChatSendX,
    int clanChatSendW,
    int protCardH,
    int protBtnY,
    int protBtnH,
    int protRowStride,
    int modBtnY,
    int modBtnH,
    int modRowStride,
    int creditsCard1Y,
    int creditsCard2Y,
    int creditsCardH,
    int creditsBtnY,
    int creditsBtnH,
    int barY,
    int barH,
    int footerY
) {
    public int panelRight() {
        return panelX + panelWidth;
    }

    public int panelBottom() {
        return panelY + panelHeight;
    }

    public int leftX() {
        return panelX + innerMargin;
    }

    public int rightColX() {
        return leftX() + colW + 6;
    }

    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 285;

    public static HubLayout compute(int width, int height) {
        int marginX = width >= PANEL_WIDTH + 16 ? 8 : 6;
        int marginY = height >= PANEL_HEIGHT + 16 ? 8 : 6;
        int panelWidth = Math.min(PANEL_WIDTH, Math.max(320, width - (marginX * 2)));
        int panelHeight = Math.min(PANEL_HEIGHT, Math.max(200, height - (marginY * 2)));
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        boolean compactW = panelWidth < PANEL_WIDTH;
        boolean compactH = panelHeight < PANEL_HEIGHT;

        int innerMargin = compactW ? 12 : 16;
        int innerWidth = panelWidth - (innerMargin * 2);
        int leftX = panelX + innerMargin;
        int colW = (innerWidth - 6) / 2;

        int headerBtnY = panelY + (compactH ? 5 : 6);
        int headerTextY = panelY + (compactH ? 9 : 10);
        int headerSepY = panelY + (compactH ? 22 : 23);
        int tabY = panelY + (compactH ? 25 : 28);
        int tabH = compactH ? 16 : 18;
        int tabWidth = (panelWidth - 28) / HubTabs.approvedKeys().size();
        int contentY = compactH ? (tabY + tabH + 5) : (panelY + 54);

        int footerY = panelY + panelHeight - 12;
        int barH = compactH ? 14 : 16;
        int barY = compactH ? (footerY - barH - 2) : (panelY + panelHeight - 32);

        int toggleBtnY = contentY - (compactH ? 2 : 4);

        int homeInputH = compactH ? 16 : 18;
        int homeInputY = contentY + (compactH ? 16 : 18);
        int homeCreateW = compactW ? 100 : 116;
        int homeInputW = innerWidth - homeCreateW - 6;
        int homeCreateX = leftX + homeInputW + 6;

        int homeStartY = compactH ? (homeInputY + homeInputH + 3) : (contentY + 42);
        int homeRowH = compactH ? 16 : 18;
        int homeRowStride = compactH ? 19 : 22;
        int homeTpW = compactW ? 42 : 50;
        int homeRelocateW = compactW ? 58 : 66;
        int homeRenameW = compactW ? 64 : 68;
        int homeDelW = compactW ? 68 : 79;
        int homeButtonsW = homeTpW + 3 + homeRelocateW + 3 + homeRenameW + 3 + homeDelW;
        int homeInfoW = innerWidth - homeButtonsW - 4;
        int homeTpX = leftX + homeInfoW + 4;
        int homeRelocateX = homeTpX + homeTpW + 3;
        int homeRenameX = homeRelocateX + homeRelocateW + 3;
        int homeDelX = homeRenameX + homeRenameW + 3;
        int homePageY = homeStartY + (3 * homeRowStride) + (compactH ? 1 : 2);
        int homePageNextX = leftX + homeInfoW + 12;

        int travelActionBtnH = compactH ? 18 : 20;
        int travelActionsY2 = compactH ? (barY - 3 - travelActionBtnH) : (panelY + panelHeight - 56);
        int travelActionsY1 = compactH ? (travelActionsY2 - 3 - travelActionBtnH) : (panelY + panelHeight - 80);

        int warpStartY = contentY + (compactH ? 18 : 20);
        int warpBtnH = compactH ? 20 : 22;
        int warpRowStride = compactH ? 24 : 26;
        int warpPageY = warpStartY + (3 * warpRowStride) + 4;
        int warpBackY = travelActionsY2;

        int cardY = contentY + (compactH ? 2 : 4);
        int cardH = 26;
        int clanBtnY = compactH ? (cardY + cardH + 6) : (contentY + 38);
        int clanBtnH = compactH ? 20 : 22;
        int clanRowStride = compactH ? 25 : 28;
        int clanChatSendW = compactW ? 110 : (innerWidth - (colW + 80) - 6);
        int clanChatInputW = innerWidth - clanChatSendW - 6;
        int clanChatSendX = leftX + clanChatInputW + 6;

        int protCardH = compactH ? 22 : 26;
        int protBtnY = compactH ? (cardY + protCardH + 5) : (contentY + 38);
        int protBtnH = compactH ? 20 : 22;
        int protRowStride = compactH ? 24 : 28;

        int modBtnY = contentY + (compactH ? 14 : 16);
        int modBtnH = compactH ? 20 : 22;
        int modRowStride = compactH ? 23 : 26;

        int creditsCardH = compactH ? 42 : 52;
        int creditsCard1Y = contentY + (compactH ? 16 : 22);
        int creditsCard2Y = creditsCard1Y + creditsCardH + (compactH ? 8 : 12);
        int creditsBtnH = compactH ? 18 : 20;
        int creditsBtnY = creditsCard2Y + creditsCardH + (compactH ? 10 : 14);

        return new HubLayout(
            panelWidth, panelHeight, panelX, panelY, innerMargin, innerWidth,
            headerBtnY, headerTextY, headerSepY, tabY, tabH, tabWidth, contentY, colW,
            toggleBtnY,
            homeInputY, homeInputH, homeInputW, homeCreateX, homeCreateW,
            homeStartY, homeRowH, homeRowStride, homeInfoW,
            homeTpX, homeTpW, homeRelocateX, homeRelocateW, homeRenameX, homeRenameW, homeDelX, homeDelW,
            homePageY, homePageNextX, travelActionBtnH, travelActionsY1, travelActionsY2,
            warpStartY, warpBtnH, warpRowStride, warpPageY, warpBackY,
            cardY, cardH, clanBtnY, clanBtnH, clanRowStride, clanChatInputW, clanChatSendX, clanChatSendW,
            protCardH, protBtnY, protBtnH, protRowStride,
            modBtnY, modBtnH, modRowStride,
            creditsCard1Y, creditsCard2Y, creditsCardH, creditsBtnY, creditsBtnH,
            barY, barH, footerY
        );
    }
}
