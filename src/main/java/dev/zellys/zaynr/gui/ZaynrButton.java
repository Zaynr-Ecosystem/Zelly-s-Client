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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The flat dark button of the hub and the mod's other screens, with an optional item icon. */
public class ZaynrButton extends Button {
    private static final int ICON_SPACE = 20;
    private Item icon;
    private ItemStack iconStack;

    /** Stores the item only; the stack is built at draw time, once item components are bound (not on the title screen). */
    ZaynrButton withIcon(Item item) {
        this.icon = item;
        return this;
    }

    public ZaynrButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        String rawLabel = this.getMessage().getString();
        int iconSpace = this.icon == null || this.height < 16 ? 0 : ICON_SPACE;
        int textRoom = this.width - iconSpace;
        int textX = this.getX() + iconSpace + textRoom / 2;
        String label = font.width(rawLabel) > textRoom - 6
            ? font.plainSubstrByWidth(rawLabel, Math.max(0, textRoom - 10)) + "…"
            : rawLabel;

        if (!this.active) {
            int bg = 0xFF101217;
            int border = 0xFF222630;
            int textColor = 0xFF555D6C;

            extractor.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
            extractor.outline(this.getX(), this.getY(), this.width, this.height, border);

            int textY = this.getY() + (this.height - 8) / 2;
            extractor.centeredText(font, label, textX, textY, textColor);
            extractIcon(extractor, iconSpace);
            return;
        }

        boolean hovered = this.isHoveredOrFocused();
        int bg = hovered ? 0xFF222836 : 0xFF141720;
        int border = hovered ? 0xFFFFFFFF : 0xFF3A4150;
        int textColor = hovered ? 0xFFFFFFFF : 0xFFD8DDE6;

        extractor.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
        extractor.outline(this.getX(), this.getY(), this.width, this.height, border);
        if (hovered) {
            extractor.outline(this.getX() + 1, this.getY() + 1, this.width - 2, this.height - 2, 0x25FFFFFF);
        }

        int textY = this.getY() + (this.height - 8) / 2;
        extractor.centeredText(font, label, textX, textY, textColor);
        extractIcon(extractor, iconSpace);
    }

    private void extractIcon(GuiGraphicsExtractor extractor, int iconSpace) {
        if (iconSpace > 0 && BuiltInRegistries.ITEM.wrapAsHolder(this.icon).areComponentsBound()) {
            if (this.iconStack == null) {
                this.iconStack = new ItemStack(this.icon);
            }
            extractor.item(this.iconStack, this.getX() + 3, this.getY() + (this.height - 16) / 2);
        }
    }
}
