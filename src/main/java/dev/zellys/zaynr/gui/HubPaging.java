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

/** Page arithmetic of the hub lists; pure logic. */
public final class HubPaging {

    private HubPaging() {
    }

    /** How many pages a list needs; an empty list still has one. */
    public static int pageCount(int total, int perPage) {
        return Math.max(1, (int) Math.ceil((double) total / perPage));
    }

    /** The page kept inside 0 .. pages-1, for when the list shrank under the page the player was on. */
    public static int clampPage(int page, int pages) {
        return Math.max(0, Math.min(page, pages - 1));
    }
}
