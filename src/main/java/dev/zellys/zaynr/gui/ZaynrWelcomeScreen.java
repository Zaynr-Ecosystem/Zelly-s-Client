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
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.net.URI;
import java.util.List;

public final class ZaynrWelcomeScreen extends Screen {

    private static final URI WIKI_URI = URI.create("https://zaynr-ecosystem.github.io/community/");
    public static boolean isWelcomeShown = false;

    public record Layout(
        int boxWidth,
        int boxHeight,
        int boxX,
        int boxY,
        int titleY,
        int versionY,
        int warnY,
        int warnH,
        int featTitleY,
        int featStartY,
        int featStride,
        int creditY,
        int creditMaxHeight,
        int buttonY,
        int buttonH
    ) {
        public int lastFeatureBottom() {
            return featStartY + (3 * featStride) + 9;
        }
    }

    public static Layout computeLayout(int width, int height) {
        int marginX = width >= 420 ? 12 : 8;
        int marginY = height >= 244 ? 10 : 6;
        int boxWidth = Math.min(404, Math.max(300, width - (marginX * 2)));
        int boxHeight = Math.min(230, Math.max(196, height - (marginY * 2)));
        int boxX = (width - boxWidth) / 2;
        int boxY = (height - boxHeight) / 2;
        boolean compact = boxHeight < 226;

        int titleY = boxY + (compact ? 9 : 12);
        int versionY = titleY + (compact ? 11 : 12);
        int warnY = versionY + (compact ? 11 : 14);
        int warnH = compact ? 18 : 20;
        int featTitleY = warnY + warnH + (compact ? 6 : 8);
        int featStartY = featTitleY + (compact ? 12 : 14);
        int featStride = compact ? 11 : 13;

        int buttonH = 20;
        int buttonY = boxY + boxHeight - buttonH - 8;
        int creditMaxHeight = 20;
        int lastFeatureBottom = featStartY + (3 * featStride) + 9;
        int creditTopBound = lastFeatureBottom + (compact ? 5 : 8);
        int creditBottomBound = buttonY - 5;
        int creditY = Math.min(creditTopBound, Math.max(lastFeatureBottom + 3, creditBottomBound - creditMaxHeight));

        return new Layout(
            boxWidth, boxHeight, boxX, boxY,
            titleY, versionY, warnY, warnH,
            featTitleY, featStartY, featStride,
            creditY, creditMaxHeight,
            buttonY, buttonH
        );
    }

    /** Screen shown after Accept; null means the title screen chosen by the config. */
    private final net.minecraft.client.gui.screens.Screen target;

    public ZaynrWelcomeScreen() {
        this(null);
    }

    public ZaynrWelcomeScreen(net.minecraft.client.gui.screens.Screen target) {
        super(Component.translatable("zaynr.welcome.title"));
        this.target = target;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        super.init();

        Layout layout = computeLayout(this.width, this.height);
        int boxWidth = layout.boxWidth();
        int boxX = layout.boxX();

        int buttonY = layout.buttonY();
        int buttonSpacing = 6;
        int totalButtonsWidth = boxWidth - 32;
        int btnWidth = (totalButtonsWidth - (buttonSpacing * 2)) / 3;

        // Order: Accept (primary), Wiki, Close.
        int btnAcceptX = boxX + 16;
        int btnWikiX = btnAcceptX + btnWidth + buttonSpacing;
        int btnQuitX = btnWikiX + btnWidth + buttonSpacing;

        this.addRenderableWidget(Button.builder(
            Component.translatable("zaynr.welcome.accept"),
            button -> accept()
        ).bounds(btnAcceptX, buttonY, btnWidth, layout.buttonH()).build());

        this.addRenderableWidget(Button.builder(
            Component.translatable("zaynr.welcome.wiki"),
            ConfirmLinkScreen.confirmLink(this, WIKI_URI)
        ).bounds(btnWikiX, buttonY, btnWidth, layout.buttonH()).build());

        this.addRenderableWidget(Button.builder(
            Component.translatable("zaynr.welcome.quit"),
            button -> quitGame()
        ).bounds(btnQuitX, buttonY, btnWidth, layout.buttonH()).build());
    }

