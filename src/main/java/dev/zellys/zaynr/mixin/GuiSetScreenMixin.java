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
package dev.zellys.zaynr.mixin;

import dev.zellys.zaynr.anim.ScreenAnimManager;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrCreditsScreen;
import dev.zellys.zaynr.gui.ZaynrTitleScreen;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiSetScreenMixin {

    @Shadow
    private Screen screen;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen zaynr$redirectTitleScreen(Screen screen) {
        if (screen != null && screen.getClass() == TitleScreen.class) {
            ZaynrConfig config = ZaynrConfig.get();
            boolean useCustomTitle = ZaynrUiManager.isFeatureEnabled("custom_title")
                && config.menu.enabled
                && "custom".equalsIgnoreCase(config.menu.mode);
            Screen target = useCustomTitle ? new ZaynrTitleScreen() : screen;
            if (ZaynrCreditsScreen.shouldShowOnStartup(config)) {
                return new dev.zellys.zaynr.gui.ZaynrWelcomeScreen(target);
            }
            return target;
        }
        return screen;
    }

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void zaynr$trackScreenChange(Screen screen, CallbackInfo ci) {
        ScreenAnimManager.onScreenChanged(this.screen, screen);
    }
}
