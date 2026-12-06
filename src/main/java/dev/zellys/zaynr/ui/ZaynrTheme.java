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

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import dev.zellys.zaynr.config.ZaynrConfig;

/**
 * Shared pastel palette (same roles as the Nexus and Guard chat palette, see the menu UX report)
 * plus the one click-sound helper. Colours are RGB only; callers OR in the alpha byte.
 */
public final class ZaynrTheme {
    public static final int TEXT = 0xF2F2F2;
    public static final int MUTED = 0xB0B0B8;
    public static final int INFO = 0x8FD3FF;
    public static final int SUCCESS = 0x8FEDB7;
    public static final int WARNING = 0xFFE08A;
    public static final int ERROR = 0xFF8A8A;
    public static final int HIGHLIGHT = 0xFFB38A;
    public static final int ACCENT = 0xC3A6FF;

    private ZaynrTheme() {
    }

    /** Click sound, muted by {@code menu.uiSounds}. */
    public static void click() {
        if (ZaynrConfig.get().menu.uiSounds) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }
}
