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
import dev.zellys.zaynr.keybind.ZaynrKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ZaynrTitleScreen extends Screen {

    private static final Identifier LOGO_TEXTURE = Identifier.fromNamespaceAndPath("zaynr", "textures/gui/title/logo.png");
    private static final Identifier BUTTON_JUGAR_TEXTURE = Identifier.fromNamespaceAndPath("zaynr", "textures/gui/title/button_jugar.png");
    private static final Identifier BUTTON_OPCIONES_TEXTURE = Identifier.fromNamespaceAndPath("zaynr", "textures/gui/title/button_opciones.png");
    private static final Identifier BUTTON_SALIR_TEXTURE = Identifier.fromNamespaceAndPath("zaynr", "textures/gui/title/button_salir.png");

    private static final Identifier SPRITE_ACCESSIBILITY = Identifier.withDefaultNamespace("icon/accessibility");
    private static final Identifier SPRITE_LANGUAGE = Identifier.withDefaultNamespace("icon/language");

    private long openTimeMs = -1L;

    public ZaynrTitleScreen() {
        super(Component.translatable("zaynr.menu.subtitle"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    protected void init() {
        super.init();

        if (this.openTimeMs < 0L) {
            this.openTimeMs = System.currentTimeMillis();
        }

        int primaryW = 150;
        int primaryH = 36;
        int primaryX = Math.max(36, this.width / 5 - primaryW / 2);
        int primaryY = this.height / 2 - primaryH / 2;

        this.addRenderableWidget(new ZaynrImageButton(
            primaryX, primaryY, primaryW, primaryH,
            BUTTON_JUGAR_TEXTURE,
            0.018f, 0.795f, 0.080f, 0.900f,
            0xFFF0D59A,
            Component.translatable("zaynr.menu.play"),
            button -> openPlay()
        ));

        int opcionesW = 134;
        int opcionesH = 24;
        int secondaryX = this.width - Math.max(40, this.width / 5) - opcionesW / 2;
        int opcionesY = this.height / 2 - 24;

        this.addRenderableWidget(new ZaynrImageButton(
            secondaryX, opcionesY, opcionesW, opcionesH,
            BUTTON_OPCIONES_TEXTURE,
            0.020f, 0.860f, 0.000f, 0.900f,
            0xFF8FD3FF,
            Component.translatable("zaynr.menu.options"),
            button -> this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options))
        ));

        int salirW = 88;
        int salirH = 24;
        int salirX = secondaryX + (opcionesW - salirW) / 2;
        int salirY = this.height / 2 + 16;

        this.addRenderableWidget(new ZaynrImageButton(
            salirX, salirY, salirW, salirH,
            BUTTON_SALIR_TEXTURE,
            0.018f, 0.732f, 0.040f, 0.900f,
            0xFFF0D59A,
            Component.translatable("zaynr.menu.quit"),
            button -> this.minecraft.stop()
        ));

        int iconSize = 20;
        int iconY = this.height - 28;
        int iconSpacing = 24;
        int iconStartX = this.width - (iconSpacing * 2) - 20;

        ZaynrIconButton a11yBtn = new ZaynrIconButton(
            iconStartX, iconY, iconSize,
            SPRITE_ACCESSIBILITY, null,
            button -> this.minecraft.gui.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options))
        );
        a11yBtn.setTooltip(Tooltip.create(Component.translatable("options.accessibility.tooltip")));
        this.addRenderableWidget(a11yBtn);

        ZaynrIconButton langBtn = new ZaynrIconButton(
            iconStartX + iconSpacing, iconY, iconSize,
            SPRITE_LANGUAGE, null,
            button -> this.minecraft.gui.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))
        );
        langBtn.setTooltip(Tooltip.create(Component.translatable("options.language.tooltip")));
        this.addRenderableWidget(langBtn);

        int vanillaBtnW = 110;
        int vanillaBtnH = 20;
        int vanillaBtnX = (this.width - vanillaBtnW) / 2;
        int vanillaBtnY = this.height - 26;

        this.addRenderableWidget(Button.builder(
            Component.translatable("zaynr.menu.settings_btn"),
            button -> this.minecraft.gui.setScreen(new ZaynrConfigScreen(this))
        ).bounds(vanillaBtnX - vanillaBtnW - 8, vanillaBtnY, vanillaBtnW, vanillaBtnH)
            .tooltip(Tooltip.create(Component.translatable("zaynr.menu.settings_btn.tip"))).build());

        this.addRenderableWidget(Button.builder(
            Component.translatable("zaynr.menu.vanilla_btn"),
            button -> {
                ZaynrConfig.get().menu.mode = "vanilla";
                ZaynrConfig.save();
                this.minecraft.gui.setScreen(new TitleScreen());
            }
        ).bounds(vanillaBtnX, vanillaBtnY, vanillaBtnW, vanillaBtnH).build());
    }

    /** What Play does: nothing enabled opens the Play settings, one entry goes straight to it, several open the menu. */
    private void openPlay() {
        ZaynrConfig.MenuConfig menu = ZaynrConfig.get().menu;
        List<ZaynrPlayScreen.Entry> entries = ZaynrPlayScreen.entries(menu);
        if (entries.isEmpty()) {
            this.minecraft.gui.setScreen(new ZaynrConfigScreen(this));
        } else if (entries.size() == 1) {
            ZaynrPlayScreen.run(this, entries.get(0));
        } else {
            this.minecraft.gui.setScreen(new ZaynrPlayScreen(this));
        }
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

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        float alpha = 1.0f;
        boolean reduceMotion = ZaynrConfig.get().menu.reduceMotion;
        if (!reduceMotion && this.openTimeMs > 0L) {
            long elapsed = System.currentTimeMillis() - this.openTimeMs;
            float progress = Math.min(1.0f, elapsed / 800.0f);
            alpha = progress * progress * (3.0f - 2.0f * progress);
        }
        this.fadeWidgets(alpha);

        extractor.fillGradient(0, 0, this.width, this.height, 0xFF0B1C36, 0xFF020814);

        extractor.fillGradient(0, 0, this.width, this.height / 3, 0xB0000000, 0x00000000);
        extractor.fillGradient(0, this.height * 2 / 3, this.width, this.height, 0x00000000, 0xC0000000);

        int logoWidth = (int) Math.min(this.width * 0.58f, 380);
        int logoHeight = (int) (logoWidth * 169.0f / 1004.0f);
        int logoX = (this.width - logoWidth) / 2;
        int logoY = Math.max(14, this.height / 6 - logoHeight / 2);

        extractor.blit(LOGO_TEXTURE, logoX, logoY, logoX + logoWidth, logoY + logoHeight, 0.0f, 1.0f, 0.0f, 1.0f);

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
        AlphaNotice.draw(extractor, this.font, this.width);

        if (alpha < 1.0f) {
            int overlayAlpha = (int) ((1.0f - alpha) * 255.0f);
            if (overlayAlpha > 0) {
                extractor.fill(0, 0, this.width, this.height, (overlayAlpha & 0xFF) << 24);
            }
        }
    }

    public static final class ZaynrImageButton extends Button {
        private final Identifier texture;
        private final float u0;
        private final float u1;
        private final float v0;
        private final float v1;
        private final int flankColor;
        private float hoverProgress = 0.0f;
        private long lastRenderTime = -1L;

        public ZaynrImageButton(
            int x, int y, int width, int height,
            Identifier texture,
            float u0, float u1, float v0, float v1,
            int flankColor,
            Component message, Button.OnPress onPress
        ) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.texture = texture;
            this.u0 = u0;
            this.u1 = u1;
            this.v0 = v0;
            this.v1 = v1;
            this.flankColor = flankColor;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();
            boolean reduceMotion = ZaynrConfig.get().menu.reduceMotion;
            long now = System.currentTimeMillis();

            if (reduceMotion) {
                this.hoverProgress = hovered ? 1.0f : 0.0f;
            } else {
                float dt = this.lastRenderTime < 0L ? 0.016f : Math.min(0.1f, (now - this.lastRenderTime) / 1000.0f);
                float target = hovered ? 1.0f : 0.0f;
                float speed = hovered ? 9.0f : 5.0f;
                this.hoverProgress += (target - this.hoverProgress) * Math.min(1.0f, dt * speed);
            }
            this.lastRenderTime = now;

            float breath = 0.5f;
            if (!reduceMotion) {
                float timeSec = (now % 100000L) / 1000.0f;
                breath = 0.5f + 0.5f * (float) Math.sin(timeSec * 2.2f + this.getY() * 0.03f);
            }

            if (this.hoverProgress > 0.01f) {
                int glowAlpha = (int) (this.hoverProgress * (18.0f + 20.0f * breath));
                int glowColor = (glowAlpha << 24) | (this.flankColor & 0x00FFFFFF);
                extractor.fill(this.getX() - 4, this.getY() - 2, this.getX() + this.width + 4, this.getY() + this.height + 2, glowColor);
            }

            extractor.blit(
                this.texture,
                this.getX(), this.getY(),
                this.getX() + this.width, this.getY() + this.height,
                this.u0, this.u1, this.v0, this.v1
            );

            if (this.hoverProgress > 0.01f) {
                Font font = Minecraft.getInstance().font;
                int textY = this.getY() + (this.height - 8) / 2;

                int offset = (int) (6.0f + this.hoverProgress * 8.0f + (reduceMotion ? 0.0f : breath * 2.0f));
                int runeAlpha = (int) (this.hoverProgress * (180.0f + 75.0f * breath));
                int runeColor = (runeAlpha << 24) | (this.flankColor & 0x00FFFFFF);

                extractor.text(font, "◆", this.getX() - offset, textY, runeColor);
                extractor.text(font, "◆", this.getX() + this.width + offset - 8, textY, runeColor);

                int lineY = this.getY() + this.height + 2;
                int maxHalfWidth = (this.width + 10) / 2;
                int currentHalfWidth = (int) (maxHalfWidth * this.hoverProgress);
                int centerX = this.getX() + this.width / 2;

                int lineAlpha = (int) (this.hoverProgress * (110.0f + 55.0f * breath));
                int lineColor = (lineAlpha << 24) | (this.flankColor & 0x00FFFFFF);
                extractor.fill(centerX - currentHalfWidth, lineY, centerX + currentHalfWidth, lineY + 1, lineColor);
            }
        }
    }

    public static final class ZaynrIconButton extends Button {
        private final Identifier sprite;
        private final String glyph;

        public ZaynrIconButton(
            int x, int y, int size,
            Identifier sprite, String glyph,
            Button.OnPress onPress
        ) {
            super(x, y, size, size, Component.empty(), onPress, DEFAULT_NARRATION);
            this.sprite = sprite;
            this.glyph = glyph;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();

            if (this.sprite != null) {
                int spriteSize = 15;
                int sX = this.getX() + (this.width - spriteSize) / 2;
                int sY = this.getY() + (this.height - spriteSize) / 2;
                extractor.blitSprite(RenderPipelines.GUI_TEXTURED, this.sprite, sX, sY, spriteSize, spriteSize);
            } else if (this.glyph != null) {
                Font font = Minecraft.getInstance().font;
                int tY = this.getY() + (this.height - 8) / 2;
                int color = hovered ? 0xFFF0D59A : 0x99F0D59A;
                extractor.centeredText(font, this.glyph, this.getX() + this.width / 2, tY, color);
            }

            if (hovered) {
                Font font = Minecraft.getInstance().font;
                extractor.centeredText(font, "•", this.getX() + this.width / 2, this.getY() + this.height - 2, 0xFFF0D59A);
            }
        }
    }
}
