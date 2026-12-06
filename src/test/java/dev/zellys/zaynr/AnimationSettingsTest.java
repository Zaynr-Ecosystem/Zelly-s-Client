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
package dev.zellys.zaynr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.zellys.zaynr.anim.SlotGlow;
import dev.zellys.zaynr.config.ZaynrConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class AnimationSettingsTest {

    @Test
    void swapSpeedSetsTheHandStepWithinVanillaBounds() {
        ZaynrConfig.AnimationConfig animations = new ZaynrConfig.AnimationConfig();
        assertEquals(0.32f, animations.swapStep(), 1e-6f);
        animations.swappingSpeed = 9.0f;
        assertEquals(0.16f, animations.swapStep(), 1e-6f);
        animations.swappingSpeed = 0.01f;
        assertEquals(0.04f, animations.swapStep(), 1e-6f);
        animations.swappingSpeed = 1000.0f;
        assertEquals(0.4f, animations.swapStep(), 1e-6f);
    }

    @Test
    void slotGlowPulsesAndHoldsStillWithReducedMotion() {
        assertNotEquals(SlotGlow.color(300L, false), SlotGlow.color(900L, false));
        assertEquals(SlotGlow.color(300L, true), SlotGlow.color(900L, true));
        for (long now = 0L; now < 1200L; now += 50L) {
            int alpha = SlotGlow.color(now, false) >>> 24;
            assertTrue(alpha >= 96 && alpha <= 224, "alpha " + alpha);
        }
    }

    @Test
    void everyDeclaredAnimationMixinIsRegistered() throws IOException {
        String mixins;
        try (var in = Objects.requireNonNull(getClass().getResourceAsStream("/zaynr.mixins.json"))) {
            mixins = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        for (String name : new String[] {"anim.ChatAnimMixin", "anim.HotbarAnimMixin", "anim.SlotGlowMixin", "anim.FirstPersonHandsMixin"}) {
            assertTrue(mixins.contains(name), name);
        }
    }
}
