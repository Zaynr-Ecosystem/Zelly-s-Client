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
package dev.zellys.zaynr.mixin.container;

import dev.zellys.zaynr.container.ContainerLabels;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The merchant screen draws its labels itself, so both classes are targeted. */
@Mixin({AbstractContainerScreen.class, MerchantScreen.class})
public abstract class ContainerLabelMixin {

    @Redirect(method = "extractLabels", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private void zaynr$label(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color, boolean shadow) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        boolean inventory = text == ((ContainerScreenAccessor) screen).zaynr$inventoryTitle();
        if (!inventory && text != screen.getTitle()) {
            graphics.text(font, text, x, y, color, shadow);
            return;
        }
        ContainerLabels.draw(screen, graphics, font, text, inventory, x, y, color, shadow);
    }
}
