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
package dev.zellys.zaynr.mixin.anim;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsMixin {

    @ModifyConstant(method = "tick", constant = @Constant(floatValue = 0.4f))
    private float zaynr$smoothRaise(float original) {
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !ZaynrConfig.get().animations.enabled
                || !ZaynrConfig.get().animations.smoothSwapping
                || ZaynrConfig.get().menu.reduceMotion) {
            return original;
        }
        return zaynr$step();
    }

    @ModifyConstant(method = "tick", constant = @Constant(floatValue = -0.4f))
    private float zaynr$smoothLower(float original) {
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !ZaynrConfig.get().animations.enabled
                || !ZaynrConfig.get().animations.smoothSwapping
                || ZaynrConfig.get().menu.reduceMotion) {
            return original;
        }
        return -zaynr$step();
    }

    @Unique
    private static float zaynr$step() {
        return dev.zellys.zaynr.anim.HandSwap.step();
    }
}
