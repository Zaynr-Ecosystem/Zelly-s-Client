package dev.zellys.zaynr.ui;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Server labels carry hex colours as {@code §x§R§R§G§G§B§B}. The vanilla font only knows the 16 legacy codes and
 * would paint the whole text with the last digit, so those runs become real text colours here.
 */
public final class HexText {

    private static final Pattern RUN = Pattern.compile("§x((?:§[0-9a-fA-F]){6})|§r");

    /** A piece of text and its hex colour; -1 keeps the colour of the widget. */
    public record Segment(String text, int color) {
    }

    private HexText() {
    }

    public static List<Segment> segments(String legacy) {
        List<Segment> out = new ArrayList<>();
        Matcher matcher = RUN.matcher(legacy);
        int from = 0;
        int color = -1;
        while (matcher.find()) {
            if (matcher.start() > from) {
                out.add(new Segment(legacy.substring(from, matcher.start()), color));
            }
            color = matcher.group(1) == null ? -1 : Integer.parseInt(matcher.group(1).replace("§", ""), 16);
            from = matcher.end();
        }
        if (from < legacy.length()) {
            out.add(new Segment(legacy.substring(from), color));
        }
        return out;
    }

    public static Component of(String legacy) {
        MutableComponent out = Component.empty();
        for (Segment segment : segments(legacy)) {
            Style style = segment.color() < 0 ? Style.EMPTY : Style.EMPTY.withColor(segment.color());
            out.append(Component.translatable("zaynr.menu.item_header", segment.text()).withStyle(style));
        }
        return out;
    }
}
