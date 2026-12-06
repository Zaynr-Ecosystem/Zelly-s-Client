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

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.InputStream;
import java.util.function.IntSupplier;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Unique
    private static final Identifier ZAYNR_SPLASH_LOGO = Identifier.fromNamespaceAndPath("zaynr", "textures/gui/title/logo.png");
    @Unique
    private static boolean zaynr$logoInitialized = false;

    @Redirect(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/function/IntSupplier;getAsInt()I"
        )
    )
    private int zaynr$darkLoadingBackground(IntSupplier supplier) {
        ZaynrConfig config = ZaynrConfig.get();
        if (dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("custom_title")
                && config.menu.enabled
                && config.menu.customSplash) {
            return 0xFF0B0F17;
        }
        return supplier.getAsInt();
    }

    @Redirect(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"
        )
    )
    private void zaynr$renderCustomSplashLogo(
        GuiGraphicsExtractor extractor,
        RenderPipeline pipeline,
        Identifier texture,
        int x, int y,
        float u, float v,
        int width, int height,
        int uWidth, int vHeight,
        int textureWidth, int textureHeight,
        int color
    ) {
        ZaynrConfig config = ZaynrConfig.get();
        if (!dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("custom_title")
                || !config.menu.enabled
                || !config.menu.customSplash) {
            extractor.blit(pipeline, texture, x, y, u, v, width, height, uWidth, vHeight, textureWidth, textureHeight, color);
            return;
        }

        if (u <= 0.001f) {
            zaynr$ensureLogoRegistered();

            int screenWidth = extractor.guiWidth();
            int screenHeight = extractor.guiHeight();

            int targetWidth = (int) Math.min(screenWidth * 0.65f, 380);
            int targetHeight = (int) (targetWidth * 169.0f / 1004.0f);
            int logoX = (screenWidth - targetWidth) / 2;
            int logoY = (screenHeight - targetHeight) / 2 - 16;

            extractor.blit(
                pipeline,
                ZAYNR_SPLASH_LOGO,
                logoX, logoY,
                0.0f, 0.0f,
                targetWidth, targetHeight,
                1004, 169,
                1004, 169,
                color
            );
        }
    }

    @Unique
    private static void zaynr$ensureLogoRegistered() {
        if (zaynr$logoInitialized) {
            return;
        }
        zaynr$logoInitialized = true;
        InputStream rawIn = dev.zellys.zaynr.ZaynrClient.class.getResourceAsStream("/assets/zaynr/textures/gui/title/logo.png");
        if (rawIn == null) {
            rawIn = dev.zellys.zaynr.ZaynrClient.class.getClassLoader().getResourceAsStream("assets/zaynr/textures/gui/title/logo.png");
        }
        if (rawIn != null) {
            try (InputStream in = rawIn) {
                NativeImage image = NativeImage.read(in);
                DynamicTexture dynamicTexture = new DynamicTexture(() -> "Zaynr Splash Logo", image);
                Minecraft.getInstance().getTextureManager().register(ZAYNR_SPLASH_LOGO, dynamicTexture);
            } catch (Exception ex) {
                dev.zellys.zaynr.ZaynrClient.LOGGER.debug("Could not register custom splash logo texture", ex);
            }
        }
    }
}
