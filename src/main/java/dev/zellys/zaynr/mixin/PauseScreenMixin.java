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

import dev.zellys.zaynr.gui.ZaynrCreditsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    @Shadow
    @Final
    private boolean showPauseMenu;

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void zaynr$addCreditsButton(CallbackInfo ci) {
        if (!this.showPauseMenu) {
            return;
        }
        int btnW = 84;
        int btnH = 20;
        int btnX = 8;
        int btnY = Math.max(8, this.height - btnH - 8);
        Button creditsBtn = Button.builder(
            Component.translatable("zaynr.credits.button"),
            button -> {
                if (this.minecraft != null) {
                    this.minecraft.gui.setScreen(new ZaynrCreditsScreen(this, false));
                }
            }
        ).bounds(btnX, btnY, btnW, btnH).build();
        creditsBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.credits.button.tooltip")));
        this.addRenderableWidget(creditsBtn);
    }
}
