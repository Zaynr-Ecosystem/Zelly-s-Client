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

import dev.zellys.zaynr.anim.ScrollAnimManager;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractScrollArea.class)
public abstract class ScrollAreaMixin extends AbstractWidget {

    @Shadow
    private double scrollAmount;

    @Shadow
    private boolean scrolling;

    @Shadow
    public abstract int maxScrollAmount();

    @Shadow
    protected abstract double scrollRate();

    @Shadow
    public abstract void setScrollAmount(double amount);

    @Unique
    private double zaynr$targetScroll = 0.0;

    @Unique
    private long zaynr$lastScrollTime = -1L;

    @Unique
    private boolean zaynr$isUpdating = false;

    protected ScrollAreaMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void zaynr$onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
        if (!ScrollAnimManager.isEnabled() || !this.visible) {
            return;
        }

        double max = this.maxScrollAmount();
        if (this.zaynr$lastScrollTime < 0L) {
            this.zaynr$targetScroll = this.scrollAmount;
        }

        double step = verticalAmount * this.scrollRate();
        this.zaynr$targetScroll = Math.max(0.0, Math.min(this.zaynr$targetScroll - step, max));
        this.zaynr$lastScrollTime = System.currentTimeMillis();
        cir.setReturnValue(true);
    }

    /**
     * Advances the wheel animation once per rendered frame. Vanilla scroll areas never read {@code scrollAmount()}
     * while drawing (the scrollbar reads the field directly), so driving the animation from that getter left the
     * dialog frozen after a wheel tick. {@code extractScrollbar} runs every frame for every scroll area.
     */
    @Inject(method = "extractScrollbar", at = @At("HEAD"))
    private void zaynr$advanceSmoothScroll(net.minecraft.client.gui.GuiGraphicsExtractor extractor, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ScrollAnimManager.isEnabled() || this.zaynr$isUpdating) {
            return;
        }

        long now = System.currentTimeMillis();
        if (this.scrolling) {
            this.zaynr$targetScroll = this.scrollAmount;
            this.zaynr$lastScrollTime = now;
            return;
        }

        if (this.zaynr$lastScrollTime > 0L) {
            float delta = Math.min((now - this.zaynr$lastScrollTime) / 1000.0f, 0.1f);
            this.zaynr$lastScrollTime = now;
            if (Math.abs(this.scrollAmount - this.zaynr$targetScroll) > 0.05) {
                if (delta <= 0.0f) {
                    // Two frames in the same millisecond: keep the time stamp and wait for the next one.
                    this.zaynr$lastScrollTime = now - 1L;
                    return;
                }
                double next = ScrollAnimManager.update(this.scrollAmount, this.zaynr$targetScroll, this.maxScrollAmount(), false, delta);
                this.zaynr$isUpdating = true;
                try {
                    this.setScrollAmount(next);
                } finally {
                    this.zaynr$isUpdating = false;
                }
            } else {
                // Arrived: stop ticking until the next wheel event.
                this.zaynr$lastScrollTime = -1L;
            }
        }
    }

    @Inject(method = "setScrollAmount", at = @At("HEAD"))
    private void zaynr$onSetScrollAmount(double amount, CallbackInfo ci) {
        // Any move that is not our own animation step (keyboard focus, drag, refresh) becomes the new target,
        // so the animation never pulls the area back to an old position.
        if (!this.zaynr$isUpdating) {
            this.zaynr$targetScroll = Math.max(0.0, Math.min(amount, this.maxScrollAmount()));
        }
    }
}
