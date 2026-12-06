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

import java.util.HashMap;
import java.util.Map;

public final class MenuAction {
    private String menuId = "";
    private String actionId = "";
    private int slot = -1;
    private String clickType = "LEFT";
    private Map<String, String> values = new HashMap<>();

    public MenuAction() {}

    public MenuAction(String menuId, String actionId, int slot, String clickType, Map<String, String> values) {
        this.menuId = menuId != null ? menuId : "";
        this.actionId = actionId != null ? actionId : "";
        this.slot = slot;
        this.clickType = clickType != null ? clickType : "LEFT";
        if (values != null) {
            this.values = new HashMap<>(values);
        }
    }

    public String getMenuId() {
        return menuId != null ? menuId : "";
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public String getActionId() {
        return actionId != null ? actionId : "";
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public String getClickType() {
        return clickType != null ? clickType : "LEFT";
    }

    public void setClickType(String clickType) {
        this.clickType = clickType;
    }

    public Map<String, String> getValues() {
        if (values == null) {
            values = new HashMap<>();
        }
        return values;
    }

    public void setValues(Map<String, String> values) {
        this.values = values != null ? values : new HashMap<>();
    }
}
