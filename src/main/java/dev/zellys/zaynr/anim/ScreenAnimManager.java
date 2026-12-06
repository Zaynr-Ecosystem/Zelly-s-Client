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
package dev.zellys.zaynr.anim;

import dev.zellys.zaynr.compat.ExternalModCompat;
import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class ScreenAnimManager {

    private static long openTimeMs = -1L;
    private static boolean isApplied = false;

    private ScreenAnimManager() {
    }

    public static void onScreenChanged(Screen oldScreen, Screen newScreen) {
        if (newScreen == null) {
            openTimeMs = -1L;
            isApplied = false;
            return;
        }

        if (oldScreen instanceof AbstractContainerScreen && newScreen instanceof AbstractContainerScreen) {
            return;
        }

        openTimeMs = System.currentTimeMillis();
        isApplied = false;
    }

    public static float getProgress() {
        if (openTimeMs < 0L) {
            return 1.0f;
        }
        ZaynrConfig config = ZaynrConfig.get();
        int duration = Math.max(1, config.animations.screenDurationMs);
        long elapsed = System.currentTimeMillis() - openTimeMs;
        if (elapsed >= duration) {
            return 1.0f;
        }
        return (float) elapsed / (float) duration;
    }

    public static void push(GuiGraphicsExtractor graphics, Screen screen) {
        if (graphics == null || screen == null) {
            return;
        }

        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !config.animations.enabled
                || !config.animations.smoothScreen
                || config.menu.reduceMotion) {
            return;
        }

        if (config.animations.respectExternalMods && ExternalModCompat.isModLoaded("smoothgui")) {
            return;
        }

        if (isApplied || openTimeMs < 0L) {
            return;
        }

        float progress = getProgress();
        if (progress >= 1.0f) {
            return;
        }

        float factor = 1.0f - Easing.easeOutCubic(progress);
        float displacement = factor * config.animations.screenDisplacement;
        if (displacement <= 0.05f) {
            return;
        }

        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0f, displacement);
        isApplied = true;
    }

    public static void pop(GuiGraphicsExtractor graphics) {
        if (!isApplied || graphics == null) {
            return;
        }

        graphics.pose().popMatrix();
        isApplied = false;
    }
}