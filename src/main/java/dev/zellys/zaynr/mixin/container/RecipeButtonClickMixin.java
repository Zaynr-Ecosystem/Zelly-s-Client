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

import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A click on the moved button is not a click outside the panel: it must not drop the held item. */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class RecipeButtonClickMixin {

    @Shadow
    protected abstract ScreenPosition getRecipeBookButtonPosition();

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void zaynr$insideButton(double mouseX, double mouseY, int left, int top, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof AbstractFurnaceScreen<?>) {
            ScreenPosition button = getRecipeBookButtonPosition();
            if (mouseX >= button.x() && mouseX < button.x() + 20 && mouseY >= button.y() && mouseY < button.y() + 18) {
                cir.setReturnValue(false);
            }
        }
    }
}
