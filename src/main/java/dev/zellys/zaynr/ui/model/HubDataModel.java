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
package dev.zellys.zaynr.ui.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class HubDataModel {
    public boolean isAdmin = false;
    public PlayerInfo player = new PlayerInfo();
    public List<HomeEntry> homes = new ArrayList<>();
    public List<String> warps = new ArrayList<>();
    public ClanInfo clan = new ClanInfo();
    public AdminInfo admin = new AdminInfo();
    public Map<String, Boolean> modules = new HashMap<>();
    /** Null when the server has no Zelly's Guard claims to report. */
    public ProtectionInfo protection;

    public static class ProtectionInfo {
        public int claims;
        public int locks;
    }

    public boolean isModuleEnabled(String moduleId) {
        if (modules == null || modules.isEmpty()) {
            return true;
        }
        if (modules.containsKey(moduleId)) {
            return Boolean.TRUE.equals(modules.get(moduleId));
        }
        if (modules.containsKey("guard_" + moduleId)) {
            return Boolean.TRUE.equals(modules.get("guard_" + moduleId));
        }
        return true;
    }

    public static class PlayerInfo {
        public String name = "Aventurero";
        public String uuid = "";
        public String world = "world";
        public int ping = 0;
    }

    public static class HomeEntry {
        public String name = "";
        public String world = "world";
        public int x = 0;
        public int y = 64;
        public int z = 0;
    }

    public static class ClanInfo {
        public boolean hasClan = false;
        public String name = "";
        public String tag = "";
        public String role = "";
        public int membersCount = 0;
        public boolean owner = false;
    }

    public static class AdminInfo {
        public double tps = 20.0;
        public long ramUsedMb = 0;
        public long ramTotalMb = 0;
        public int onlineCount = 0;
        public Map<String, Boolean> nexusModules = new HashMap<>();
    }
}
