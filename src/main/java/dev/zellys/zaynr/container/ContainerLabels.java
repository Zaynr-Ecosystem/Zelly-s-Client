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
package dev.zellys.zaynr.container;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Where container titles and the "Inventory" label are drawn. A resource pack declares the boxes its art leaves free in
 * {@code assets/zaynr/gui_layout.json}. A text wider than its box keeps its full size on a plate of its own (a
 * title moves above the panel), and the player's own offsets from the config are added on top. Without that file the
 * labels stay where vanilla puts them.
 */
public final class ContainerLabels {

    public static final Identifier LAYOUT = Identifier.fromNamespaceAndPath("zaynr", "gui_layout.json");
    /** Language key prefix under which the pack keeps a label without its vanilla-only spacing characters. */
    public static final String PLAIN = "zc.plain.";

    /** Last rectangle drawn per label ("title", "inventory"): x, y, width, box x, box width. Read by the client tests. */
    public static final Map<String, int[]> DRAWN = new LinkedHashMap<>();

    private static final int PLATE_HEIGHT = 14;
    private static final int PLATE_TEXT = 0xFF404040;

    private static Screen layoutScreen;
    private static JsonObject layout;

    private ContainerLabels() {
    }

    /** The pack's layout, or null when no active pack declares one. Read again for every new screen. */
    private static JsonObject layout(Screen screen) {
        if (screen != layoutScreen) {
            layoutScreen = screen;
            layout = null;
            var resource = Minecraft.getInstance().getResourceManager().getResource(LAYOUT);
            if (resource.isPresent()) {
                try (Reader reader = resource.get().openAsReader()) {
                    layout = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("screens");
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger("Zaynr").warn("Invalid {}", LAYOUT, e);
                }
            }
        }
        return layout;
    }

    private static JsonObject box(JsonObject screens, String screen, String label) {
        for (String key : new String[] {screen, "default"}) {
            if (screens.has(key) && screens.getAsJsonObject(key).has(label)) {
                return screens.getAsJsonObject(key).getAsJsonObject(label);
            }
        }
        return null;
    }

    private static Component plain(Component text) {
        if (text.getContents() instanceof TranslatableContents contents && Language.getInstance().has(PLAIN + contents.getKey())) {
            return Component.translatable(PLAIN + contents.getKey());
        }
        return text;
    }

    public static void draw(Screen screen, GuiGraphicsExtractor graphics, Font font, Component text, boolean inventory,
                            int x, int y, int color, boolean shadow) {
        ZaynrConfig config = ZaynrConfig.get();
        if (inventory && !config.containers.inventoryLabel) {
            DRAWN.remove("inventory");
            return;
        }
        String name = screen.getClass().getSimpleName();
        String label = inventory ? "inventory" : "title";
        JsonObject screens = config.containers.packLayout ? layout(screen) : null;
        JsonObject box = screens == null ? null : box(screens, name, label);
        boolean backdrop = config.animations.containerLabelBackdrop && screens == null;
        boolean enlarged = false;
        int width = 0;
        int drawX = x;
        int drawY = y;
        int boxX = -1;
        int boxWidth = 0;
        if (screens != null) {
            text = plain(text);
        }
        if (box != null) {
            boxX = box.get("x").getAsInt();
            boxWidth = box.get("w").getAsInt();
            enlarged = font.width(text) > boxWidth;
            boolean centred = box.has("align") && "center".equals(box.get("align").getAsString());
            drawX = centred ? boxX + Math.round((boxWidth - font.width(text)) / 2.0f) : boxX;
            drawY = box.has("y") ? box.get("y").getAsInt() : y;
            if (box.has("color")) {
                color = 0xFF000000 | Integer.parseInt(box.get("color").getAsString(), 16);
            }
            backdrop = config.animations.containerLabelBackdrop && box.has("backdrop") && box.get("backdrop").getAsBoolean();
            if (enlarged) {
                color = PLATE_TEXT;
                shadow = false;
                drawY = inventory ? drawY : -PLATE_HEIGHT + 2;
            }
        }
        ZaynrConfig.LabelOffset offset = config.containers.offsets.get(name);
        if (offset != null) {
            drawX += inventory ? offset.inventoryX : offset.titleX;
            drawY += inventory ? offset.inventoryY : offset.titleY;
        }
        width = font.width(text);
        if (enlarged) {
            // The plate is the label's area from here on.
            boxX = drawX;
            boxWidth = width;
            plate(graphics, drawX - 4, drawY - 3, width + 8, PLATE_HEIGHT);
        } else if (backdrop) {
            graphics.fill(drawX - 2, drawY - 1, drawX + width + 2, drawY + 9, 0xFFC6C6C6);
        }
        DRAWN.put(label, new int[] {drawX, drawY, width, boxX, boxWidth});
        graphics.text(font, text, drawX, drawY, color, shadow);
    }

    /** A raised container-style tab: black edge, light top and left, dark bottom and right. */
    private static void plate(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        graphics.fill(x + 2, y + 2, x + width - 1, y + height - 1, 0xFF555555);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, 0xFFC6C6C6);
    }
}
