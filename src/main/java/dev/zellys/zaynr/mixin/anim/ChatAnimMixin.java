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

import dev.zellys.zaynr.anim.ChatAnimManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatAnimMixin {

    @Unique
    private boolean zaynr$moved = false;

    @Inject(method = "addMessage", at = @At("HEAD"))
    private void zaynr$onMessage(CallbackInfo ci) {
        ChatAnimManager.recordMessage();
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    private void zaynr$slideIn(GuiGraphicsExtractor graphics, Font font, int ticks, int mouseX, int mouseY,
                                     ChatComponent.DisplayMode mode, boolean insert, CallbackInfo ci) {
        float offset = ChatAnimManager.drawOffsetY();
        this.zaynr$moved = offset > 0.0f;
        if (this.zaynr$moved) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0f, offset);
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("RETURN"))
    private void zaynr$restore(GuiGraphicsExtractor graphics, Font font, int ticks, int mouseX, int mouseY,
                                     ChatComponent.DisplayMode mode, boolean insert, CallbackInfo ci) {
        if (this.zaynr$moved) {
            graphics.pose().popMatrix();
            this.zaynr$moved = false;
        }
    }
}
