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
package dev.zellys.zaynr.mixin.container;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Furnace, smoker and blast furnace: the recipe book button sits outside the panel, off the art. With the recipe book
 * open that spot is under the book, so the button goes to the right edge instead.
 */
@Mixin(AbstractFurnaceScreen.class)
public abstract class FurnaceButtonMixin {

    @Inject(method = "getRecipeBookButtonPosition", at = @At("RETURN"), cancellable = true)
    private void zaynr$moveButton(CallbackInfoReturnable<ScreenPosition> cir) {
        ZaynrConfig.ContainerConfig config = ZaynrConfig.get().containers;
        if (!config.moveRecipeButton) {
            return;
        }
        ContainerScreenAccessor screen = (ContainerScreenAccessor) this;
        ScreenPosition vanilla = cir.getReturnValue();
        boolean bookOpen = ((RecipeBookAccessor) this).zaynr$recipeBook().isVisible();
        int x = bookOpen
                ? screen.zaynr$leftPos() + screen.zaynr$imageWidth() + 2
                : vanilla.x() + config.recipeButtonX;
        cir.setReturnValue(new ScreenPosition(x, vanilla.y() + config.recipeButtonY));
    }
}
