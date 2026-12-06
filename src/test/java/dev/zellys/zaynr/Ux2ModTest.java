/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.zellys.zaynr.ui.ConsoleText;
import dev.zellys.zaynr.ui.ModChat;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for the UX-2 mod fixes: console wrap, chat prefix, form fields and neutral wording. */
class Ux2ModTest {

    private static int width(String text) {
        // One unit per visible character: colour codes take no room, as in the game font.
        return text.replaceAll("§.", "").length();
    }

    @Test
    void longConsoleMessageWrapsWithoutCuttingWords() {
        List<String> lines = ConsoleText.wrap("Clan Zizgay members: Victorgugug Alpha Bravo Charlie Delta", 20, 5, Ux2ModTest::width);
        assertTrue(lines.size() > 1);
        assertEquals("Clan Zizgay members: Victorgugug Alpha Bravo Charlie Delta",
            String.join(" ", lines));
        lines.forEach(line -> assertTrue(width(line) <= 20, line));
    }

    @Test
    void consoleWrapKeepsColourOnLaterLinesAndSplitsLongWords() {
        List<String> lines = ConsoleText.wrap("§aone two three four", 8, 5, Ux2ModTest::width);
        assertTrue(lines.size() >= 2);
        assertTrue(lines.get(1).startsWith("§a"), lines.toString());
        List<String> split = ConsoleText.wrap("abcdefghijklmnop", 5, 10, Ux2ModTest::width);
        assertEquals("abcdefghijklmnop", String.join("", split));
        split.forEach(line -> assertTrue(width(line) <= 5, line));
    }

    @Test
    void consoleWrapCapsLinesWithEllipsisAndHandlesEmptyAndMultibyte() {
        List<String> capped = ConsoleText.wrap("uno dos tres cuatro cinco seis siete", 8, 2, Ux2ModTest::width);
        assertEquals(2, capped.size());
        assertTrue(capped.get(1).endsWith(ConsoleText.ELLIPSIS));
        assertTrue(width(capped.get(1)) <= 8);
        assertTrue(ConsoleText.wrap("  ", 10, 3, Ux2ModTest::width).isEmpty());
        assertTrue(ConsoleText.wrap(null, 10, 3, Ux2ModTest::width).isEmpty());
        assertEquals(List.of("Configuración ñandú"), ConsoleText.wrap("Configuración ñandú", 40, 3, Ux2ModTest::width));
    }

    @Test
    void chatPrefixFallsBackAndColourParses() {
        assertEquals("[ZN]", ModChat.normalizePrefix(null));
        assertEquals("[ZN]", ModChat.normalizePrefix("   "));
        assertEquals("[X]", ModChat.normalizePrefix(" [X] "));
        assertEquals(0xB79CFF, ModChat.parseColor("B79CFF", 0));
        assertEquals(0x55FF55, ModChat.parseColor("#55ff55", 0));
        assertEquals(7, ModChat.parseColor("not a colour", 7));
        assertEquals(7, ModChat.parseColor(null, 7));
    }

    @Test
    void formFieldsParseAllFourKindsAndSkipBrokenOnes() {
        String json = "[{\"key\":\"name\",\"type\":\"text\",\"label\":\"Name\",\"initial\":\"A\",\"maxLength\":16},"
            + "{\"key\":\"on\",\"type\":\"toggle\",\"label\":\"On\",\"initial\":\"true\"},"
            + "{\"key\":\"n\",\"type\":\"slider\",\"label\":\"N\",\"min\":1,\"max\":10,\"step\":1,\"initial\":\"5\"},"
            + "{\"key\":\"d\",\"type\":\"dropdown\",\"label\":\"D\",\"options\":[{\"id\":\"a\",\"label\":\"A\"}]},"
            + "{\"key\":\"bad\",\"type\":\"dropdown\",\"label\":\"B\"},"
            + "{\"type\":\"text\"},{\"key\":\"x\",\"type\":\"unknown\"}]";
        List<ZaynrMenuScreen.FormField> fields = ZaynrMenuScreen.parseFields(Map.of("fields", json));
        assertEquals(List.of("name", "on", "n", "d"), fields.stream().map(ZaynrMenuScreen.FormField::key).toList());
        assertEquals(16, fields.get(0).maxLength());
        assertEquals("a", fields.get(3).initial());
        assertTrue(ZaynrMenuScreen.parseFields(Map.of("fields", "not json")).isEmpty());
        assertTrue(ZaynrMenuScreen.parseFields(Map.of()).isEmpty());
    }

    @Test
    void sliderValueSnapsToStepAndClamps() {
        ZaynrMenuScreen.FormField whole = new ZaynrMenuScreen.FormField("n", "slider", "N", "1", 0, 1, 10, 1, List.of());
        assertEquals("1", ZaynrMenuScreen.sliderValue(whole, 0.0));
        assertEquals("10", ZaynrMenuScreen.sliderValue(whole, 1.0));
        assertEquals("10", ZaynrMenuScreen.sliderValue(whole, 5.0));
        assertEquals("6", ZaynrMenuScreen.sliderValue(whole, 0.5));
        ZaynrMenuScreen.FormField half = new ZaynrMenuScreen.FormField("n", "slider", "N", "0", 0, 0, 2, 0.5, List.of());
        assertEquals("1.5", ZaynrMenuScreen.sliderValue(half, 0.75));
    }

    @Test
    void productNameStaysOutOfPlayerFacingTextOutsideTheAllowList() throws Exception {
        // T5: the name may stay only in the credits screen, the keybind category and the file/command names.
        for (String locale : List.of("en_us", "es_es", "es_mx", "es_ar", "es_cl")) {
            JsonObject lang;
            try (var reader = new InputStreamReader(getClass().getResourceAsStream("/assets/zaynr/lang/" + locale + ".json"), StandardCharsets.UTF_8)) {
                lang = JsonParser.parseReader(reader).getAsJsonObject();
            }
            for (var entry : lang.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue().getAsString();
                if (!value.toLowerCase(java.util.Locale.ROOT).contains("zaynr")) {
                    continue;
                }
                boolean allowed = key.contains("category") || key.startsWith("zaynr.credits.")
                    || key.startsWith("zaynr.welcome.") || key.equals("zaynr.menu.title")
                    || key.equals("zaynr.menu.footer_left") || key.equals("zaynr.menu.footer_credit")
                    || value.contains("zaynr.json") || value.contains("/zaynr");
                assertTrue(allowed, locale + " " + key + " = " + value);
            }
            assertFalse(lang.get("zaynr.menu.mode.custom").getAsString().toLowerCase(java.util.Locale.ROOT).contains("zaynr"));
            assertFalse(lang.get("zaynr.cmd.menu_mode").getAsString().contains("[Zaynr]"));
        }
    }
}
