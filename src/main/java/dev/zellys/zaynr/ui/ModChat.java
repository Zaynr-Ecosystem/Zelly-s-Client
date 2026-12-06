/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr.ui;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/** Chat lines the mod writes itself: a coloured, configurable prefix followed by the translated text. */
public final class ModChat {

    private ModChat() {
    }

    /** Prefix shown before every client message; blank in the config falls back to the default. */
    public static String prefix() {
        return normalizePrefix(ZaynrConfig.get().menu.chatPrefix);
    }

    public static String normalizePrefix(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        return trimmed.isEmpty() ? ZaynrConfig.DEFAULT_CHAT_PREFIX : trimmed;
    }

    /** RRGGBB (with or without #) to an RGB int, or the fallback when it is not a valid colour. */
    public static int parseColor(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        String hex = raw.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        if (!hex.matches("[0-9a-fA-F]{6}")) {
            return fallback;
        }
        return Integer.parseInt(hex, 16);
    }

    public static Component say(String key, Object... args) {
        ZaynrConfig.MenuConfig menu = ZaynrConfig.get().menu;
        int color = parseColor(menu.chatPrefixColor, ZaynrConfig.DEFAULT_CHAT_PREFIX_COLOR);
        return Component.translatable("zaynr.menu.item_header", prefix() + " ").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)))
            .append(Component.translatable(key, args));
    }
}
