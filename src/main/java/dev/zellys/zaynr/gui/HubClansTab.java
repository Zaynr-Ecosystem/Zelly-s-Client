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

import dev.zellys.zaynr.ui.model.HubDataModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** The Clans tab: create or list clans, or chat, roster, profile and leave (or disband) once in one. */
final class HubClansTab {

    private static final int NAME_MAX_LENGTH = 24;
    private static final int CHAT_MAX_LENGTH = 160;

    private final ZaynrInGameMenuScreen screen;
    private String nameDraft = "";
    private String chatDraft = "";
    private boolean pendingLeave = false;
    private EditBox nameInput;
    private EditBox chatInput;

    HubClansTab(ZaynrInGameMenuScreen screen) {
        this.screen = screen;
    }

    void resetPending() {
        this.pendingLeave = false;
    }

    void clearInputs() {
        this.nameInput = null;
        this.chatInput = null;
    }

    /** Enter in a focused field submits it; returns whether one of this tab's fields did. */
    boolean submitFocused() {
        if (this.nameInput != null && this.nameInput.isFocused()) {
            submitCreate();
            return true;
        }
        if (this.chatInput != null && this.chatInput.isFocused()) {
            submitChat();
            return true;
        }
        return false;
    }

    private void submitCreate() {
        String name = HubCommands.sanitizeToken(this.nameDraft);
        if (!name.isEmpty()) {
            this.screen.executeServerCommand(HubCommands.clanCreateCommand(name));
            this.screen.refreshHubSoon();
        } else {
            this.screen.executeServerCommand("zn clans menu");
        }
    }

    private void submitChat() {
        String message = HubCommands.sanitizeMessage(this.chatDraft);
        if (!message.isEmpty()) {
            this.screen.executeServerCommand(HubCommands.clanChatCommand(message));
            this.chatDraft = "";
            if (this.chatInput != null) {
                this.chatInput.setValue("");
            }
        } else {
            this.screen.executeServerCommand("zn clans menu");
        }
    }

    private EditBox field(int x, int y, int w, int h, int maxLength, String hintKey, String draft, Consumer<String> onChange) {
        EditBox box = new EditBox(this.screen.font(), x, y, w, h, Component.translatable(hintKey));
        box.setMaxLength(maxLength);
        box.setHint(Component.translatable(hintKey));
        box.setValue(draft != null ? draft : "");
        box.setResponder(onChange);
        this.screen.addContent(box);
        return box;
    }

    private Button clanButton(boolean clansEnabled, int x, int y, int w, int h, String label, Button.OnPress press) {
        Button btn = new ZaynrButton(x, y, w, h, Component.translatable(label), press);
        if (!clansEnabled) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.module_disabled", "clans")));
        }
        this.screen.addContent(btn);
        return btn;
    }

    void build(HubLayout layout) {
        int leftX = layout.leftX();
        int rightColX = layout.rightColX();
        int colW = layout.colW();
        int btnY = layout.clanBtnY();
        int btnH = layout.clanBtnH();
        int stride = layout.clanRowStride();
        HubDataModel data = this.screen.hubData();
        boolean clansEnabled = data == null || data.isModuleEnabled("clans");
        boolean hasClan = data != null && data.clan != null && data.clan.hasClan;

        if (!hasClan) {
            this.nameInput = field(leftX, btnY, colW, btnH, NAME_MAX_LENGTH, "zaynr.hub.clan.create_input_hint",
                this.nameDraft, val -> this.nameDraft = val);
            clanButton(clansEnabled, rightColX, btnY, colW, btnH, "zaynr.hub.btn.clan_create", b -> submitCreate());
            HubEntries.addAction(this.screen, leftX, btnY + stride, colW, btnH, "zaynr.hub.btn.clan_list", "zn clans list", "clans");
            HubEntries.addAction(this.screen, rightColX, btnY + stride, colW, btnH, "zaynr.hub.btn.clan_menu", "zn clans menu", "clans");
            return;
        }
        this.chatInput = field(leftX, btnY, layout.clanChatInputW(), btnH, CHAT_MAX_LENGTH, "zaynr.hub.clan.chat_input_hint",
            this.chatDraft, val -> this.chatDraft = val);
        clanButton(clansEnabled, layout.clanChatSendX(), btnY, layout.clanChatSendW(), btnH, "zaynr.hub.btn.clan_chat_send",
            b -> submitChat());

        HubEntries.addAction(this.screen, leftX, btnY + stride, colW, btnH, "zaynr.hub.btn.clan_home", "zn clans home", "clans");
        HubEntries.addAction(this.screen, rightColX, btnY + stride, colW, btnH, "zaynr.hub.btn.clan_roster", "zn clans roster", "clans");
        HubEntries.addAction(this.screen, leftX, btnY + (stride * 2), colW, btnH, "zaynr.hub.btn.clan_profile", "zn clans profile", "clans");
        HubEntries.addAction(this.screen, rightColX, btnY + (stride * 2), colW, btnH, "zaynr.hub.btn.clan_list", "zn clans list", "clans");
        HubEntries.addAction(this.screen, leftX, btnY + (stride * 3), colW, btnH, "zaynr.hub.btn.clan_menu", "zn clans menu", "clans");
        addLeave(data.clan.owner, clansEnabled, rightColX, btnY + (stride * 3), colW, btnH);
    }

    /** The owner cannot leave their clan, so the same button disbands it; both ask to be pressed twice. */
    private void addLeave(boolean owner, boolean clansEnabled, int x, int y, int w, int h) {
        String leaveKey = owner ? "zaynr.hub.btn.clan_disband" : "zaynr.hub.btn.clan_leave";
        Button leaveBtn = new ZaynrButton(
            x, y, w, h,
            Component.translatable(this.pendingLeave ? leaveKey + "_confirm" : leaveKey),
            b -> {
                if (this.pendingLeave) {
                    this.pendingLeave = false;
                    this.screen.executeServerCommand(owner ? "zn clans disband" : "zn clans leave");
                    this.screen.refreshHubSoon();
                } else {
                    this.pendingLeave = true;
                    this.screen.rebuildContent();
                }
            }
        );
        if (!clansEnabled) {
            leaveBtn.active = false;
            leaveBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.module_disabled", "clans")));
        } else {
            leaveBtn.setTooltip(Tooltip.create(Component.translatable(
                leaveKey + (this.pendingLeave ? "_confirm_tooltip" : "_tooltip"))));
        }
        this.screen.addContent(leaveBtn);
    }

    void draw(GuiGraphicsExtractor extractor, Font font, HubLayout layout) {
        int leftX = layout.leftX();
        extractor.fill(leftX, layout.cardY(), leftX + layout.innerWidth(), layout.cardY() + layout.cardH(), 0xFF13161F);
        extractor.outline(leftX, layout.cardY(), layout.innerWidth(), layout.cardH(), 0xFF2C3240);

        HubDataModel data = this.screen.hubData();
        if (data != null && data.clan != null && data.clan.hasClan) {
            extractor.text(font, Component.translatable("zaynr.hub.clan.info", data.clan.name, data.clan.tag), leftX + 8, layout.cardY() + 4, 0xFFFFFFFF);
            extractor.text(font, Component.translatable("zaynr.hub.clan.stats", data.clan.role, Integer.toString(data.clan.membersCount)), leftX + 8, layout.cardY() + 14, 0xFFA4ACB9);
        } else {
            extractor.text(font, Component.translatable("zaynr.hub.clan.none"), leftX + 8, layout.cardY() + (layout.cardH() - 8) / 2, 0xFFA4ACB9);
        }
    }
}
