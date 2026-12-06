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
package dev.zellys.zaynr.mixin.gui;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin extends AbstractWidget {

    public AbstractButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
    private void zaynr$customButtonSprite(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("animations")
                || !ZaynrConfig.get().animations.darkDialogs) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.gui != null && client.gui.screen() instanceof DialogScreen) {
            boolean active = this.isActive();
            boolean hovered = this.isHoveredOrFocused();

            int bg = !active ? 0xFF101217 : (hovered ? 0xFF222836 : 0xFF141720);
            int border = !active ? 0xFF222630 : (hovered ? 0xFFFFFFFF : 0xFF3A4150);

            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
            graphics.outline(this.getX(), this.getY(), this.width, this.height, border);
            if (hovered && active) {
                graphics.outline(this.getX() + 1, this.getY() + 1, this.width - 2, this.height - 2, 0x30FFFFFF);
            }
            ci.cancel();
        }
    }
}
