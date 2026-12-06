package dev.zellys.zaynr;

import dev.zellys.zaynr.ui.HexText;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HexTextTest {

    @Test
    void hexRunBecomesTheRealColourAndResetReturnsToTheWidgetColour() {
        assertEquals(List.of(
                new HexText.Segment("Muted: ", -1),
                new HexText.Segment("#777780", 0x777780),
                new HexText.Segment(" ok", -1)),
            HexText.segments("Muted: §x§7§7§7§7§8§0#777780§r ok"));
    }

    @Test
    void plainLegacyTextStaysAsOneSegment() {
        assertEquals(List.of(new HexText.Segment("§a✔ On", -1)), HexText.segments("§a✔ On"));
    }
}
