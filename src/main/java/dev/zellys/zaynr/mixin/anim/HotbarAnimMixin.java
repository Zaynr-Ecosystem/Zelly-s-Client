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

import dev.zellys.zaynr.anim.HotbarAnimManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The second sprite of the item hotbar is the selection frame. */
@Mixin(Hud.class)
public abstract class HotbarAnimMixin {

    private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";

    @ModifyArg(method = "extractItemHotbar", at = @At(value = "INVOKE", target = BLIT, ordinal = 1), index = 2)
    private int zaynr$selectorX(int x) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return x;
        }
        return HotbarAnimManager.updateSelectorX(x, player.getInventory().getSelectedSlot(), player.getUUID());
    }

    @ModifyArg(method = "extractItemHotbar", at = @At(value = "INVOKE", target = BLIT, ordinal = 1), index = 3)
    private int zaynr$selectorY(int y) {
        return HotbarAnimManager.updateSelectorY(y);
    }
}
