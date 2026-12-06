/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Word wrap for the hub console line, so a long server message shows whole instead of cut with "...". */
public final class ConsoleText {

    public static final String ELLIPSIS = "…";

    private ConsoleText() {
    }

    /**
     * Breaks {@code text} into lines no wider than {@code maxWidth}. Words longer than a line are split. A colour or
     * format code ({@code §x}) stays active on the lines after the one that set it. When the text needs more than
     * {@code maxLines}, the last line ends with an ellipsis.
     */
    public static List<String> wrap(String text, int maxWidth, int maxLines, ToIntFunction<String> width) {
        List<String> raw = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return raw;
        }
        int limit = Math.max(1, maxLines);
        int room = Math.max(1, maxWidth);
        StringBuilder line = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (width.applyAsInt(candidate) <= room) {
                line = new StringBuilder(candidate);
                continue;
            }
            if (line.length() > 0) {
                raw.add(line.toString());
                line = new StringBuilder();
            }
            String rest = word;
            while (width.applyAsInt(rest) > room && rest.length() > 1) {
                int cut = rest.length() - 1;
                while (cut > 1 && width.applyAsInt(rest.substring(0, cut)) > room) {
                    cut--;
                }
                if (cut > 1 && rest.charAt(cut - 1) == '§') {
                    cut--;
                }
                raw.add(rest.substring(0, cut));
                rest = rest.substring(cut);
            }
            line = new StringBuilder(rest);
        }
        if (line.length() > 0) {
            raw.add(line.toString());
        }
        List<String> lines = new ArrayList<>();
        String codes = "";
        for (String piece : raw) {
            lines.add(codes + piece);
            codes = activeCodes(codes, piece);
        }
        if (lines.size() > limit) {
            List<String> kept = new ArrayList<>(lines.subList(0, limit));
            String last = kept.get(limit - 1);
            while (last.length() > 1 && width.applyAsInt(last + ELLIPSIS) > room) {
                last = last.substring(0, last.length() - 1);
            }
            kept.set(limit - 1, last + ELLIPSIS);
            return kept;
        }
        return lines;
    }

    /** The format codes in force at the end of {@code line}, given those in force at its start. */
    static String activeCodes(String start, String line) {
        StringBuilder codes = new StringBuilder(start);
        for (int i = 0; i + 1 < line.length(); i++) {
            if (line.charAt(i) != '§') {
                continue;
            }
            char c = Character.toLowerCase(line.charAt(i + 1));
            if (c == 'r') {
                codes.setLength(0);
            } else if ("0123456789abcdef".indexOf(c) >= 0) {
                // A colour replaces the colour and resets the styles.
                codes.setLength(0);
                codes.append('§').append(c);
            } else if ("klmno".indexOf(c) >= 0) {
                codes.append('§').append(c);
            }
            i++;
        }
        return codes.toString();
    }
}
