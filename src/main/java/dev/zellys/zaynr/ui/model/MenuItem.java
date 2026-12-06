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

public final class MenuItem {
    private int slot;
    private String id = "minecraft:stone";
    private String title = "";
    private List<String> lore = new ArrayList<>();
    private int count = 1;
    private String actionId = "";
    private boolean glow = false;
    private String customIcon = "";
    private Map<String, String> properties = new HashMap<>();

    public MenuItem() {}

    public MenuItem(int slot, String id, String title, List<String> lore, int count, String actionId) {
        this.slot = slot;
        this.id = id != null ? id : "minecraft:stone";
        this.title = title != null ? title : "";
        if (lore != null) {
            this.lore = new ArrayList<>(lore);
        }
        this.count = Math.max(1, count);
        this.actionId = actionId != null ? actionId : "";
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public String getId() {
        return id != null ? id : "minecraft:stone";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title != null ? title : "";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getLore() {
        if (lore == null) {
            lore = new ArrayList<>();
        }
        return lore;
    }

    public void setLore(List<String> lore) {
        this.lore = lore != null ? lore : new ArrayList<>();
    }

    public int getCount() {
        return Math.max(1, count);
    }

    public void setCount(int count) {
        this.count = Math.max(1, count);
    }

    public String getActionId() {
        return actionId != null ? actionId : "";
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public boolean isGlow() {
        return glow;
    }

    public void setGlow(boolean glow) {
        this.glow = glow;
    }

    public String getCustomIcon() {
        return customIcon != null ? customIcon : "";
    }

    public void setCustomIcon(String customIcon) {
        this.customIcon = customIcon;
    }

    public Map<String, String> getProperties() {
        if (properties == null) {
            properties = new HashMap<>();
        }
        return properties;
    }

    public void setProperties(Map<String, String> properties) {
        this.properties = properties != null ? properties : new HashMap<>();
    }
}