    public void accept() {
        isWelcomeShown = true;
        ZaynrConfig config = ZaynrConfig.get();
        ZaynrCreditsScreen.markFirstRunShown(config);
        if (this.minecraft != null && this.target != null) {
            this.minecraft.gui.setScreen(this.target);
        } else if (this.minecraft != null) {
            if (dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("custom_title")
                    && config.menu.enabled
                    && "custom".equalsIgnoreCase(config.menu.mode)) {
                this.minecraft.gui.setScreen(new ZaynrTitleScreen());
            } else {
                this.minecraft.gui.setScreen(new TitleScreen());
            }
        }
    }

    private void quitGame() {
        if (this.minecraft != null) {
            this.minecraft.stop();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fill(0, 0, this.width, this.height, 0xD0080B12);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Layout layout = computeLayout(this.width, this.height);
        int boxWidth = layout.boxWidth();
        int boxHeight = layout.boxHeight();
        int boxX = layout.boxX();
        int boxY = layout.boxY();
        int centerX = boxX + boxWidth / 2;

        DialogThemeRenderer.window(extractor, boxX, boxY, boxWidth, boxHeight, layout.warnY() - 2);

        Font font = this.font;
        extractor.centeredText(font, Component.translatable("zaynr.welcome.title"), centerX, layout.titleY(), 0xFFFFFFFF);
        extractor.centeredText(font, Component.translatable("zaynr.welcome.version", dev.zellys.zaynr.ui.ZaynrUiManager.modVersion()), centerX, layout.versionY(), 0xFFA4ACB9);

        int warnY = layout.warnY();
        int warnW = boxWidth - 28;
        extractor.fill(boxX + 14, warnY, boxX + 14 + warnW, warnY + layout.warnH(), 0x33B45309);
        extractor.fill(boxX + 14, warnY, boxX + 16, warnY + layout.warnH(), 0xFFF59E0B);
        String warnText = Component.translatable("zaynr.welcome.alpha_notice").getString();
        String fittedWarn = font.width(warnText) > warnW - 14 ? font.plainSubstrByWidth(warnText, warnW - 14) : warnText;
        extractor.text(font, fittedWarn, boxX + 22, warnY + (layout.warnH() - 8) / 2, 0xFFFDE68A);

        int maxFeatW = boxWidth - 36;
        extractor.text(font, Component.translatable("zaynr.welcome.features_title"), boxX + 16, layout.featTitleY(), 0xFF93C5FD);
        String[] featureKeys = {
            "zaynr.welcome.feature_menu",
            "zaynr.welcome.feature_anim",
            "zaynr.welcome.feature_bridge",
            "zaynr.welcome.feature_compat"
        };
        for (int i = 0; i < featureKeys.length; i++) {
            String raw = Component.translatable(featureKeys[i]).getString();
            String fitted = font.width(raw) > maxFeatW ? font.plainSubstrByWidth(raw, maxFeatW - 6) + "…" : raw;
            extractor.text(font, fitted, boxX + 20, layout.featStartY() + (i * layout.featStride()), 0xFFCBD5E1);
        }

        int maxCreditW = boxWidth - 28;
        List<FormattedCharSequence> creditLines = font.split(Component.translatable("zaynr.welcome.credits"), maxCreditW);
        int maxLines = Math.min(2, creditLines.size());
        int totalCreditH = maxLines * 10 - 1;
        int creditStartY = layout.creditY() + Math.max(0, (layout.creditMaxHeight() - totalCreditH) / 2);
        for (int i = 0; i < maxLines; i++) {
            FormattedCharSequence line = creditLines.get(i);
            int lineW = font.width(line);
            extractor.text(font, line, centerX - lineW / 2, creditStartY + (i * 10), 0xFF94A3B8, false);
        }

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }
}
