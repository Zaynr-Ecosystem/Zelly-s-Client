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

/** Hand height step per tick used by the smooth swap, from the swap speed setting. */
public final class HandSwap {

    private static float lastStep = 0.0f;

    private HandSwap() {
    }

    public static float step() {
        lastStep = ZaynrConfig.get().animations.swapStep();
        return lastStep;
    }

    /** Last step handed to the game; read by the client gametest. */
    public static float lastStep() {
        return lastStep;
    }
}
