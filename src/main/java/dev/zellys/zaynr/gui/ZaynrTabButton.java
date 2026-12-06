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

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A hub tab: the active one is lit and underlined. */
public class ZaynrTabButton extends Button {
    private final boolean active;

    public ZaynrTabButton(int x, int y, int width, int height, Component message, boolean active, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.active = active;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        boolean hovered = this.isHoveredOrFocused();
        int bg = this.active ? 0xFF202634 : (hovered ? 0xFF1A1F2B : 0xFF11141B);
        int border = this.active ? 0xFFFFFFFF : (hovered ? 0xFF8A92A0 : 0xFF2B313E);
        int textColor = this.active || hovered ? 0xFFFFFFFF : 0xFF8A92A0;

        extractor.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
        extractor.outline(this.getX(), this.getY(), this.width, this.height, border);

        if (this.active) {
            extractor.fill(this.getX(), this.getY() + this.height - 2, this.getX() + this.width, this.getY() + this.height, 0xFFFFFFFF);
        }

        Font font = Minecraft.getInstance().font;
        int textY = this.getY() + (this.height - 8) / 2;
        extractor.centeredText(font, this.getMessage().getString(), this.getX() + this.width / 2, textY, textColor);
    }
}
