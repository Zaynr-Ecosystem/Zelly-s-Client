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

public final class MenuModel {
    private String menuId = "";
    private String title = "";
    private List<String> body = new ArrayList<>();
    private int rows = 3;
    private List<MenuItem> items = new ArrayList<>();
    private String backActionId = "";
    private String backLabel = "";
    private String vanillaLabel = "";
    private Map<String, String> properties = new HashMap<>();

    public MenuModel() {}

    public MenuModel(String menuId, String title, int rows) {
        this.menuId = menuId != null ? menuId : "";
        this.title = title != null ? title : "";
        this.rows = Math.clamp(rows, 1, 6);
    }

    public String getMenuId() {
        return menuId != null ? menuId : "";
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public String getTitle() {
        if (title != null && !title.isEmpty()) {
            return title;
        }
        try {
            return net.minecraft.client.resources.language.I18n.get("zaynr.menu.default_title");
        } catch (Throwable ignored) {
            return "zaynr.menu.default_title";
        }
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getBody() {
        if (body == null) {
            body = new ArrayList<>();
        }
        return body;
    }

    public void setBody(List<String> body) {
        this.body = body != null ? body : new ArrayList<>();
    }

    public int getRows() {
        return Math.clamp(rows, 1, 6);
    }

    public void setRows(int rows) {
        this.rows = Math.clamp(rows, 1, 6);
    }

    public List<MenuItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }

    public void setItems(List<MenuItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    /** Footer labels in the server's language; empty on older servers. */
    public String getBackLabel() {
        return backLabel != null ? backLabel : "";
    }

    public String getVanillaLabel() {
        return vanillaLabel != null ? vanillaLabel : "";
    }

    public String getBackActionId() {
        return backActionId != null ? backActionId : "";
    }

    public void setBackActionId(String backActionId) {
        this.backActionId = backActionId;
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

    public MenuItem findItemAtSlot(int slot) {
        if (items == null) {
            return null;
        }
        for (MenuItem item : items) {
            if (item != null && item.getSlot() == slot) {
                return item;
            }
        }
        return null;
    }
}
