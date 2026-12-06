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

import dev.zellys.zaynr.ui.ZaynrUiManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public final class ZaynrAuthScreen extends Screen {

    private boolean registered;
    private EditBox passwordField;
    private EditBox confirmField;
    private Button submitButton;
    private String errorMessage = "";

    public ZaynrAuthScreen(boolean registered) {
        this(registered, "");
    }

    public ZaynrAuthScreen(boolean registered, String errorMessage) {
        super(Component.translatable(registered ? "zaynr.auth.login.title" : "zaynr.auth.register.title"));
        this.registered = registered;
        this.errorMessage = errorMessage != null ? errorMessage : "";
    }

    public boolean isRegistered() {
        return registered;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static String maskPasswordForDisplay(String segment) {
        if (segment == null || segment.isEmpty()) {
            return "";
        }
        return "*".repeat(segment.length());
    }

    public void setError(String error) {
        this.errorMessage = error != null ? error : "";
    }

    public void updateStatus(boolean registered, String error) {
        boolean modeChanged = this.registered != registered;
        this.registered = registered;
        this.errorMessage = error != null ? error : "";
        if (modeChanged && this.minecraft != null) {
            this.rebuildWidgets();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        super.init();

        int boxWidth = 300;
        int boxHeight = registered ? 184 : 200;
        int boxX = (this.width - boxWidth) / 2;
        int boxY = (this.height - boxHeight) / 2;

        int fieldWidth = 240;
        int fieldX = (this.width - fieldWidth) / 2;
        int passY = boxY + 48;

        this.passwordField = new EditBox(this.font, fieldX, passY, fieldWidth, 20, Component.translatable("zaynr.auth.password"));
        this.passwordField.setMaxLength(64);
        this.passwordField.addFormatter((segment, offset) -> FormattedCharSequence.forward(maskPasswordForDisplay(segment), Style.EMPTY));
        this.addRenderableWidget(this.passwordField);

        if (!registered) {
            int confirmY = boxY + 92;
            this.confirmField = new EditBox(this.font, fieldX, confirmY, fieldWidth, 20, Component.translatable("zaynr.auth.confirm"));
            this.confirmField.setMaxLength(64);
            this.confirmField.addFormatter((segment, offset) -> FormattedCharSequence.forward(maskPasswordForDisplay(segment), Style.EMPTY));
            this.addRenderableWidget(this.confirmField);
        } else {
            this.confirmField = null;
        }

        int btnWidth = 140;
        int btnX = (this.width - btnWidth) / 2;
        int btnY = registered ? boxY + boxHeight - 62 : boxY + boxHeight - 32;

        Component btnText = Component.translatable(registered ? "zaynr.auth.submit_login" : "zaynr.auth.submit_register");
        this.submitButton = Button.builder(btnText, button -> submit())
                .bounds(btnX, btnY, btnWidth, 20)
                .build();
        this.addRenderableWidget(this.submitButton);
        if (registered) {
            this.addRenderableWidget(Button.builder(Component.translatable("zaynr.auth.cannot_signin"),
                            button -> ZaynrUiManager.sendAuthSubmit("recover", "-"))
                    .bounds(btnX, boxY + boxHeight - 34, btnWidth, 20)
                    .build());
        }

        this.setInitialFocus(this.passwordField);
    }

    private void submit() {
        if (passwordField == null) {
            return;
        }
        String password = passwordField.getValue().trim();
        if (password.isEmpty()) {
            this.errorMessage = Component.translatable("zaynr.auth.error_empty").getString();
            return;
        }
        if (!registered) {
            String confirm = confirmField != null ? confirmField.getValue().trim() : "";
            if (!password.equals(confirm)) {
                this.errorMessage = Component.translatable("zaynr.auth.error_mismatch").getString();
                return;
            }
            this.errorMessage = "";
            ZaynrUiManager.sendAuthSubmit("register", password);
        } else {
            this.errorMessage = "";
            ZaynrUiManager.sendAuthSubmit("login", password);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 257 || event.key() == 335) {
            submit();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fillGradient(0, 0, this.width, this.height, 0xD0020814, 0xE0020814);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int boxWidth = 300;
        int boxHeight = registered ? 184 : 200;
        int boxX = (this.width - boxWidth) / 2;
        int boxY = (this.height - boxHeight) / 2;

        DialogThemeRenderer.window(extractor, boxX, boxY, boxWidth, boxHeight, boxY + 35);

        Font f = this.font;
        Component titleComp = Component.translatable(registered ? "zaynr.auth.login.title" : "zaynr.auth.register.title");
        extractor.centeredText(f, titleComp, this.width / 2, boxY + 12, 0xFFFFFFFF);

        Component subComp = Component.translatable(registered ? "zaynr.auth.login.subtitle" : "zaynr.auth.register.subtitle");
        extractor.centeredText(f, subComp, this.width / 2, boxY + 24, 0xFFA4ACB9);

        int fieldWidth = 240;
        int fieldX = (this.width - fieldWidth) / 2;
        extractor.text(f, Component.translatable("zaynr.auth.password"), fieldX, boxY + 38, 0xFFCBD5E1);

        if (!registered) {
            extractor.text(f, Component.translatable("zaynr.auth.confirm"), fieldX, boxY + 82, 0xFFCBD5E1);
        }

        if (errorMessage != null && !errorMessage.isEmpty()) {
            extractor.centeredText(f, Component.translatable("zaynr.auth.error_text", errorMessage), this.width / 2, registered ? boxY + 84 : boxY + boxHeight - 44, 0xFFEF4444);
        }

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }
}
