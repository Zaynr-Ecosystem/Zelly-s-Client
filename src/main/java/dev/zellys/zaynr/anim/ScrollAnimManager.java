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

public final class ScrollAnimManager {

    private ScrollAnimManager() {
    }

    public static boolean isEnabled() {
        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !config.animations.enabled
                || !config.animations.smoothScroll
                || config.menu.reduceMotion) {
            return false;
        }

        if (config.animations.respectExternalMods
                && (ExternalModCompat.isModLoaded("smoothscroll")
                || ExternalModCompat.isModLoaded("smoothscrollingrefurbished"))) {
            return false;
        }

        return true;
    }

    public static double update(double current, double target, double maxScroll, boolean isDragging, float deltaSeconds) {
        if (!isEnabled()) {
            return target;
        }

        if (isDragging) {
            return target;
        }

        double clampedTarget = Math.max(0.0, Math.min(target, maxScroll));
        if (Math.abs(current - clampedTarget) < 0.2) {
            return clampedTarget;
        }

        ZaynrConfig config = ZaynrConfig.get();
        float decayed = Easing.exponentialDecay((float) current, (float) clampedTarget, config.animations.scrollSpeed, deltaSeconds);
        return Math.max(0.0, Math.min(decayed, maxScroll));
    }
}
