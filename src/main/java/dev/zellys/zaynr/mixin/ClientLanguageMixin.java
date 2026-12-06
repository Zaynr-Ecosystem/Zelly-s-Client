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

import dev.zellys.zaynr.i18n.ZaynrLanguageFallback;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {

    @Shadow
    @Final
    private Map<String, String> storage;

    @Invoker("<init>")
    private static ClientLanguage zaynr$create(Map<String, String> storage, boolean defaultRightToLeft) {
        throw new AssertionError();
    }

    @Inject(method = "loadFrom", at = @At("RETURN"), cancellable = true)
    private static void zaynr$applySpanishFallback(
        ResourceManager resourceManager,
        List<String> filenames,
        boolean defaultRightToLeft,
        CallbackInfoReturnable<ClientLanguage> cir
    ) {
        if (!ZaynrLanguageFallback.shouldApplySpanishFallback(filenames)) {
            return;
        }
        ClientLanguage original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        Map<String, String> spanishEntries = ZaynrLanguageFallback.loadSpanishFromResources(resourceManager);
        if (spanishEntries.isEmpty()) {
            return;
        }
        Map<String, String> originalStorage = ((ClientLanguageMixin) (Object) original).storage;
        Map<String, String> merged = ZaynrLanguageFallback.mergeSpanishFallback(originalStorage, spanishEntries);
        cir.setReturnValue(zaynr$create(Map.copyOf(merged), defaultRightToLeft));
    }
}
