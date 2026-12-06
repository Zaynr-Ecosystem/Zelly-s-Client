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
package dev.zellys.zaynr.gametest;

import java.lang.reflect.Field;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;

/**
 * Plugin replies on the action bar arrive in their own packet, which the chat message events never see: read the
 * HUD line every tick and report each new one.
 */
final class ActionBar {
    private ActionBar() {
    }

    static void listen(Consumer<String> sink) {
        Field line;
        try {
            line = Hud.class.getDeclaredField("overlayMessageString");
            line.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("the client HUD no longer has an action bar field", e);
        }
        Component[] last = {null};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                Component now = (Component) line.get(client.gui.hud);
                if (now != null && now != last[0]) {
                    last[0] = now;
                    sink.accept(now.getString());
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        });
    }
}
