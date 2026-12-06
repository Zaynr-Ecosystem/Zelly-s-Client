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
package dev.zellys.zaynr.gui;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** The Mod Settings tab: one toggle per visual option of the mod, each saved the moment it is pressed. */
final class HubModSettingsTab {

    private final ZaynrInGameMenuScreen screen;

    HubModSettingsTab(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    private static Component stateMasc(boolean on) {
        return Component.translatable(on ? "zaynr.hub.state.on_m" : "zaynr.hub.state.off_m");
    }

    private static Component stateFem(boolean on) {
        return Component.translatable(on ? "zaynr.hub.state.on_f" : "zaynr.hub.state.off_f");
    }

    private static Component stateMascPlural(boolean on) {
        return Component.translatable(on ? "zaynr.hub.state.on_mp" : "zaynr.hub.state.off_mp");
    }

    private static Component stateFemPlural(boolean on) {
        return Component.translatable(on ? "zaynr.hub.state.on_fp" : "zaynr.hub.state.off_fp");
    }

    /** A button that shows an option's state, flips it on press, saves the config and redraws the tab. */
    private void addToggle(int x, int y, int w, int h, String labelKey, Component state, Runnable flip) {
        Button btn = new ZaynrButton(
            x, y, w, h,
            Component.translatable(labelKey, state),
            button -> {
                flip.run();
                ZaynrConfig.save();
                this.screen.rebuildContent();
            }
        );
        btn.setTooltip(Tooltip.create(Component.translatable(labelKey + ".tooltip")));
        this.screen.addContent(btn);
    }

    void build(HubLayout layout) {
        ZaynrConfig config = ZaynrConfig.get();
        int leftX = layout.leftX();
        int rightColX = layout.rightColX();
        int colW = layout.colW();
        int btnY = layout.modBtnY();
        int btnH = layout.modBtnH();
        int stride = layout.modRowStride();

        boolean customMenu = "custom".equalsIgnoreCase(config.menu.mode);
        Component menuStyleVal = Component.translatable(customMenu ? "zaynr.config.menu_style.custom" : "zaynr.config.menu_style.vanilla");
        addToggle(leftX, btnY, colW, btnH, "zaynr.hub.mod.menu_mode", menuStyleVal,
            () -> config.menu.mode = "custom".equalsIgnoreCase(config.menu.mode) ? "vanilla" : "custom");
        addToggle(leftX, btnY + stride, colW, btnH, "zaynr.hub.mod.splash", stateFem(config.menu.customSplash),
            () -> config.menu.customSplash = !config.menu.customSplash);
        addToggle(leftX, btnY + (stride * 2), colW, btnH, "zaynr.hub.mod.dialogs", stateMascPlural(config.animations.darkDialogs),
            () -> config.animations.darkDialogs = !config.animations.darkDialogs);
        addToggle(leftX, btnY + (stride * 3), colW, btnH, "zaynr.hub.mod.glow", stateMasc(config.animations.containerGlow),
            () -> config.animations.containerGlow = !config.animations.containerGlow);
        addToggle(rightColX, btnY, colW, btnH, "zaynr.hub.mod.anim", stateFemPlural(config.animations.enabled),
            () -> config.animations.enabled = !config.animations.enabled);
        addToggle(rightColX, btnY + stride, colW, btnH, "zaynr.hub.mod.screen", stateFem(config.animations.smoothScreen),
            () -> config.animations.smoothScreen = !config.animations.smoothScreen);
        addToggle(rightColX, btnY + (stride * 2), colW, btnH, "zaynr.hub.mod.chat", stateFem(config.animations.smoothChat),
            () -> config.animations.smoothChat = !config.animations.smoothChat);
        addToggle(rightColX, btnY + (stride * 3), colW, btnH, "zaynr.hub.mod.hotbar", stateFem(config.animations.smoothHotbar),
            () -> config.animations.smoothHotbar = !config.animations.smoothHotbar);
        addToggle(leftX, btnY + (stride * 4), colW, btnH, "zaynr.hub.mod.motion", stateMasc(config.menu.reduceMotion),
            () -> config.menu.reduceMotion = !config.menu.reduceMotion);
        addToggle(rightColX, btnY + (stride * 4), colW, btnH, "zaynr.hub.mod.scroll", stateMasc(config.animations.smoothScroll),
            () -> config.animations.smoothScroll = !config.animations.smoothScroll);
        addReset(config, rightColX, btnY + (stride * 5), colW, btnH);
    }

    private void addReset(ZaynrConfig config, int x, int y, int w, int h) {
        Button resetBtn = new ZaynrButton(
            x, y, w, h,
            Component.translatable("zaynr.config.reset_btn"),
            button -> {
                ZaynrConfig.resetVisualDefaults(config);
                ZaynrConfig.save();
                this.screen.rebuildContent();
                this.screen.setFeedbackMessage(Component.translatable("zaynr.hub.mod.reset_feedback").getString(), 0xFFFFFFFF);
            }
        );
        resetBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.mod.reset.tooltip")));
        this.screen.addContent(resetBtn);
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        extractor.text(font, Component.translatable("zaynr.hub.mod.header"), layout.leftX(), layout.contentY() + 2, 0xFFFFFFFF);
    }
}
