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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ZaynrConfigScreen extends Screen {

    public record Layout(
        int boxWidth,
        int boxHeight,
        int boxX,
        int boxY,
        int headerY,
        int subheaderY,
        int tabY,
        int tabH,
        int tabSepY,
        int contentY,
        int colW,
        int col1X,
        int col2X,
        int rowH,
        int cardH,
        int bottomSepY,
        int bottomY,
        int bottomBtnH
    ) {
        public int rowBottom(int rowIndex) {
            return contentY + (rowIndex * rowH) + cardH;
        }
    }

    public static Layout computeLayout(int width, int height) {
        int marginX = width >= 504 ? 12 : 8;
        int marginY = height >= 304 ? 12 : 8;
        int boxWidth = Math.min(480, Math.max(240, width - (marginX * 2)));
        int boxHeight = Math.min(280, Math.max(196, height - (marginY * 2)));
        int boxX = (width - boxWidth) / 2;
        int boxY = (height - boxHeight) / 2;
        int headerY = boxY + 10;
        int subheaderY = boxY + 22;
        int tabY = boxY + 36;
        int tabH = 18;
        int tabSepY = tabY + tabH;
        int bottomSepY = boxY + boxHeight - 34;
        int bottomY = boxY + boxHeight - 28;
        int bottomBtnH = 22;
        int colW = (boxWidth - 28) / 2;
        int col1X = boxX + 10;
        int col2X = col1X + colW + 8;

        int available = bottomSepY - (tabSepY + 1);
        int contentY = tabSepY + 8;
        int cardH = 30;
        int rowGap = 4;
        if (7 + (3 * (cardH + rowGap)) + cardH + 6 > available) {
            int topPad = 5;
            int bottomPad = 5;
            rowGap = available >= 130 ? 4 : (available >= 118 ? 3 : 2);
            int maxGrid = available - topPad - bottomPad;
            cardH = Math.max(22, Math.min(30, (maxGrid - (3 * rowGap)) / 4));
            contentY = tabSepY + 1 + topPad;
        }
        int rowH = cardH + rowGap;

        return new Layout(
            boxWidth, boxHeight, boxX, boxY,
            headerY, subheaderY, tabY, tabH, tabSepY,
            contentY, colW, col1X, col2X, rowH, cardH,
            bottomSepY, bottomY, bottomBtnH
        );
    }

    private final Screen parentScreen;
    private int activeTab = 0;

    public ZaynrConfigScreen(Screen parentScreen) {
        super(Component.translatable("zaynr.config.title"));
        this.parentScreen = parentScreen;
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private static String pillBool(boolean value) {
        return tr(value ? "zaynr.config.pill.on" : "zaynr.config.pill.off");
    }

    @Override
    protected void init() {
        super.init();

        Layout layout = computeLayout(this.width, this.height);
        int boxWidth = layout.boxWidth();
        int boxX = layout.boxX();
        int tabY = layout.tabY();
        int tabH = layout.tabH();
        int tabCount = 5;
        int tabSpacing = 6;
        int tabTotalW = boxWidth - 24;
        int tabW = (tabTotalW - (tabSpacing * (tabCount - 1))) / tabCount;

        this.addRenderableWidget(new ZaynrTabButton(
            boxX + 12, tabY, tabW, tabH,
            Component.translatable("zaynr.config.tab.general"), 0, this.activeTab == 0,
            btn -> {
                this.activeTab = 0;
                this.rebuildWidgets();
            }
        ));

        this.addRenderableWidget(new ZaynrTabButton(
            boxX + 12 + tabW + tabSpacing, tabY, tabW, tabH,
            Component.translatable("zaynr.config.tab.animations"), 1, this.activeTab == 1,
            btn -> {
                this.activeTab = 1;
                this.rebuildWidgets();
            }
        ));

        this.addRenderableWidget(new ZaynrTabButton(
            boxX + 12 + (tabW + tabSpacing) * 2, tabY, tabW, tabH,
            Component.translatable("zaynr.config.tab.transitions"), 2, this.activeTab == 2,
            btn -> {
                this.activeTab = 2;
                this.rebuildWidgets();
            }
        ));

        this.addRenderableWidget(new ZaynrTabButton(
            boxX + 12 + (tabW + tabSpacing) * 3, tabY, tabW, tabH,
            Component.translatable("zaynr.config.tab.speed"), 3, this.activeTab == 3,
            btn -> {
                this.activeTab = 3;
                this.rebuildWidgets();
            }
        ));

        this.addRenderableWidget(new ZaynrTabButton(
            boxX + 12 + (tabW + tabSpacing) * 4, tabY, tabW, tabH,
            Component.translatable("zaynr.config.tab.play"), 4, this.activeTab == 4,
            btn -> {
                this.activeTab = 4;
                this.rebuildWidgets();
            }
        ));

        int contentY = layout.contentY();
        int colW = layout.colW();
        int col1X = layout.col1X();
        int col2X = layout.col2X();
        int rowH = layout.rowH();
        int cardH = layout.cardH();

        ZaynrConfig config = ZaynrConfig.get();

        if (this.activeTab == 0) {
            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY, colW, cardH,
                tr("zaynr.config.menu_style.label"),
                "custom".equalsIgnoreCase(config.menu.mode) ? tr("zaynr.config.menu_style.custom") : tr("zaynr.config.menu_style.vanilla"),
                () -> "custom".equalsIgnoreCase(config.menu.mode),
                () -> "custom".equalsIgnoreCase(config.menu.mode) ? tr("zaynr.config.pill.custom") : tr("zaynr.config.pill.van"),
                btn -> {
                    config.menu.mode = "custom".equalsIgnoreCase(config.menu.mode) ? "vanilla" : "custom";
                    ZaynrConfig.save();
                    btn.updateSubtitle("custom".equalsIgnoreCase(config.menu.mode) ? tr("zaynr.config.menu_style.custom") : tr("zaynr.config.menu_style.vanilla"));
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY, colW, cardH,
                tr("zaynr.config.disclaimer.label"),
                tr("zaynr.config.disclaimer.sub"),
                () -> config.menu.showAlphaDisclaimer,
                () -> pillBool(config.menu.showAlphaDisclaimer),
                btn -> {
                    config.menu.showAlphaDisclaimer = !config.menu.showAlphaDisclaimer;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY + rowH, colW, cardH,
                tr("zaynr.config.motion.label"),
                tr("zaynr.config.motion.sub"),
                () -> config.menu.reduceMotion,
                () -> pillBool(config.menu.reduceMotion),
                btn -> {
                    config.menu.reduceMotion = !config.menu.reduceMotion;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + rowH, colW, cardH,
                tr("zaynr.config.compat.label"),
                tr("zaynr.config.compat.sub"),
                () -> config.animations.respectExternalMods,
                () -> pillBool(config.animations.respectExternalMods),
                btn -> {
                    config.animations.respectExternalMods = !config.animations.respectExternalMods;
                    ZaynrConfig.save();
                }
            ));

            // Direct server address, edited in place (replaces the old server edit screen).
            Component serverLabel = Component.translatable("zaynr.config.server.label");
            int labelW = Math.min(colW / 2, this.font.width(serverLabel) + 6);
            this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(
                col1X + 2, contentY + (rowH * 2) + 6, labelW - 2, 9, serverLabel, this.font));
            net.minecraft.client.gui.components.EditBox serverBox = new net.minecraft.client.gui.components.EditBox(
                this.font, col1X + labelW, contentY + (rowH * 2), colW - labelW, 20, serverLabel);
            serverBox.setMaxLength(128);
            serverBox.setHint(Component.translatable("zaynr.server.address_hint"));
            serverBox.setTooltip(Tooltip.create(Component.translatable("zaynr.server.address")));
            serverBox.setValue(config.menu.serverAddress != null ? config.menu.serverAddress : "");
            serverBox.setResponder(value -> {
                String address = value.trim();
                config.menu.serverAddress = address;
                config.menu.serverName = address;
                ZaynrConfig.save();
            });
            this.addRenderableWidget(serverBox);
            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + (rowH * 2), colW, cardH,
                tr("zaynr.config.menu_enabled.label"),
                tr("zaynr.config.menu_enabled.sub"),
                () -> config.menu.enabled,
                () -> pillBool(config.menu.enabled),
                btn -> {
                    config.menu.enabled = !config.menu.enabled;
                    ZaynrConfig.save();
                }
            ));

            // Prefix the mod writes before its own chat lines, edited in place like the server address.
            Component prefixLabel = Component.translatable("zaynr.config.prefix.label");
            int prefixLabelW = Math.min(colW / 2, this.font.width(prefixLabel) + 6);
            this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(
                col2X + 2, contentY + (rowH * 3) + 6, prefixLabelW - 2, 9, prefixLabel, this.font));
            net.minecraft.client.gui.components.EditBox prefixBox = new net.minecraft.client.gui.components.EditBox(
                this.font, col2X + prefixLabelW, contentY + (rowH * 3), colW - prefixLabelW, 20, prefixLabel);
            prefixBox.setMaxLength(16);
            prefixBox.setHint(Component.translatable("zaynr.menu.item_header", ZaynrConfig.DEFAULT_CHAT_PREFIX));
            prefixBox.setTooltip(Tooltip.create(Component.translatable("zaynr.config.prefix.sub")));
            prefixBox.setValue(config.menu.chatPrefix != null ? config.menu.chatPrefix : "");
            prefixBox.setResponder(value -> {
                config.menu.chatPrefix = value.trim();
                ZaynrConfig.save();
            });
            this.addRenderableWidget(prefixBox);
            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY + (rowH * 3), colW, cardH,
                tr("zaynr.config.splash.label"),
                tr("zaynr.config.splash.sub"),
                () -> config.menu.customSplash,
                () -> pillBool(config.menu.customSplash),
                btn -> {
                    config.menu.customSplash = !config.menu.customSplash;
                    ZaynrConfig.save();
                }
            ));
        } else if (this.activeTab == 1) {
            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY + (rowH * 2), colW, cardH,
                tr("zaynr.config.anim_master.label"),
                tr("zaynr.config.anim_master.sub"),
                () -> config.animations.enabled,
                () -> pillBool(config.animations.enabled),
                btn -> {
                    config.animations.enabled = !config.animations.enabled;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + (rowH * 2), colW, cardH,
                tr("zaynr.config.containers.label"),
                tr("zaynr.config.containers.sub"),
                () -> true,
                () -> ">",
                btn -> this.minecraft.gui.setScreen(new ContainerLabelsScreen(this))
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY, colW, cardH,
                tr("zaynr.config.swapping.label"),
                tr("zaynr.config.swapping.sub"),
                () -> config.animations.smoothSwapping,
                () -> pillBool(config.animations.smoothSwapping),
                btn -> {
                    config.animations.smoothSwapping = !config.animations.smoothSwapping;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY, colW, cardH,
                tr("zaynr.config.glow.label"),
                tr("zaynr.config.glow.sub"),
                () -> config.animations.containerGlow,
                () -> config.animations.containerGlow ? "#" + config.animations.containerGlowColor : pillBool(false),
                btn -> {
                    // Off, then each colour, then off again.
                    var presets = dev.zellys.zaynr.anim.SlotGlow.PRESETS;
                    int next = config.animations.containerGlow ? presets.indexOf(config.animations.containerGlowColor) + 1 : 0;
                    config.animations.containerGlow = next < presets.size();
                    if (config.animations.containerGlow) {
                        config.animations.containerGlowColor = presets.get(next);
                    }
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY + rowH, colW, cardH,
                tr("zaynr.config.dialogs.label"),
                tr("zaynr.config.dialogs.sub"),
                () -> config.animations.darkDialogs,
                () -> pillBool(config.animations.darkDialogs),
                btn -> {
                    config.animations.darkDialogs = !config.animations.darkDialogs;
                    ZaynrConfig.save();
                }
            ));
            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + rowH, colW, cardH,
                tr("zaynr.config.labels.label"),
                tr("zaynr.config.labels.sub"),
                () -> config.animations.containerLabelBackdrop,
                () -> pillBool(config.animations.containerLabelBackdrop),
                btn -> {
                    config.animations.containerLabelBackdrop = !config.animations.containerLabelBackdrop;
                    ZaynrConfig.save();
                }
            ));
        } else if (this.activeTab == 4) {
            this.addRenderableWidget(playCard(col1X, contentY, colW, cardH, "zaynr.config.play_direct",
                () -> config.menu.playDirect, v -> config.menu.playDirect = v));
            this.addRenderableWidget(playCard(col2X, contentY, colW, cardH, "zaynr.config.play_list",
                () -> config.menu.playServerList, v -> config.menu.playServerList = v));
            this.addRenderableWidget(playCard(col1X, contentY + rowH, colW, cardH, "zaynr.config.play_single",
                () -> config.menu.playSingleplayer, v -> config.menu.playSingleplayer = v));
            this.addSizeCard(col2X, contentY + rowH, colW, cardH, "zaynr.config.menu_width",
                () -> (float) ZaynrConfig.menuWidth(), v -> config.menu.menuWidth = Math.round(v), 380f, 420f, 460f, 520f, 580f);
            this.addSizeCard(col1X, contentY + (rowH * 2), colW, cardH, "zaynr.config.menu_height",
                () -> (float) ZaynrConfig.menuHeight(), v -> config.menu.menuHeight = Math.round(v), 240f, 280f, 320f, 380f, 440f);
        } else if (this.activeTab == 3) {
            this.addCycleCard(col1X, contentY, colW, cardH,
                tr("zaynr.config.speed.displacement.label"), tr("zaynr.config.speed.displacement.sub"),
                () -> config.animations.screenDisplacement, v -> config.animations.screenDisplacement = v, "", 0f, 5f, 10f, 15f, 20f);
            this.addCycleCard(col2X, contentY, colW, cardH,
                tr("zaynr.config.speed.screen_dur.label"), tr("zaynr.config.speed.ms.sub"),
                () -> (float) config.animations.screenDurationMs, v -> config.animations.screenDurationMs = Math.round(v), "ms", 120f, 220f, 320f, 450f);
            this.addCycleCard(col1X, contentY + rowH, colW, cardH,
                tr("zaynr.config.speed.hotbar.label"), tr("zaynr.config.speed.hotbar.sub"),
                () -> config.animations.hotbarSpeed, v -> config.animations.hotbarSpeed = v, "", 12f, 24f, 36f, 48f);
            this.addCycleCard(col2X, contentY + rowH, colW, cardH,
                tr("zaynr.config.speed.chat.label"), tr("zaynr.config.speed.ms.sub"),
                () -> (float) config.animations.chatFadeDurationMs, v -> config.animations.chatFadeDurationMs = Math.round(v), "ms", 90f, 180f, 300f, 450f);
            this.addCycleCard(col1X, contentY + (rowH * 2), colW, cardH,
                tr("zaynr.config.speed.scroll.label"), tr("zaynr.config.speed.scroll.sub"),
                () -> config.animations.scrollSpeed, v -> config.animations.scrollSpeed = v, "", 8f, 16f, 24f, 32f);
            this.addCycleCard(col2X, contentY + (rowH * 2), colW, cardH,
                tr("zaynr.config.speed.hand.label"), tr("zaynr.config.speed.hand.sub"),
                () -> config.animations.swappingSpeed, v -> config.animations.swappingSpeed = v, "", 9f, 13.5f, 18f, 22.5f);
            this.addCycleCard(col1X, contentY + (rowH * 3), colW, cardH,
                tr("zaynr.config.console.label"), tr("zaynr.config.console.sub"),
                () -> (float) config.menu.consoleMaxLines, v -> config.menu.consoleMaxLines = Math.round(v), "", 1f, 2f, 3f, 5f, 8f);
            String[] prefixColors = {"B79CFF", "55FF55", "55FFFF", "FFAA00", "FF5555", "FFFFFF"};
            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + (rowH * 3), colW, cardH,
                tr("zaynr.config.prefix_color.label"),
                tr("zaynr.config.prefix_color.sub"),
                () -> true,
                () -> "#" + (config.menu.chatPrefixColor == null ? "B79CFF" : config.menu.chatPrefixColor.toUpperCase(java.util.Locale.ROOT)),
                btn -> {
                    int index = -1;
                    for (int i = 0; i < prefixColors.length; i++) {
                        if (prefixColors[i].equalsIgnoreCase(config.menu.chatPrefixColor)) {
                            index = i;
                        }
                    }
                    config.menu.chatPrefixColor = prefixColors[(index + 1) % prefixColors.length];
                    ZaynrConfig.save();
                }
            ));
        } else {
            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY, colW, cardH,
                tr("zaynr.config.screen_anim.label"),
                tr("zaynr.config.screen_anim.sub"),
                () -> config.animations.smoothScreen,
                () -> pillBool(config.animations.smoothScreen),
                btn -> {
                    config.animations.smoothScreen = !config.animations.smoothScreen;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY, colW, cardH,
                tr("zaynr.config.hotbar_anim.label"),
                tr("zaynr.config.hotbar_anim.sub"),
                () -> config.animations.smoothHotbar,
                () -> pillBool(config.animations.smoothHotbar),
                btn -> {
                    config.animations.smoothHotbar = !config.animations.smoothHotbar;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col1X, contentY + rowH, colW, cardH,
                tr("zaynr.config.chat_anim.label"),
                tr("zaynr.config.chat_anim.sub"),
                () -> config.animations.smoothChat,
                () -> pillBool(config.animations.smoothChat),
                btn -> {
                    config.animations.smoothChat = !config.animations.smoothChat;
                    ZaynrConfig.save();
                }
            ));

            this.addRenderableWidget(new ZaynrToggleCard(
                col2X, contentY + rowH, colW, cardH,
                tr("zaynr.config.scroll_anim.label"),
                tr("zaynr.config.scroll_anim.sub"),
                () -> config.animations.smoothScroll,
                () -> pillBool(config.animations.smoothScroll),
                btn -> {
                    config.animations.smoothScroll = !config.animations.smoothScroll;
                    ZaynrConfig.save();
                }
            ));
        }

        int bottomY = layout.bottomY();
        int btnW = layout.colW();

        ZaynrActionButton resetBtn = new ZaynrActionButton(
            col1X, bottomY, btnW, layout.bottomBtnH(),
            Component.translatable("zaynr.config.reset_btn"),
            0xFF2C3240, 0xFF8A92A0,
            btn -> this.minecraft.gui.setScreen(new net.minecraft.client.gui.screens.ConfirmScreen(yes -> {
                if (yes) {
                    ZaynrConfig.resetVisualDefaults(ZaynrConfig.get());
                    ZaynrConfig.save();
                }
                this.minecraft.gui.setScreen(this);
                this.rebuildWidgets();
            }, Component.translatable("zaynr.config.reset_btn"), Component.translatable("zaynr.config.reset_confirm")))
        );
        resetBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.config.reset_tooltip")));
        this.addRenderableWidget(resetBtn);

        ZaynrActionButton saveBtn = new ZaynrActionButton(
            col2X, bottomY, btnW, layout.bottomBtnH(),
            Component.translatable("zaynr.config.save_btn"),
            0xFF3D4452, 0xFFFFFFFF,
            btn -> {
                ZaynrConfig.save();
                this.onClose();
            }
        );
        saveBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.config.save_tooltip")));
        this.addRenderableWidget(saveBtn);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fill(0, 0, this.width, this.height, 0xD004070D);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Layout layout = computeLayout(this.width, this.height);
        int boxWidth = layout.boxWidth();
        int boxHeight = layout.boxHeight();
        int boxX = layout.boxX();
        int boxY = layout.boxY();

        DialogThemeRenderer.window(extractor, boxX, boxY, boxWidth, boxHeight, layout.subheaderY() + 10);

        Font font = this.font;
        extractor.centeredText(font, Component.translatable("zaynr.config.header"), this.width / 2, layout.headerY(), 0xFFFFFFFF);
        extractor.centeredText(font, Component.translatable("zaynr.config.subheader"), this.width / 2, layout.subheaderY(), 0xFFA4ACB9);

        extractor.fill(boxX + 12, layout.tabSepY(), boxX + boxWidth - 12, layout.tabSepY() + 1, 0xFF3D4452);

        extractor.fill(boxX + 12, layout.bottomSepY(), boxX + boxWidth - 12, layout.bottomSepY() + 1, 0xFF3D4452);

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ZaynrConfig.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parentScreen);
        }
    }

    private static final class ZaynrTabButton extends Button {
        private final boolean isSelected;

        public ZaynrTabButton(int x, int y, int width, int height, Component title, int index, boolean isSelected, Button.OnPress onPress) {
            super(x, y, width, height, title, onPress, DEFAULT_NARRATION);
            this.isSelected = isSelected;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();
            Font font = Minecraft.getInstance().font;

            DialogThemeRenderer.slab(extractor, this.getX() + 1, this.getY(), this.width - 2, this.height, this.isSelected || hovered);

            int textColor;
            if (this.isSelected) {
                textColor = 0xFFFFFFFF;
            } else if (hovered) {
                textColor = 0xFFD8DDE6;
            } else {
                textColor = 0xFF8A92A0;
            }

            int textY = this.getY() + (this.height - 8) / 2;
            extractor.centeredText(font, this.getMessage(), this.getX() + this.width / 2, textY, textColor);

            if (this.isSelected) {
                int lineY = this.getY() + this.height - 1;
                extractor.fill(this.getX() + 6, lineY, this.getX() + this.width - 6, lineY + 1, 0xFFFFFFFF);
            } else if (hovered) {
                int lineY = this.getY() + this.height - 1;
                extractor.fill(this.getX() + 12, lineY, this.getX() + this.width - 12, lineY + 1, 0xFF8A92A0);
            }
        }
    }

    /** On/off card for one entry of the Play menu, with its explanation as tooltip. */
    private ZaynrToggleCard playCard(int x, int y, int w, int h, String keyBase,
                                           BooleanSupplier getter, Consumer<Boolean> setter) {
        ZaynrToggleCard card = new ZaynrToggleCard(x, y, w, h,
            tr(keyBase + ".label"), tr(keyBase + ".sub"),
            getter, () -> pillBool(getter.getAsBoolean()),
            btn -> {
                setter.accept(!getter.getAsBoolean());
                ZaynrConfig.save();
            });
        card.setTooltip(Tooltip.create(Component.translatable(keyBase + ".tip")));
        return card;
    }

    /** A pixel size that cycles through {@code values} and has a tooltip with its unit and what it changes. */
    private void addSizeCard(int x, int y, int w, int h, String keyBase, Supplier<Float> getter, Consumer<Float> setter, float... values) {
        ZaynrToggleCard card = new ZaynrToggleCard(x, y, w, h,
            tr(keyBase + ".label"), tr(keyBase + ".sub"),
            () -> true,
            () -> Math.round(getter.get()) + " px",
            btn -> {
                float current = getter.get();
                float next = values[0];
                for (float value : values) {
                    if (value > current) {
                        next = value;
                        break;
                    }
                }
                setter.accept(next);
                ZaynrConfig.save();
            });
        card.setTooltip(Tooltip.create(Component.translatable(keyBase + ".tip")));
        this.addRenderableWidget(card);
    }

    private void addCycleCard(int x, int y, int w, int h, String label, String subtitle,
                              Supplier<Float> getter, Consumer<Float> setter, String unit, float... values) {
        this.addRenderableWidget(new ZaynrToggleCard(
            x, y, w, h, label, subtitle,
            () -> true,
            () -> {
                float v = getter.get();
                String s = v == Math.rint(v) ? Integer.toString(Math.round(v)) : Float.toString(v);
                return unit.isEmpty() ? s : s + unit;
            },
            btn -> {
                float current = getter.get();
                int idx = 0;
                for (int i = 0; i < values.length; i++) {
                    if (values[i] > current) {
                        idx = i;
                        break;
                    }
                    idx = 0;
                }
                setter.accept(values[idx]);
                ZaynrConfig.save();
            }
        ));
    }

    private static final class ZaynrToggleCard extends Button {
        private final String label;
        private String subtitle;
        private final BooleanSupplier stateSupplier;
        private final Supplier<String> pillTextSupplier;
        private final Consumer<ZaynrToggleCard> toggleAction;

        public ZaynrToggleCard(
            int x, int y, int width, int height,
            String label, String subtitle,
            BooleanSupplier stateSupplier,
            Supplier<String> pillTextSupplier,
            Consumer<ZaynrToggleCard> toggleAction
        ) {
            super(x, y, width, height, Component.empty(), btn -> {}, DEFAULT_NARRATION);
            this.label = label;
            this.subtitle = subtitle;
            this.stateSupplier = stateSupplier;
            this.pillTextSupplier = pillTextSupplier;
            this.toggleAction = toggleAction;
            // Every setting explains itself on hover; cards with a longer explanation replace this tooltip.
            this.setTooltip(Tooltip.create(Component.translatable("zaynr.menu.item_header", label + ": " + subtitle)));
        }

        public void updateSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        @Override
        public void onPress(net.minecraft.client.input.InputWithModifiers input) {
            if (this.toggleAction != null) {
                this.toggleAction.accept(this);
            }
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();
            boolean active = this.stateSupplier.getAsBoolean();
            Font font = Minecraft.getInstance().font;

            DialogThemeRenderer.slab(extractor, this.getX(), this.getY(), this.width, this.height, hovered);

            int accentColor = active ? 0xFF8FE08F : 0xFF5A6270;
            extractor.fill(this.getX() + 1, this.getY() + 1, this.getX() + 3, this.getY() + this.height - 1, accentColor);

            String pillText = this.pillTextSupplier.get();
            int pillW = Math.max(36, font.width(pillText) + 10);
            int pillH = 16;
            int pillX = this.getX() + this.width - pillW - 6;
            int pillY = this.getY() + (this.height - pillH) / 2;

            int maxTextW = pillX - this.getX() - 10;
            String titleText = font.plainSubstrByWidth(this.label, maxTextW);
            String subText = font.plainSubstrByWidth(this.subtitle, maxTextW);

            int titleColor = hovered ? 0xFFFFFFFF : 0xFFD8DDE6;
            int titleY = this.getY() + (this.height >= 30 ? 5 : 4);
            int subY = titleY + (this.height >= 26 ? 11 : 10);
            extractor.text(font, titleText, this.getX() + 7, titleY, titleColor, false);
            extractor.text(font, subText, this.getX() + 7, subY, 0xFFA4ACB9, false);

            int pillBg = active ? 0xFF1E3524 : 0xFF12141A;
            int pillBorder = active ? 0xFF8FE08F : 0xFF5A6270;
            int pillTextColor = active ? 0xFFB7F5B7 : 0xFFA4ACB9;

            extractor.fill(pillX, pillY, pillX + pillW, pillY + pillH, pillBg);
            extractor.outline(pillX, pillY, pillW, pillH, pillBorder);

            int pillTextY = pillY + (pillH - 8) / 2;
            extractor.centeredText(font, pillText, pillX + pillW / 2, pillTextY, pillTextColor);
        }
    }

    private static final class ZaynrActionButton extends Button {
        public ZaynrActionButton(
            int x, int y, int width, int height,
            Component text,
            int baseBorder, int hoverBorder,
            Button.OnPress onPress
        ) {
            super(x, y, width, height, text, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();
            Font font = Minecraft.getInstance().font;

            DialogThemeRenderer.slab(extractor, this.getX(), this.getY(), this.width, this.height, hovered);

            int textColor = hovered ? 0xFFFFFFFF : 0xFFD8DDE6;
            int textY = this.getY() + (this.height - 8) / 2;
            extractor.centeredText(font, this.getMessage(), this.getX() + this.width / 2, textY, textColor);
        }
    }
}
