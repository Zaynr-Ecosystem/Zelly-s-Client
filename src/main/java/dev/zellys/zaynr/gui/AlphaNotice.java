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
import net.minecraft.network.chat.Component;

/** The "alpha version" line at the top of the title screen, off by default. */
public final class AlphaNotice {

    private static final int WARNING = 0xFFFFC857;
    private static int framesDrawn = 0;

    private AlphaNotice() {
    }

    public static void draw(GuiGraphicsExtractor graphics, Font font, int screenWidth) {
        if (!ZaynrConfig.get().menu.showAlphaDisclaimer) {
            return;
        }
        graphics.centeredText(font, Component.translatable("zaynr.menu.alpha_disclaimer"), screenWidth / 2, 4, WARNING);
        framesDrawn++;
    }

    /** Frames drawn so far; read by the client gametest. */
    public static int framesDrawn() {
        return framesDrawn;
    }
}
