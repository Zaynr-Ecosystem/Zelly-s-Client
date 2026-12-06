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

import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrConfigScreen;
import dev.zellys.zaynr.gui.ZaynrTitleScreen;
import dev.zellys.zaynr.keybind.ZaynrKeybinds;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import dev.zellys.zaynr.gui.AlphaNotice;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void zaynr$onInitReturn(CallbackInfo ci) {
        ZaynrConfig config = ZaynrConfig.get();
        if (ZaynrUiManager.isFeatureEnabled("custom_title")
                && config.menu.enabled
                && "vanilla".equalsIgnoreCase(config.menu.mode)) {
            int btnW = 140;
            int btnH = 20;
            int btnX = (this.width - btnW) / 2;
            int btnY = this.height - 26;
            this.addRenderableWidget(Button.builder(
                Component.translatable("zaynr.menu.zc_toggle"),
                button -> {
                    config.menu.mode = "custom";
                    ZaynrConfig.save();
                    Minecraft client = Minecraft.getInstance();
                    client.gui.setScreen(new ZaynrTitleScreen());
                }
            ).bounds(btnX, btnY, btnW, btnH).build());
        }
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void zaynr$alphaNotice(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        AlphaNotice.draw(graphics, this.font, this.width);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (ZaynrKeybinds.getOpenConfigKey() != null && ZaynrKeybinds.getOpenConfigKey().matches(event)) {
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen(new ZaynrConfigScreen(this));
                return true;
            }
        }
        return super.keyPressed(event);
    }
}
