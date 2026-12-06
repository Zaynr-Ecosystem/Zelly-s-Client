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
package dev.zellys.zaynr.i18n;

import dev.zellys.zaynr.ZaynrClient;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ZaynrLanguageFallback {

    public static final String DEFAULT_LOCALE = "es_es";
    private static final String ENGLISH_LOCALE = "en_us";
    private static final Set<String> SHIPPED_SPANISH_LOCALES = Set.of("es_es", "es_mx", "es_ar", "es_cl");
    private static final Identifier DEFAULT_SPANISH_RESOURCE = Identifier.fromNamespaceAndPath(
        ZaynrClient.MOD_ID,
        "lang/" + DEFAULT_LOCALE + ".json"
    );

    private ZaynrLanguageFallback() {
    }

    public static String resolveModLocale(String selectedLocale) {
        if (selectedLocale == null) {
            return DEFAULT_LOCALE;
        }
        String normalized = selectedLocale.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return DEFAULT_LOCALE;
        }
        if (normalized.equals("en") || normalized.startsWith("en_")) {
            return ENGLISH_LOCALE;
        }
        if (SHIPPED_SPANISH_LOCALES.contains(normalized)) {
            return normalized;
        }
        return DEFAULT_LOCALE;
    }

    public static boolean shouldApplySpanishFallback(List<String> requestedLocales) {
        if (requestedLocales == null || requestedLocales.isEmpty()) {
            return true;
        }
        String selected = requestedLocales.get(requestedLocales.size() - 1);
        if (selected == null) {
            return true;
        }
        String normalized = selected.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return true;
        }
        if (normalized.equals("en") || normalized.startsWith("en_")) {
            return false;
        }
        return !SHIPPED_SPANISH_LOCALES.contains(normalized);
    }

    public static Map<String, String> mergeSpanishFallback(
        Map<String, String> existingStorage,
        Map<String, String> spanishModEntries
    ) {
        Map<String, String> merged = new HashMap<>(existingStorage != null ? existingStorage : Map.of());
        if (spanishModEntries != null && !spanishModEntries.isEmpty()) {
            merged.putAll(spanishModEntries);
        }
        return merged;
    }

    public static Map<String, String> loadSpanishFromResources(ResourceManager resourceManager) {
        Map<String, String> translations = new HashMap<>();
        if (resourceManager != null) {
            List<Resource> resources = resourceManager.getResourceStack(DEFAULT_SPANISH_RESOURCE);
            for (Resource resource : resources) {
                try (InputStream in = resource.open()) {
                    Language.loadFromJson(in, translations::put);
                } catch (IOException ex) {
                    ZaynrClient.LOGGER.warn("[Zaynr] Failed to read Spanish fallback resource {}", DEFAULT_SPANISH_RESOURCE, ex);
                }
            }
        }
        if (translations.isEmpty()) {
            loadSpanishFromClasspath(translations);
        }
        return translations;
    }

    public static Map<String, String> loadSpanishFromClasspath() {
        Map<String, String> translations = new HashMap<>();
        loadSpanishFromClasspath(translations);
        return translations;
    }

    private static void loadSpanishFromClasspath(Map<String, String> target) {
        String resourcePath = "/assets/" + ZaynrClient.MOD_ID + "/lang/" + DEFAULT_LOCALE + ".json";
        try (InputStream in = ZaynrLanguageFallback.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                Language.loadFromJson(in, target::put);
            }
        } catch (IOException ex) {
            ZaynrClient.LOGGER.warn("[Zaynr] Failed to read Spanish fallback from classpath {}", resourcePath, ex);
        }
    }
}
