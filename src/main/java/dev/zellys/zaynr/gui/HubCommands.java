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

/** The server commands the hub sends and the cleaning of what a player types into its fields; pure logic. */
public final class HubCommands {

    private HubCommands() {
    }

    // Every command the hub builds must exist on the server; the mod tests pin these strings.
    public static String homeSetCommand(String name) {
        return "zn homes set " + name;
    }

    public static String homeTeleportCommand(String name) {
        return "zn homes tp " + name;
    }

    public static String homeDeleteCommand(String name) {
        return "zn homes del " + name;
    }

    public static String homeRenameCommand(String oldName, String newName) {
        return "zn homes rename " + oldName + " " + newName;
    }

    public static String warpCommand(String name) {
        return "zn warps tp " + name;
    }

    public static String clanCreateCommand(String name) {
        return "zn clans create " + name;
    }

    public static String clanChatCommand(String message) {
        return "zn clans chat " + message;
    }

    public static String sanitizeToken(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.replaceAll("\\s+", "_");
    }

    public static String sanitizeMessage(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace('\r', ' ').replace('\n', ' ').trim();
    }
}
