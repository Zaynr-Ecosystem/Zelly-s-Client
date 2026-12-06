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

import java.util.UUID;

public final class HotbarAnimManager {

    private static float currentX = -1.0f;
    private static UUID lastPlayerUuid = null;
    private static long lastTimeMs = -1L;
    private static boolean resetRequested = true;
    private static int lastSlot = -1;
    private static long lastSlotChangeMs = -1L;

    private HotbarAnimManager() {
    }

    public static void requestReset() {
        resetRequested = true;
    }

    /** Last X the selector was drawn at; read by the client gametest. */
    public static float drawnSelectorX() {
        return currentX;
    }

    public static int updateSelectorX(int calculatedX, int slot, UUID playerUuid) {
        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !config.animations.enabled
                || !config.animations.smoothHotbar
                || config.menu.reduceMotion) {
            currentX = calculatedX;
            return calculatedX;
        }

        if (config.animations.respectExternalMods && ExternalModCompat.isModLoaded("smoothhud")) {
            currentX = calculatedX;
            return calculatedX;
        }

        long now = System.currentTimeMillis();
        if (slot != lastSlot) {
            lastSlot = slot;
            lastSlotChangeMs = now;
        }

        if (resetRequested || lastTimeMs < 0 || (now - lastTimeMs) > config.animations.hotbarResetMs
                || (playerUuid != null && !playerUuid.equals(lastPlayerUuid))
                || Math.abs(calculatedX - currentX) > 220.0f) {
            currentX = calculatedX;
            lastPlayerUuid = playerUuid;
            lastTimeMs = now;
            resetRequested = false;
            return calculatedX;
        }

        float deltaSeconds = Math.min((now - lastTimeMs) / 1000.0f, 0.1f);
        lastTimeMs = now;

        float diff = (float) calculatedX - currentX;
        if (Math.abs(diff) < 0.05f) {
            currentX = calculatedX;
        } else {
            float speed = Math.max(1.0f, config.animations.hotbarSpeed);
            float factor = 1.0f - (float) Math.exp(-speed * deltaSeconds);
            currentX += diff * Math.min(1.0f, factor);
        }

        return Math.round(currentX);
    }

    public static int updateSelectorY(int calculatedY) {
        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !config.animations.enabled
                || !config.animations.smoothHotbar
                || config.menu.reduceMotion) {
            return calculatedY;
        }

        if (config.animations.respectExternalMods && ExternalModCompat.isModLoaded("smoothhud")) {
            return calculatedY;
        }

        if (lastSlotChangeMs < 0L) {
            return calculatedY;
        }

        long elapsedMs = System.currentTimeMillis() - lastSlotChangeMs;
        if (elapsedMs > config.animations.hotbarPulseMs) {
            return calculatedY;
        }

        float t = elapsedMs / (float) Math.max(1, config.animations.hotbarPulseMs);
        float bounce = (float) (Math.sin(t * Math.PI) * Math.exp(-3.0f * t));
        return calculatedY - Math.round(bounce * 1.5f);
    }
}
