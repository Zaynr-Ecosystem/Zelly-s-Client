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

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.dialog.DialogScreen;

public final class DialogThemeRenderer {

    private static final int HEADER_BOTTOM = 32;
    private static final int EDGE = 2;

    // The game's own stone texture, so a resource pack restyles the menus too.
    private static final Identifier STONE = Identifier.withDefaultNamespace("textures/block/stone.png");
    private static final int TILE = 32;

    private DialogThemeRenderer() {
    }

    /** Menu panel: tiled stone, shaded so white text stays readable, framed by a raised border on all four sides. */
    static void panel(GuiGraphicsExtractor extractor, int x, int y, int width, int height) {
        for (int ty = y; ty < y + height; ty += TILE) {
            for (int tx = x; tx < x + width; tx += TILE) {
                int w = Math.min(TILE, x + width - tx);
                int h = Math.min(TILE, y + height - ty);
                extractor.blit(STONE, tx, ty, tx + w, ty + h, 0.0f, (float) w / TILE, 0.0f, (float) h / TILE);
            }
        }
        extractor.fill(x, y, x + width, y + height, 0x99080A0E);
        frame(extractor, x, y, width, height);
    }

    /** Black edge, light bevel (brighter top and left), thin shadow inside. */
    private static void frame(GuiGraphicsExtractor extractor, int x, int y, int width, int height) {
        extractor.outline(x - 1, y - 1, width + 2, height + 2, 0xFF05070A);
        extractor.fill(x, y, x + width, y + 2, 0xFFE8ECF4);
        extractor.fill(x, y, x + 2, y + height, 0xFFE8ECF4);
        extractor.fill(x + 2, y + height - 2, x + width, y + height, 0xFF9AA2B1);
        extractor.fill(x + width - 2, y + 2, x + width, y + height, 0xFF9AA2B1);
        extractor.outline(x + 2, y + 2, width - 4, height - 4, 0xFF222630);
    }

    /** Sunken strip for a panel's title: dark top and left edge, light bottom and right edge. */
    static void inset(GuiGraphicsExtractor extractor, int x, int y, int width, int height) {
        extractor.fill(x, y, x + width, y + height, 0xB005070A);
        extractor.fill(x, y, x + width, y + 1, 0xFF05070A);
        extractor.fill(x, y, x + 1, y + height, 0xFF05070A);
        extractor.fill(x, y + height - 1, x + width, y + height, 0xFF6B7384);
        extractor.fill(x + width - 1, y, x + width, y + height, 0xFF6B7384);
    }

    /** Framed panel with its title bar, from the panel's top edge down to {@code titleBottom}. */
    public static void window(GuiGraphicsExtractor extractor, int x, int y, int width, int height, int titleBottom) {
        panel(extractor, x, y, width, height);
        inset(extractor, x + 4, y + 4, width - 8, titleBottom - y - 4);
    }

    public static void render(GuiGraphicsExtractor extractor, DialogScreen<?> screen) {
        int width = screen.width;
        int height = screen.height;

        extractor.fill(0, 0, width, height, 0xB0080A0E);

        int modalWidth = Math.min(width - 4, Math.max(460, 2 * widestReach(screen, width / 2) + 12));
        // The frame holds the whole dialog: title bar, body and footer button.
        int left = (width - modalWidth) / 2;
        window(extractor, left, EDGE, modalWidth, height - 2 * EDGE, HEADER_BOTTOM - 1);
    }

    /** How far from the screen centre the dialog's buttons reach: long labels make them wider than the usual panel. */
    private static int widestReach(ContainerEventHandler parent, int centre) {
        int reach = 0;
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget widget) {
                reach = Math.max(reach, Math.max(centre - widget.getX(), widget.getX() + widget.getWidth() - centre));
            }
            if (child instanceof ContainerEventHandler nested) {
                reach = Math.max(reach, widestReach(nested, centre));
            }
        }
        return reach;
    }

    /** A raised stone-style slab for cards and buttons: lets the panel show through, lights up on hover. */
    static void slab(GuiGraphicsExtractor extractor, int x, int y, int width, int height, boolean hovered) {
        extractor.fill(x, y, x + width, y + height, hovered ? 0xE63A4252 : 0xCC141720);
        int light = hovered ? 0xFFFFFFFF : 0xFF8A92A0;
        extractor.fill(x, y, x + width, y + 1, light);
        extractor.fill(x, y, x + 1, y + height, light);
        extractor.fill(x, y + height - 1, x + width, y + height, 0xFF05070A);
        extractor.fill(x + width - 1, y, x + width, y + height, 0xFF05070A);
    }

}
