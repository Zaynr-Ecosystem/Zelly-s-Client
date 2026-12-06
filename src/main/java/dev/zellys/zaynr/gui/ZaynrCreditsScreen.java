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

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class ZaynrCreditsScreen extends Screen {

    public static final String GIAN_NAME_KEY = "zaynr.credits.gian.name";
    public static final String GIAN_ROLE_KEY = "zaynr.credits.gian.role";
    public static final String ZIZLAR_NAME_KEY = "zaynr.credits.zizlar.name";
    public static final String ZIZLAR_ROLE_KEY = "zaynr.credits.zizlar.role";

    private static volatile boolean sessionFirstRunDismissed = false;

    public record Layout(
        int boxWidth,
        int boxHeight,
        int boxX,
        int boxY,
        int titleY,
        int subtitleY,
        int topSepY,
        int cardX,
        int cardW,
        int cardH,
        int card1Y,
        int card2Y,
        int noteY,
        int bottomSepY,
        int buttonX,
        int buttonY,
        int buttonW,
        int buttonH
    ) {
        public int boxRight() {
            return boxX + boxWidth;
        }

        public int boxBottom() {
            return boxY + boxHeight;
        }
    }

    public static Layout computeLayout(int width, int height) {
        int marginX = width >= 432 ? 12 : 8;
        int marginY = height >= 244 ? 10 : 6;
        int boxWidth = Math.min(410, Math.max(300, width - (marginX * 2)));
        int boxHeight = Math.min(224, Math.max(188, height - (marginY * 2)));
        int boxX = (width - boxWidth) / 2;
        int boxY = (height - boxHeight) / 2;
        boolean compact = boxHeight < 216;

        int titleY = boxY + (compact ? 10 : 12);
        int subtitleY = titleY + 11;
        int topSepY = subtitleY + 11;

        int padX = 14;
        int cardX = boxX + padX;
        int cardW = boxWidth - (padX * 2);

        int bottomBtnH = 20;
        int buttonW = 130;
        int buttonX = boxX + (boxWidth - buttonW) / 2;
        int buttonY = boxY + boxHeight - bottomBtnH - 6;
        int bottomSepY = buttonY - 6;

        int availableBody = bottomSepY - (topSepY + 1);
        int cardGap = compact ? 6 : 8;
        int noteBlock = compact ? 22 : 26;
        int cardH = Math.max(38, Math.min(46, (availableBody - noteBlock - cardGap - 12) / 2));
        int card1Y = topSepY + 7;
        int card2Y = card1Y + cardH + cardGap;
        int noteY = card2Y + cardH + (compact ? 5 : 8);

        return new Layout(
            boxWidth, boxHeight, boxX, boxY,
            titleY, subtitleY, topSepY,
            cardX, cardW, cardH, card1Y, card2Y,
            noteY, bottomSepY,
            buttonX, buttonY, buttonW, bottomBtnH
        );
    }

    public static boolean shouldShowOnStartup(ZaynrConfig config) {
        return config != null
            && config.menu != null
            && !config.menu.creditsShown
            && !sessionFirstRunDismissed;
    }

    public static void markFirstRunShown(ZaynrConfig config) {
        sessionFirstRunDismissed = true;
        if (config != null && config.menu != null && !config.menu.creditsShown) {
            config.menu.creditsShown = true;
            ZaynrConfig.save();
        }
    }

    public static void resetSessionFirstRunFlag() {
        sessionFirstRunDismissed = false;
    }

    private final Screen parent;
    private final boolean firstRun;

    public ZaynrCreditsScreen(Screen parent, boolean firstRun) {
        super(Component.translatable("zaynr.credits.title"));
        this.parent = parent;
        this.firstRun = firstRun;
    }

    public boolean isFirstRun() {
        return this.firstRun;
    }

    @Override
    protected void init() {
        super.init();
        Layout layout = computeLayout(this.width, this.height);
        Component buttonLabel = Component.translatable(
            this.firstRun ? "zaynr.credits.continue" : "zaynr.credits.back"
        );
        Button actionButton = new ZaynrButton(
            layout.buttonX(), layout.buttonY(), layout.buttonW(), layout.buttonH(),
            buttonLabel,
            button -> dismiss()
        );
        this.addRenderableWidget(actionButton);
        this.setInitialFocus(actionButton);
    }

    public void dismiss() {
        if (this.firstRun) {
            markFirstRunShown(ZaynrConfig.get());
        }
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        dismiss();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fillGradient(0, 0, this.width, this.height, 0xD406080E, 0xE404060B);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Layout layout = computeLayout(this.width, this.height);
        int boxX = layout.boxX();
        int boxY = layout.boxY();
        int boxW = layout.boxWidth();
        int boxH = layout.boxHeight();
        int centerX = boxX + boxW / 2;

        extractor.fill(boxX - 4, boxY - 4, boxX + boxW + 4, boxY + boxH + 4, 0x55000000);
        DialogThemeRenderer.window(extractor, boxX, boxY, boxW, boxH, layout.topSepY());

        Font font = this.font;
        extractor.centeredText(font, Component.translatable("zaynr.credits.title"), centerX, layout.titleY(), 0xFFFFFFFF);
        extractor.centeredText(font, Component.translatable("zaynr.credits.subtitle"), centerX, layout.subtitleY(), 0xFFA4ACB9);

        drawContributorCard(
            extractor, font,
            layout.cardX(), layout.card1Y(), layout.cardW(), layout.cardH(),
            Component.translatable(GIAN_NAME_KEY),
            Component.translatable(GIAN_ROLE_KEY)
        );
        drawContributorCard(
            extractor, font,
            layout.cardX(), layout.card2Y(), layout.cardW(), layout.cardH(),
            Component.translatable(ZIZLAR_NAME_KEY),
            Component.translatable(ZIZLAR_ROLE_KEY)
        );

        int maxNoteW = layout.cardW() - 8;
        int linesLeft = Math.max(0, (layout.bottomSepY() - 3 - layout.noteY()) / 10);
        int lineY = layout.noteY();
        List<FormattedCharSequence> noticeLines = font.split(Component.translatable("zaynr.credits.mojang_notice"), maxNoteW);
        int noticeCount = Math.min(Math.min(2, noticeLines.size()), linesLeft);
        for (int i = 0; i < noticeCount; i++) {
            FormattedCharSequence line = noticeLines.get(i);
            extractor.text(font, line, centerX - font.width(line) / 2, lineY, 0xFF8A92A0, false);
            lineY += 10;
        }
        linesLeft -= noticeCount;
        if (this.firstRun && linesLeft > 0) {
            List<FormattedCharSequence> noteLines = font.split(Component.translatable("zaynr.credits.first_run_note"), maxNoteW);
            int maxLines = Math.min(linesLeft, noteLines.size());
            for (int i = 0; i < maxLines; i++) {
                FormattedCharSequence line = noteLines.get(i);
                extractor.text(font, line, centerX - font.width(line) / 2, lineY + (i * 10), 0xFF8A92A0, false);
            }
        }

        extractor.fill(layout.cardX(), layout.bottomSepY(), layout.cardX() + layout.cardW(), layout.bottomSepY() + 1, 0xFF3D4452);

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    static void drawContributorCard(
        GuiGraphicsExtractor extractor,
        Font font,
        int x,
        int y,
        int width,
        int height,
        Component name,
        Component role
    ) {
        extractor.fill(x, y, x + width, y + height, 0xFF13161F);
        extractor.outline(x, y, width, height, 0xFF2C3240);
        extractor.fill(x + 1, y + 1, x + 3, y + height - 1, 0xFFB8C0CC);

        int centerX = x + width / 2;
        int maxTextW = Math.max(40, width - 18);
        List<FormattedCharSequence> roleLines = font.split(role, maxTextW);
        int visibleRoleLines = Math.min(2, roleLines.size());
        int totalTextH = 9 + 4 + (visibleRoleLines * 10) - 1;
        int nameY = y + Math.max(5, (height - totalTextH) / 2);

        String rawName = name.getString();
        String fittedName = font.width(rawName) > maxTextW
            ? font.plainSubstrByWidth(rawName, maxTextW)
            : rawName;
        extractor.centeredText(font, fittedName, centerX, nameY, 0xFFFFFFFF);

        int roleStartY = nameY + 13;
        for (int i = 0; i < visibleRoleLines; i++) {
            FormattedCharSequence line = roleLines.get(i);
            int lineW = font.width(line);
            extractor.text(font, line, centerX - lineW / 2, roleStartY + (i * 10), 0xFFCBD5E1, false);
        }
    }
}
