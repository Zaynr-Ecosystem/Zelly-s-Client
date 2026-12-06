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

import dev.zellys.zaynr.anim.SlotGlow;
import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class SlotGlowMixin {

    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "extractSlotHighlightFront", at = @At("TAIL"))
    private void zaynr$glow(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Slot slot = this.hoveredSlot;
        if (slot == null || !slot.isHighlightable() || !SlotGlow.isEnabled()) {
            return;
        }
        int color = SlotGlow.color(System.currentTimeMillis(), ZaynrConfig.get().menu.reduceMotion);
        graphics.outline(slot.x - 2, slot.y - 2, 20, 20, color);
        graphics.outline(slot.x - 3, slot.y - 3, 22, 22, (color & 0x00FFFFFF) | ((color >>> 25) << 24));
        SlotGlow.countFrame();
    }
}
