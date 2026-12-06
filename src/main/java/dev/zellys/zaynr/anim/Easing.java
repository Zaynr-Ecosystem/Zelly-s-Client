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

public final class Easing {

    private Easing() {
    }

    public static float easeOutCubic(float t) {
        float inv = 1.0f - t;
        return 1.0f - (inv * inv * inv);
    }

    public static float easeOutQuad(float t) {
        float inv = 1.0f - t;
        return 1.0f - (inv * inv);
    }

    public static float easeOutSine(float t) {
        return (float) Math.sin((t * Math.PI) / 2.0);
    }

    public static float smoothStep(float t) {
        float clamped = clamp(t, 0.0f, 1.0f);
        return clamped * clamped * (3.0f - 2.0f * clamped);
    }

    public static float exponentialDecay(float current, float target, float speed, float deltaSeconds) {
        if (deltaSeconds <= 0.0f) {
            return current;
        }
        float factor = 1.0f - (float) Math.exp(-speed * deltaSeconds);
        return current + (target - current) * factor;
    }

    public static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        return Math.min(value, max);
    }
}
