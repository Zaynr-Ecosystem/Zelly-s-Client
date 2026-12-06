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

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** The command buttons of the hub: label, icon, tooltip and the module that must be on for the server to run them. */
final class HubEntries {

    private HubEntries() {
    }

    static void addAction(ZaynrInGameMenuScreen screen, int x, int y, int width, int height,
                          String labelKey, String command, String requiredModule) {
        addAction(screen, x, y, width, height, labelKey, command, requiredModule, false);
    }

    static void addAction(ZaynrInGameMenuScreen screen, int x, int y, int width, int height,
                          String labelKey, String command, String requiredModule, boolean close) {
        boolean enabled = requiredModule == null || screen.hubData().isModuleEnabled(requiredModule);
        Button btn = new ZaynrButton(
            x, y, width, height,
            Component.translatable(labelKey),
            button -> {
                screen.executeServerCommand(command);
                if (close) {
                    screen.onClose();
                }
            }
        ).withIcon(entryIcon(command));
        if (!enabled) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("zaynr.hub.module_disabled", requiredModule)));
        } else {
            btn.setTooltip(entryTooltip(labelKey, command));
        }
        screen.addContent(btn);
    }

    /** What a hub entry does, then the command it runs. */
    static Tooltip entryTooltip(String labelKey, String command) {
        return Tooltip.create(Component.translatable(labelKey + ".tooltip").append("\n")
            .append(Component.translatable("zaynr.hub.command_tooltip", command)));
    }

    static Item entryIcon(String command) {
        return switch (command) {
            case "zn spawn" -> Items.COMPASS;
            case "zn back" -> Items.RECOVERY_COMPASS;
            case "zn warps" -> Items.ENDER_PEARL;
            case "zn homes menu" -> Items.OAK_DOOR;
            case "zn clans list" -> Items.SHIELD;
            case "zn clans menu" -> Items.COMPARATOR;
            case "zn clans home" -> Items.CAMPFIRE;
            case "zn clans roster" -> Items.PLAYER_HEAD;
            case "zn clans profile" -> Items.BOOK;
            case "zg claim" -> Items.GOLDEN_SHOVEL;
            case "zg claim list" -> Items.FILLED_MAP;
            case "zg claim wand" -> Items.GOLDEN_SHOVEL;
            case "zg graves" -> Items.SOUL_LANTERN;
            case "zg pvp" -> Items.IRON_SWORD;
            case "zg region list" -> Items.OAK_FENCE;
            case "zg stone" -> Items.LODESTONE;
            case "zg settings" -> Items.REDSTONE;
            case "zg help" -> Items.WRITABLE_BOOK;
            case "zg blockprot" -> Items.CHEST;
            default -> Items.SLIME_BALL;
        };
    }
}
