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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Pins the logic split out of the hub screen; none of it needs the Minecraft registry. */
class HubLogicTest {

    private static final int MAX_CLASS_LINES = 400;

    @Test
    void pageCountNeedsOnePageForAnEmptyListAndRoundsUp() {
        assertEquals(1, HubPaging.pageCount(0, 3));
        assertEquals(1, HubPaging.pageCount(3, 3));
        assertEquals(2, HubPaging.pageCount(4, 3));
        assertEquals(3, HubPaging.pageCount(13, 6));
    }

    @Test
    void clampPageKeepsThePageInsideTheList() {
        assertEquals(0, HubPaging.clampPage(-2, 3));
        assertEquals(2, HubPaging.clampPage(7, 3));
        assertEquals(1, HubPaging.clampPage(1, 3));
        assertEquals(0, HubPaging.clampPage(5, 1));
    }

    @Test
    void serverMessagesAreCutAndColouredByStatus() {
        assertEquals(HubConsole.COLOR_ERROR, HubConsole.statusColor("error"));
        assertEquals(HubConsole.COLOR_OK, HubConsole.statusColor("ok"));
        assertEquals(HubConsole.COLOR_INFO, HubConsole.statusColor("info"));
        assertEquals(HubConsole.COLOR_INFO, HubConsole.statusColor(null));
        assertEquals("hi", HubConsole.clean("  hi \n"));
        String cut = HubConsole.clean("x".repeat(HubConsole.MAX_MESSAGE_CHARS + 50));
        assertEquals(HubConsole.MAX_MESSAGE_CHARS, cut.length());
        assertTrue(cut.endsWith(dev.zellys.zaynr.ui.ConsoleText.ELLIPSIS));
    }

    @Test
    void clanCommandsMatchTheServerCommandTree() {
        assertEquals("zn clans create wolves", HubCommands.clanCreateCommand("wolves"));
        assertEquals("zn clans chat hello all", HubCommands.clanChatCommand("hello all"));
    }

    @Test
    void activeKeyFallsBackToHomesWhenTheIndexPointsAtNothing() {
        List<String> tabs = List.of(HubTabs.TAB_CLANS, HubTabs.TAB_CREDITS);
        assertEquals(HubTabs.TAB_CREDITS, HubTabs.activeKey(tabs, 1));
        assertEquals(HubTabs.TAB_HOMES, HubTabs.activeKey(tabs, 2));
        assertEquals(HubTabs.TAB_HOMES, HubTabs.activeKey(tabs, -1));
    }

    @Test
    void tabWidthsShareSpareRoomAndShrinkTogether() {
        assertEquals(List.of(60, 80), toList(HubTabs.tabWidths(new int[] {50, 70}, 140)));
        assertEquals(List.of(25, 35), toList(HubTabs.tabWidths(new int[] {50, 70}, 60)));
    }

    @Test
    void everyHubClassStaysSmall() throws IOException {
        Path gui = Path.of("src/main/java/dev/zellys/zaynr/gui");
        try (Stream<Path> files = Files.list(gui)) {
            for (Path file : files.filter(p -> p.getFileName().toString().matches("(Hub.*|ZaynrInGameMenuScreen|ZaynrButton|ZaynrTabButton)\\.java")).toList()) {
                long lines = Files.readAllLines(file).size();
                assertTrue(lines <= MAX_CLASS_LINES, file.getFileName() + " has " + lines + " lines, over " + MAX_CLASS_LINES);
            }
        }
    }

    private static List<Integer> toList(int[] values) {
        return java.util.Arrays.stream(values).boxed().toList();
    }
}
