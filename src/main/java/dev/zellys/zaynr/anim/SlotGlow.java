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

import dev.zellys.zaynr.config.ZaynrConfig;

/** Soft pulsing frame around the container slot under the cursor. */
public final class SlotGlow {

    private static final int DEFAULT_RGB = 0xA8D8FF;
    /** Colours the config screen cycles through; any RRGGBB typed in the file works too. */
    public static final java.util.List<String> PRESETS = java.util.List.of("A8D8FF", "FFFFFF", "FFD27F", "C9A0FF");
    private static final long PERIOD_MS = 1200L;
    private static int framesDrawn = 0;

    private SlotGlow() {
    }

    public static boolean isEnabled() {
        ZaynrConfig config = ZaynrConfig.get();
        return dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                && config.animations.enabled
                && config.animations.containerGlow;
    }

    /** ARGB colour at a moment in time; with reduced motion the glow holds still. */
    public static int color(long nowMs, boolean still) {
        double wave = still ? 0.5 : 0.5 + 0.5 * Math.sin(2.0 * Math.PI * (nowMs % PERIOD_MS) / PERIOD_MS);
        int alpha = 96 + (int) Math.round(wave * 128.0);
        return (alpha << 24) | rgb(ZaynrConfig.get().animations.containerGlowColor);
    }

    static int rgb(String hex) {
        return hex != null && hex.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(hex, 16) : DEFAULT_RGB;
    }

    public static void countFrame() {
        framesDrawn++;
    }

    /** Frames drawn so far; read by the client gametest. */
    public static int framesDrawn() {
        return framesDrawn;
    }
}
