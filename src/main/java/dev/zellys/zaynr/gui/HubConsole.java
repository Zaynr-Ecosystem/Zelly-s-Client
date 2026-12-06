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
import dev.zellys.zaynr.ui.ConsoleText;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

import java.util.List;
import java.util.function.Consumer;

/**
 * The hub's message bar: the last message wraps into as many lines as the config allows, stays expanded over the
 * screen while it is fresh or hovered, folds to one line afterwards, and a click copies it whole.
 */
final class HubConsole {

    static final int COLOR_ERROR = 0xFFB8C0CC;
    static final int COLOR_OK = 0xFFFFFFFF;
    static final int COLOR_INFO = 0xFFE2E8F0;
    static final int COLOR_SENT = 0xFFA4ACB9;
    static final int MAX_MESSAGE_CHARS = 1000;

    private static final long EXPANDED_MS = 8000L;
    private static final int MAX_LINES_LIMIT = 10;
    private static final int LINE_STEP = 10;

    private String message = "";
    private int color = COLOR_SENT;
    /** When the message arrived: it stays expanded over the screen for a few seconds, then folds to one line. */
    private long arrivedAt = 0L;
    private int x;
    private int y;
    private int w;
    private int h;

    void set(String text, int textColor) {
        this.message = text;
        this.color = textColor;
        this.arrivedAt = Util.getMillis();
    }

    /** A message from the server: cut to a sane length and coloured by its status. */
    void setFromServer(String text, String status) {
        if (text == null || text.isBlank()) {
            return;
        }
        set(clean(text), statusColor(status));
    }

    static String clean(String text) {
        String clean = text.trim();
        if (clean.length() > MAX_MESSAGE_CHARS) {
            clean = clean.substring(0, MAX_MESSAGE_CHARS - 1) + ConsoleText.ELLIPSIS;
        }
        return clean;
    }

    static int statusColor(String status) {
        return switch (status == null ? "" : status) {
            case "error" -> COLOR_ERROR;
            case "ok" -> COLOR_OK;
            default -> COLOR_INFO;
        };
    }

    private boolean hasMessage() {
        return this.message != null && !this.message.isBlank();
    }

    private List<String> lines(Font font, String text, int panelWidth) {
        int maxLines = Math.clamp(ZaynrConfig.get().menu.consoleMaxLines, 1, MAX_LINES_LIMIT);
        return ConsoleText.wrap(text, Math.max(0, panelWidth - 40), maxLines, font::width);
    }

    /** Draws the bar with the first line of the message, or the hint when there is none. */
    void drawBar(GuiGraphicsExtractor extractor, Font font, HubLayout layout, String hint) {
        int panelX = layout.panelX();
        int panelWidth = layout.panelWidth();
        int barY = layout.barY();
        int barH = layout.barH();
        extractor.fill(panelX + 14, barY, panelX + panelWidth - 14, barY + barH, 0xFF0B0D12);
        extractor.outline(panelX + 14, barY, panelWidth - 28, barH, 0xFF222630);

        List<String> barLines = lines(font, hasMessage() ? this.message : hint, panelWidth);
        this.x = panelX + 14;
        this.w = panelWidth - 28;
        this.y = barY;
        this.h = barH;
        extractor.text(font, barLines.isEmpty() ? "" : barLines.get(0), panelX + 20, barY + (barH - 8) / 2, this.color);
    }

    /** Draws the full wrapped message in a box above the bar, on top of the buttons, while it is fresh or hovered. */
    void drawOverlay(GuiGraphicsExtractor extractor, Font font, HubLayout layout, int mouseX, int mouseY) {
        List<String> lines = hasMessage() ? lines(font, this.message, layout.panelWidth()) : List.of();
        if (!expanded(mouseX, mouseY, lines.size())) {
            return;
        }
        int panelX = layout.panelX();
        int panelWidth = layout.panelWidth();
        int barBottom = layout.barY() + layout.barH();
        int height = lines.size() * LINE_STEP + 8;
        int top = barBottom - height;
        extractor.fill(panelX + 14, top, panelX + panelWidth - 14, barBottom, 0xFF0B0D12);
        extractor.outline(panelX + 14, top, panelWidth - 28, height, 0xFF3D4452);
        for (int i = 0; i < lines.size(); i++) {
            extractor.text(font, lines.get(i), panelX + 20, top + 4 + i * LINE_STEP, this.color);
        }
        this.y = top;
        this.h = barBottom - top;
    }

    private boolean over(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.w && mouseY >= this.y && mouseY < this.y + this.h;
    }

    private boolean expanded(double mouseX, double mouseY, int lineCount) {
        return lineCount > 1 && (Util.getMillis() - this.arrivedAt < EXPANDED_MS || over(mouseX, mouseY));
    }

    /** A left click on the console copies its full message; returns whether it did. */
    boolean copyOnClick(int button, double mouseX, double mouseY, Consumer<String> clipboard) {
        if (button == 0 && over(mouseX, mouseY) && hasMessage()) {
            clipboard.accept(ChatFormatting.stripFormatting(this.message));
            this.arrivedAt = Util.getMillis();
            return true;
        }
        return false;
    }
}
