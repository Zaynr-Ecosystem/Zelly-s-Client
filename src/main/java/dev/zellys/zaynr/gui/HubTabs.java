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

import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.model.HubDataModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/** Which tabs the hub offers, how wide they are and where Back leads; pure logic, no Minecraft state. */
public final class HubTabs {

    public static final String TAB_TRAVEL = "zaynr.hub.tab.travel";
    public static final String TAB_HOMES = "zaynr.hub.tab.homes";
    public static final String TAB_TELEPORTS = "zaynr.hub.tab.teleports";
    public static final String TAB_CLANS = "zaynr.hub.tab.clans_short";
    public static final String TAB_PROTECTION = "zaynr.hub.tab.protection_short";
    public static final String TAB_PRANKS = "zaynr.hub.tab.pranks";
    public static final String TAB_MOD_SETTINGS = "zaynr.hub.tab.mod_settings";
    public static final String TAB_CREDITS = "zaynr.hub.tab.credits";

    /** Every tab the hub can show; the active profile and the server's modules pick the subset. */
    private static final List<String> APPROVED_TAB_KEYS = List.of(
        TAB_HOMES, TAB_TELEPORTS, TAB_CLANS, TAB_PROTECTION, TAB_PRANKS, TAB_MOD_SETTINGS, TAB_CREDITS
    );

    private HubTabs() {
    }

    static List<String> approvedKeys() {
        return APPROVED_TAB_KEYS;
    }

    /**
     * Focused profile: exactly Protection, Homes, Teleports, plus Pranks when the toolkit is on.
     * Consumer profile: only what the server's enabled modules offer, then Mod Settings and Credits.
     */
    public static List<String> tabKeysFor(String profile, HubDataModel data) {
        boolean all = data == null;
        if (ZaynrUiManager.PROFILE_FOCUSED.equals(profile)) {
            List<String> focused = new ArrayList<>(List.of(TAB_PROTECTION, TAB_HOMES, TAB_TELEPORTS));
            if (all || data.isModuleEnabled("toolkit")) {
                focused.add(TAB_PRANKS);
            }
            return focused;
        }
        List<String> tabs = new ArrayList<>();
        if (all || data.isModuleEnabled("homes")) {
            tabs.add(TAB_HOMES);
        }
        if (all || data.isModuleEnabled("warps") || data.isModuleEnabled("toolkit")) {
            tabs.add(TAB_TELEPORTS);
        }
        if (all || data.isModuleEnabled("clans")) {
            tabs.add(TAB_CLANS);
        }
        if (all || data.isModuleEnabled("claims") || data.isModuleEnabled("locks") || data.isModuleEnabled("graves")) {
            tabs.add(TAB_PROTECTION);
        }
        tabs.add(TAB_MOD_SETTINGS);
        tabs.add(TAB_CREDITS);
        return tabs;
    }

    /** The tab Back returns to: the last visited one still offered, else the first tab; null when that is the current one. */
    public static String backTab(Deque<String> history, List<String> tabs, String current) {
        for (String key : history) {
            if (!key.equals(current) && tabs.contains(key)) {
                return key;
            }
        }
        String first = tabs.isEmpty() ? null : tabs.get(0);
        return first == null || first.equals(current) ? null : first;
    }

    /** Each tab as wide as its label plus an equal share of the spare room; all shrink together when there is none. */
    public static int[] tabWidths(int[] needed, int space) {
        int sum = Arrays.stream(needed).sum();
        int[] widths = new int[needed.length];
        for (int i = 0; i < needed.length; i++) {
            widths[i] = sum <= space ? needed[i] + (space - sum) / needed.length : needed[i] * space / Math.max(1, sum);
        }
        return widths;
    }

    /** A player with no claim yet is offered claiming before anything else. */
    public static boolean needsFirstClaim(HubDataModel data) {
        return data != null && data.protection != null && data.protection.claims == 0;
    }

    /** The key of the tab at the index, or the Homes tab when the index points at nothing. */
    static String activeKey(List<String> tabs, int index) {
        return index >= 0 && index < tabs.size() ? tabs.get(index) : TAB_HOMES;
    }
}
