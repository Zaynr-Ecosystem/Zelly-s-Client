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

public final class ChatAnimManager {

    private static long latestMessageTime = -1L;
    private static float lastDrawnOffsetY = 0.0f;

    private ChatAnimManager() {
    }

    public static boolean isEnabled() {
        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !config.animations.enabled
                || !config.animations.smoothChat
                || config.menu.reduceMotion) {
            return false;
        }

        if (config.animations.respectExternalMods && ExternalModCompat.isModLoaded("chatanimation")) {
            return false;
        }

        return true;
    }

    public static void recordMessage() {
        if (!isEnabled()) {
            return;
        }
        latestMessageTime = System.currentTimeMillis();
    }

    /** Offset to apply to the chat this frame. */
    public static float drawOffsetY() {
        float offset = getLatestOffsetY();
        if (offset > 0.0f) {
            lastDrawnOffsetY = offset;
        }
        return offset;
    }

    /** Last non-zero offset the chat was really drawn with; read by the client gametest. */
    public static float lastDrawnOffsetY() {
        return lastDrawnOffsetY;
    }

    public static float getLatestOffsetY() {
        if (!isEnabled() || latestMessageTime < 0L) {
            return 0.0f;
        }

        ZaynrConfig config = ZaynrConfig.get();
        long elapsed = System.currentTimeMillis() - latestMessageTime;
        if (elapsed >= config.animations.chatFadeDurationMs) {
            return 0.0f;
        }

        float progress = (float) elapsed / (float) Math.max(1, config.animations.chatFadeDurationMs);
        float factor = 1.0f - Easing.easeOutCubic(progress);
        return factor * 9.0f;
    }
}
