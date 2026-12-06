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
package dev.zellys.zaynr.ui.screen;

import dev.zellys.zaynr.config.ZaynrConfig;
import com.mojang.blaze3d.platform.InputConstants;
import dev.zellys.zaynr.anim.Easing;
import dev.zellys.zaynr.gui.ZaynrTitleScreen.ZaynrIconButton;
import dev.zellys.zaynr.ui.HexText;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.model.MenuItem;
import dev.zellys.zaynr.ui.model.MenuModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import dev.zellys.zaynr.ui.ZaynrTheme;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class ZaynrMenuScreen extends Screen {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("zaynr");
    /** Item ids already reported, so a menu redrawn every frame logs each bad id once. */
    private static final java.util.Set<String> BAD_ITEM_IDS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static final int MAX_CARD_WIDTH = 400;
    /** Server menus keep one size on every screen, so the mouse does not travel between screens (owner 2026-12-02). */
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_STEP = 24;
    private static final int COLUMN_GAP = 6;
    private static final int SIDE_PADDING = 16;
    private static final int BODY_LINE_STEP = 10;
    private static final int SELECT_STEP = 24;
    private static final int INPUT_STEP = 28;
    private static final int MAX_INPUT_LINES = 20;
    private static final int TEXT_LINE_HEIGHT = 9;
    private static final int FOOTER_HEIGHT = 32;
    private static final long FADE_MILLIS = 180L;
    private static final int DIVIDER = 0xFF3D4452;
    private static final int ACCENT = ZaynrTheme.ACCENT;
    private static final int TEXT = ZaynrTheme.TEXT;
    private static final int MUTED = ZaynrTheme.MUTED;
    private static final int BREADCRUMB = ZaynrTheme.INFO;
    private static final int DANGER = 0xFFE05555;

    private MenuModel model;
    private EditBox inputBox;
    private MultiLineEditBox inputArea;
    private Button submitInputButton;
    private final Map<String, String> selectValues = new LinkedHashMap<>();
    /** Current value of every field of a form screen (text, toggle, slider, dropdown), kept across rebuilds. */
    private final Map<String, String> formValues = new LinkedHashMap<>();
    private final List<EditBox> formBoxes = new ArrayList<>();
    private final List<EntryButton> entries = new ArrayList<>();
    private final long openedAt = Util.getMillis();
    private int scrollRow;
    private Layout layout;
    /** What the player has typed in a live search box; null until they type. */
    private String liveQuery;
    private int livePage;
    private int liveCursor;

    public ZaynrMenuScreen(MenuModel model) {
        super(model != null ? Component.translatable("zaynr.menu.dynamic_title", model.getTitle()) : Component.translatable("zaynr.menu.default_title"));
        this.model = model != null ? model : new MenuModel("empty", Component.translatable("zaynr.menu.default_title").getString(), 3);
    }

    public MenuModel getModel() {
        return this.model;
    }

    public void updateModel(MenuModel updated) {
        if (updated != null) {
            this.model = updated;
            this.liveQuery = null;
            this.livePage = 0;
            this.rebuildWidgets();
        }
    }

    private static Component serverLabel(String fromServer, String key) {
        return fromServer == null || fromServer.isEmpty() ? Component.translatable(key)
            : Component.translatable("zaynr.menu.item_header", fromServer);
    }

    private boolean hasInput() {
        String inputKey = this.model.getProperties().get("inputKey");
        return inputKey != null && !inputKey.isBlank();
    }

    public static Component resolveInputLabel(String labelText) {
        if (labelText == null || labelText.isBlank()) {
            return Component.translatable("zaynr.menu.input_hint");
        }
        String trimmed = labelText.trim();
        if (trimmed.startsWith("zaynr.") && Language.getInstance().has(trimmed)) {
            return Component.translatable(trimmed);
        }
        return Component.translatable("zaynr.menu.input_label", trimmed);
    }

    public record Layout(int cardX, int cardY, int cardWidth, int cardHeight, int columns, int buttonWidth,
                         int bodyY, int dividerY, int fieldsY, int buttonsY, int visibleRows, int totalRows, int footerY) {
    }

    public static int columnsFor(int entryCount) {
        return entryCount > 4 ? 2 : 1;
    }

    /** Visible input lines the server asks for: {@code inputLines}, 1 (a plain field) when absent or invalid. */
    public static int inputLines(String property) {
        if (property == null) {
            return 1;
        }
        try {
            return Math.clamp(Integer.parseInt(property.trim()), 1, MAX_INPUT_LINES);
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    /** Height of the text field: one button row, or a text area that takes at most a third of the screen. */
    public static int inputHeight(int lines, int screenHeight) {
        if (lines <= 1) {
            return BUTTON_HEIGHT;
        }
        int wanted = lines * TEXT_LINE_HEIGHT + 8;
        return Math.min(wanted, Math.max(44, screenHeight / 3));
    }

    public static Layout computeLayout(int screenWidth, int screenHeight, int bodyLines, int selectCount, boolean input, int entryCount) {
        return computeLayout(screenWidth, screenHeight, bodyLines, selectCount, input ? BUTTON_HEIGHT : 0, entryCount);
    }

    /** {@code fieldHeight} is the height of the text input, 0 when the screen has none. */
    public static Layout computeLayout(int screenWidth, int screenHeight, int bodyLines, int selectCount, int fieldHeight, int entryCount) {
        return computeLayout(screenWidth, screenHeight, bodyLines, selectCount, fieldHeight, entryCount, columnsFor(entryCount), 0, 0);
    }

    /** True when a button needing {@code need} pixels cannot show its label in one column of a multi column menu. */
    public static boolean spansRow(int need, int screenWidth, int columns) {
        return columns > 1 && need > (Math.min(screenWidth - 16, dev.zellys.zaynr.config.ZaynrConfig.menuWidth()) - 2 * SIDE_PADDING - (columns - 1) * COLUMN_GAP) / columns;
    }

    /**
     * The card has one fixed size on every screen; a button too wide for its column takes a whole row instead
     * ({@link #spansRow}). {@code buttonNeed} and {@code spanNeed} are kept for the callers that measure labels.
     */
    public static Layout computeLayout(int screenWidth, int screenHeight, int bodyLines, int selectCount, int fieldHeight,
                                       int entryCount, int columns, int buttonNeed, int spanNeed) {
        int cardWidth = Math.min(screenWidth - 16, dev.zellys.zaynr.config.ZaynrConfig.menuWidth());
        int buttonWidth = (cardWidth - 2 * SIDE_PADDING - (columns - 1) * COLUMN_GAP) / columns;
        int totalRows = (entryCount + columns - 1) / columns;
        int header = 24 + bodyLines * BODY_LINE_STEP + 6;
        int fields = selectCount * SELECT_STEP + (fieldHeight > 0 ? fieldHeight + INPUT_STEP - BUTTON_HEIGHT : 0);
        int fixed = header + 4 + fields + 4 + FOOTER_HEIGHT;
        int maxHeight = screenHeight - 12;
        int cardHeight = Math.min(maxHeight, dev.zellys.zaynr.config.ZaynrConfig.menuHeight());
        int visibleRows = totalRows == 0 ? 0 : Math.max(1, Math.min(totalRows, (cardHeight - fixed) / ROW_STEP));
        int cardX = (screenWidth - cardWidth) / 2;
        int cardY = Math.max(6, (screenHeight - cardHeight) / 2);
        int fieldsY = cardY + header + 4;
        return new Layout(cardX, cardY, cardWidth, cardHeight, columns, buttonWidth, cardY + 24, cardY + header - 3,
            fieldsY, fieldsY + fields, visibleRows, totalRows, cardY + cardHeight - 26);
    }

    private List<FormattedCharSequence> wrappedBody(int width) {
        List<String> lines = this.model.getBody();
        if (lines == null || lines.isEmpty() || this.font == null) {
            return List.of();
        }
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (String line : lines) {
            wrapped.addAll(this.font.split(FormattedText.of(line), width));
        }
        return wrapped;
    }

    private static String role(MenuItem item) {
        return item.getProperties().getOrDefault("role", "");
    }

    /** Search text as the server normalizes it: lower case, no accents, key punctuation as spaces. */
    public static String normalizeSearch(String text) {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
            .toLowerCase(java.util.Locale.ROOT).replaceAll("[\\s_\\-.:|\u203a]+", " ").trim();
    }

    /** The hidden results whose searchable text holds every typed word, in menu order. */
    public static List<MenuItem> liveMatches(List<MenuItem> items, String query) {
        String needle = normalizeSearch(query);
        if (needle.isEmpty()) {
            return List.of();
        }
        String[] words = needle.split(" ");
        return items.stream().filter(item -> {
            String haystack = item.getProperties().get("live");
            return haystack != null && java.util.Arrays.stream(words).allMatch(haystack::contains);
        }).sorted(Comparator.comparingInt(MenuItem::getSlot)).toList();
    }

    private int intProperty(String key, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(this.model.getProperties().getOrDefault(key, "")));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** True while the typed text is long enough to replace the screen's buttons with matching results. */
    private boolean filtering() {
        return "true".equals(this.model.getProperties().get("liveSearch")) && this.liveQuery != null
            && this.liveQuery.trim().length() >= intProperty("liveMinChars", 2);
    }

    private List<MenuItem> allItems() {
        return this.model.getItems().stream()
            .filter(item -> item.getTitle() != null && !item.getTitle().isBlank())
            .filter(item -> !item.getProperties().containsKey("live"))
            .sorted(Comparator.comparingInt(MenuItem::getSlot))
            .toList();
    }

    private List<MenuItem> actionItems() {
        return allItems().stream()
            .filter(item -> !role(item).equals("prev") && !role(item).equals("next") && !role(item).equals("home"))
            .toList();
    }

    /** Stable order: everything else first, destructive ("danger") buttons last. */
    public static List<MenuItem> dangerLast(List<MenuItem> items) {
        List<MenuItem> out = new ArrayList<>(items.stream().filter(i -> !role(i).equals("danger")).toList());
        out.addAll(items.stream().filter(i -> role(i).equals("danger")).toList());
        return out;
    }

    private MenuItem navItem(String role) {
        return allItems().stream().filter(item -> role(item).equals(role)).findFirst().orElse(null);
    }

    public static List<MenuItem> gridSlots(List<MenuItem> items, int columns) {
        return gridSlots(items, columns, item -> false);
    }

    /** Row layout of the buttons: section titles and {@code wide} items take a whole row, null slots pad rows. */
    public static List<MenuItem> gridSlots(List<MenuItem> items, int columns, Predicate<MenuItem> wide) {
        List<MenuItem> slots = new ArrayList<>();
        boolean padded = false;
        for (MenuItem item : items) {
            String role = role(item);
            boolean bulk = role.equals("bulk");
            boolean section = role.equals("section");
            boolean fullRow = section || wide.test(item);
            if ((!bulk || section) && !padded && !slots.isEmpty() || fullRow) {
                while (slots.size() % columns != 0) {
                    slots.add(null);
                }
            }
            slots.add(item);
            if (fullRow) {
                for (int i = 1; i < columns; i++) {
                    slots.add(null);
                }
            }
            if (section) {
                padded = false;
            } else if (!bulk) {
                padded = true;
            }
        }
        return slots;
    }

    /** Columns the button at {@code index} covers: the last one of a row takes the empty cells after it. */
    public static int span(List<MenuItem> slots, int index, int columns) {
        int span = 1;
        while ((index + span) % columns != 0 && (index + span >= slots.size() || slots.get(index + span) == null)) {
            span++;
        }
        return span;
    }

    public record SelectOption(String id, String label) {
    }

    public record Select(String key, String label, List<SelectOption> options, String initial) {
    }

    /** One field of a form screen the server sends in the {@code fields} property: text, toggle, slider or dropdown. */
    public record FormField(String key, String type, String label, String initial, int maxLength,
                            double min, double max, double step, List<SelectOption> options) {
    }

    /** Fields of a form screen, in order; malformed entries are skipped and a missing property gives none. */
    public static List<FormField> parseFields(Map<String, String> properties) {
        String raw = properties.get("fields");
        List<FormField> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        try {
            for (com.google.gson.JsonElement element : com.google.gson.JsonParser.parseString(raw).getAsJsonArray()) {
                com.google.gson.JsonObject o = element.getAsJsonObject();
                String type = o.has("type") ? o.get("type").getAsString() : "text";
                if (!o.has("key") || !List.of("text", "toggle", "slider", "dropdown").contains(type)) {
                    continue;
                }
                List<SelectOption> options = new ArrayList<>();
                if (o.has("options")) {
                    for (com.google.gson.JsonElement opt : o.getAsJsonArray("options")) {
                        com.google.gson.JsonObject oo = opt.getAsJsonObject();
                        options.add(new SelectOption(oo.get("id").getAsString(), oo.get("label").getAsString()));
                    }
                }
                if (type.equals("dropdown") && options.isEmpty()) {
                    continue;
                }
                double min = o.has("min") ? o.get("min").getAsDouble() : 0;
                double max = o.has("max") ? o.get("max").getAsDouble() : 1;
                if (max < min) {
                    continue;
                }
                double step = o.has("step") && o.get("step").getAsDouble() > 0 ? o.get("step").getAsDouble() : 1;
                String key = o.get("key").getAsString();
                String initial = o.has("initial") ? o.get("initial").getAsString() : (options.isEmpty() ? "" : options.get(0).id());
                int maxLength = o.has("maxLength") ? Math.clamp(o.get("maxLength").getAsInt(), 1, 256) : 64;
                result.add(new FormField(key, type, o.has("label") ? o.get("label").getAsString() : key, initial, maxLength, min, max, step, options));
            }
        } catch (RuntimeException malformed) {
            return new ArrayList<>();
        }
        return result;
    }

    /** Slider value as sent to the server: snapped to the step and clamped, without a trailing ".0" for whole steps. */
    public static String sliderValue(FormField field, double fraction) {
        double raw = field.min() + Math.clamp(fraction, 0.0, 1.0) * (field.max() - field.min());
        double snapped = field.min() + Math.round((raw - field.min()) / field.step()) * field.step();
        snapped = Math.clamp(snapped, field.min(), field.max());
        return snapped == Math.rint(snapped) ? Long.toString(Math.round(snapped)) : Double.toString(Math.round(snapped * 1000.0) / 1000.0);
    }

    public static List<Select> parseSelects(Map<String, String> properties) {
        String keys = properties.get("selectKeys");
        List<Select> result = new ArrayList<>();
        if (keys == null || keys.isBlank()) {
            return result;
        }
        for (String key : keys.split(",")) {
            List<SelectOption> options = new ArrayList<>();
            try {
                com.google.gson.JsonArray array = com.google.gson.JsonParser.parseString(
                    properties.getOrDefault("select." + key + ".options", "[]")).getAsJsonArray();
                for (com.google.gson.JsonElement element : array) {
                    com.google.gson.JsonObject object = element.getAsJsonObject();
                    options.add(new SelectOption(object.get("id").getAsString(), object.get("label").getAsString()));
                }
            } catch (RuntimeException malformed) {
                continue;
            }
            if (!options.isEmpty()) {
                result.add(new Select(key, properties.getOrDefault("select." + key + ".label", key), options,
                    properties.getOrDefault("select." + key + ".initial", options.get(0).id())));
            }
        }
        return result;
    }

    private List<Select> selects() {
        return parseSelects(this.model.getProperties());
    }

    private static Component selectMessage(Select select, String id) {
        String label = select.options().stream().filter(o -> o.id().equals(id)).map(SelectOption::label).findFirst().orElse(id);
        return Component.translatable("zaynr.menu.select_value", select.label(), label);
    }

    private static String nextId(Select select, String current, int step) {
        List<SelectOption> options = select.options();
        int index = 0;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).id().equals(current)) {
                index = i;
            }
        }
        return options.get(Math.floorMod(index + step, options.size())).id();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fillGradient(0, 0, this.width, this.height, 0xC0020814, 0xD0020814);
    }

    @Override
    protected void init() {
        super.init();
        this.inputBox = null;
        this.inputArea = null;
        this.submitInputButton = null;
        this.entries.clear();

        List<MenuItem> matches = filtering() ? liveMatches(this.model.getItems(), this.liveQuery) : List.of();
        int pageSize = intProperty("livePageSize", 12);
        int livePages = Math.max(1, (matches.size() + pageSize - 1) / pageSize);
        this.livePage = Math.clamp(this.livePage, 0, livePages - 1);
        List<MenuItem> items = filtering()
            ? matches.subList(this.livePage * pageSize, Math.min(matches.size(), (this.livePage + 1) * pageSize))
            : dangerLast(actionItems());
        int columns = columnsFor(items.size());
        Predicate<MenuItem> wide = item -> !role(item).equals("section") && spansRow(buttonNeed(item), this.width, columns);
        int buttonNeed = items.stream().filter(item -> !role(item).equals("section") && !wide.test(item))
            .mapToInt(this::buttonNeed).max().orElse(0);
        int spanNeed = items.stream().filter(wide).mapToInt(this::buttonNeed).max().orElse(0);
        List<MenuItem> slotItems = gridSlots(items, columns, wide);
        if (filtering() && slotItems.isEmpty()) {
            slotItems = new ArrayList<>(java.util.Collections.nCopies(columns, (MenuItem) null));
        }
        List<Select> currentSelects = selects();
        int lines = inputLines(this.model.getProperties().get("inputLines"));
        int fieldHeight = hasInput() ? inputHeight(lines, this.height) : 0;
        int bodyWidth = computeLayout(this.width, this.height, 0, 0, 0, slotItems.size(), columns, buttonNeed, spanNeed).cardWidth()
            - 2 * SIDE_PADDING;
        List<FormField> formFields = parseFields(this.model.getProperties());
        this.formBoxes.clear();
        this.layout = computeLayout(this.width, this.height, wrappedBody(bodyWidth).size(),
            currentSelects.size() + (formFields.isEmpty() ? 0 : formFields.size() + 1), fieldHeight,
            slotItems.size(), columns, buttonNeed, spanNeed);
        Layout l = this.layout;
        this.scrollRow = Math.clamp(this.scrollRow, 0, Math.max(0, l.totalRows() - l.visibleRows()));

        int fieldY = l.fieldsY();
        this.selectValues.keySet().retainAll(currentSelects.stream().map(Select::key).toList());
        for (Select select : currentSelects) {
            String value = this.selectValues.containsKey(select.key()) ? this.selectValues.get(select.key()) : select.initial();
            if (select.options().stream().noneMatch(o -> o.id().equals(value))) {
                this.selectValues.put(select.key(), select.options().get(0).id());
            } else {
                this.selectValues.put(select.key(), value);
            }
            EntryButton cycle = new EntryButton(null, ItemStack.EMPTY, selectMessage(select, this.selectValues.get(select.key())),
                l.cardWidth() - 2 * SIDE_PADDING, button -> {
                    String next = nextId(select, this.selectValues.get(select.key()), InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) ? -1 : 1);
                    this.selectValues.put(select.key(), next);
                    button.setMessage(selectMessage(select, next));
                });
            cycle.setPosition(l.cardX() + SIDE_PADDING, fieldY);
            cycle.setTooltip(Tooltip.create(Component.translatable("zaynr.menu.select_tip")));
            this.addRenderableWidget(cycle);
            fieldY += SELECT_STEP;
        }
        if (!formFields.isEmpty()) {
            int formWidth = l.cardWidth() - 2 * SIDE_PADDING;
            int labelWidth = Math.min(150, formWidth * 2 / 5);
            this.formValues.keySet().retainAll(formFields.stream().map(FormField::key).toList());
            for (FormField field : formFields) {
                this.formValues.putIfAbsent(field.key(), field.initial());
                int x = l.cardX() + SIDE_PADDING;
                switch (field.type()) {
                    case "text" -> {
                        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(
                            x, fieldY + 6, labelWidth - 4, 9, HexText.of(field.label()), this.font));
                        EditBox box = new EditBox(this.font, x + labelWidth, fieldY, formWidth - labelWidth, BUTTON_HEIGHT, HexText.of(field.label()));
                        box.setMaxLength(field.maxLength());
                        box.setValue(this.formValues.get(field.key()));
                        box.setResponder(typed -> this.formValues.put(field.key(), typed));
                        this.formBoxes.add(box);
                        this.addRenderableWidget(box);
                    }
                    case "toggle" -> {
                        EntryButton toggle = new EntryButton(null, ItemStack.EMPTY, formToggleLabel(field, this.formValues.get(field.key())), formWidth, button -> {
                            boolean now = !"true".equals(this.formValues.get(field.key()));
                            this.formValues.put(field.key(), Boolean.toString(now));
                            button.setMessage(formToggleLabel(field, Boolean.toString(now)));
                        });
                        toggle.setPosition(x, fieldY);
                        this.addRenderableWidget(toggle);
                    }
                    case "dropdown" -> {
                        Select select = new Select(field.key(), field.label(), field.options(), field.initial());
                        if (select.options().stream().noneMatch(o -> o.id().equals(this.formValues.get(field.key())))) {
                            this.formValues.put(field.key(), select.options().get(0).id());
                        }
                        EntryButton cycle = new EntryButton(null, ItemStack.EMPTY, selectMessage(select, this.formValues.get(field.key())), formWidth, button -> {
                            String next = nextId(select, this.formValues.get(field.key()), InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) ? -1 : 1);
                            this.formValues.put(field.key(), next);
                            button.setMessage(selectMessage(select, next));
                        });
                        cycle.setPosition(x, fieldY);
                        cycle.setTooltip(Tooltip.create(Component.translatable("zaynr.menu.select_tip")));
                        this.addRenderableWidget(cycle);
                    }
                    default -> {
                        double start = parseDoubleOr(this.formValues.get(field.key()), field.min());
                        FormSlider slider = new FormSlider(x, fieldY, formWidth, field, (start - field.min()) / Math.max(1e-9, field.max() - field.min()),
                            value -> this.formValues.put(field.key(), value));
                        this.addRenderableWidget(slider);
                    }
                }
                fieldY += SELECT_STEP;
            }
            EntryButton submit = new EntryButton(null, ItemStack.EMPTY,
                serverLabel(this.model.getProperties().getOrDefault("inputConfirmLabel", ""), "zaynr.menu.input_submit"),
                formWidth, button -> submitForm(formFields));
            submit.setPosition(l.cardX() + SIDE_PADDING, fieldY);
            this.addRenderableWidget(submit);
            if (!this.formBoxes.isEmpty()) {
                this.setInitialFocus(this.formBoxes.get(0));
            }
        }
        if (hasInput()) {
            int submitWidth = 58;
            int fieldWidth = l.cardWidth() - 2 * SIDE_PADDING - submitWidth - 6;
            int fieldX = l.cardX() + SIDE_PADDING;
            Component labelComp = resolveInputLabel(this.model.getProperties().get("inputLabel"));
            int maxLength = 64;
            String maxLenProp = this.model.getProperties().get("inputMaxLength");
            if (maxLenProp != null) {
                try {
                    maxLength = Math.clamp(Integer.parseInt(maxLenProp), 1, lines > 1 ? 4096 : 256);
                } catch (NumberFormatException ignored) {
                }
            }
            String initialValue = this.model.getProperties().getOrDefault("inputInitialValue", "");
            if (lines > 1) {
                // Enter adds a new line here; only the submit button sends the text.
                this.inputArea = MultiLineEditBox.builder().setX(fieldX).setY(fieldY).setPlaceholder(labelComp)
                    .build(this.font, fieldWidth, fieldHeight, labelComp);
                this.inputArea.setCharacterLimit(maxLength);
                this.inputArea.setLineLimit(lines);
                this.inputArea.setValue(initialValue, true);
                this.addRenderableWidget(this.inputArea);
            } else {
                this.inputBox = new EditBox(this.font, fieldX, fieldY, fieldWidth, BUTTON_HEIGHT, labelComp);
                this.inputBox.setMaxLength(maxLength);
                if (!initialValue.isEmpty()) {
                    this.inputBox.setValue(initialValue);
                }
                this.inputBox.setHint(labelComp);
                if ("true".equals(this.model.getProperties().get("liveSearch"))) {
                    if (this.liveQuery != null) {
                        this.inputBox.setValue(this.liveQuery);
                        this.inputBox.setCursorPosition(this.liveCursor);
                        this.inputBox.setHighlightPos(this.liveCursor);
                    }
                    this.inputBox.setResponder(typed -> {
                        if (typed.equals(this.liveQuery)) {
                            return;
                        }
                        this.liveQuery = typed;
                        this.liveCursor = this.inputBox.getCursorPosition();
                        this.livePage = 0;
                        this.scrollRow = 0;
                        this.rebuildWidgets();
                    });
                }
                this.addRenderableWidget(this.inputBox);
            }
            this.submitInputButton = new EntryButton(null, ItemStack.EMPTY, serverLabel(this.model.getProperties().getOrDefault("inputConfirmLabel", ""), "zaynr.menu.input_submit"), submitWidth, button -> submitInput());
            this.submitInputButton.setPosition(fieldX + fieldWidth + 6, fieldY);
            this.addRenderableWidget(this.submitInputButton);
            this.setInitialFocus(this.inputArea != null ? this.inputArea : this.inputBox);
        }

        for (int index = 0; index < slotItems.size(); index++) {
            MenuItem item = slotItems.get(index);
            if (item == null) {
                this.entries.add(null);
                continue;
            }
            EntryButton entry = new EntryButton(item, resolveItemStack(item), Component.translatable("zaynr.menu.item_header", item.getTitle()),
                spanWidth(l, span(slotItems, index, l.columns())), button -> sendItemAction(item, "LEFT"));
            if (role(item).equals("section")) {
                entry.active = false;
                this.entries.add(entry);
                this.addRenderableWidget(entry);
                continue;
            }
            List<String> tip = new ArrayList<>();
            if (this.font.width(item.getTitle()) > entry.getWidth() - (entry.icon.isEmpty() ? 12 : 30)) {
                tip.add(item.getTitle());
            }
            tip.addAll(item.getLore());
            if (!tip.isEmpty()) {
                entry.setTooltip(Tooltip.create(Component.translatable("zaynr.menu.item_lore", HexText.of(String.join("\n", tip)))));
            }
            this.entries.add(entry);
            this.addRenderableWidget(entry);
        }
        placeEntries();

        addFooter(l);
    }

    /** Footer row, the same on every screen: Prev | Back-or-Close | Next, arrows greyed when there is no page. */
    private void addFooter(Layout l) {
        int footerY = l.footerY();
        boolean live = filtering();
        int pageSize = intProperty("livePageSize", 12);
        int livePages = live ? Math.max(1, (liveMatches(this.model.getItems(), this.liveQuery).size() + pageSize - 1) / pageSize) : 1;
        MenuItem prev = navItem("prev");
        MenuItem next = navItem("next");

        Component backLabel = serverLabel(this.model.getBackLabel(), "gui.back");
        int backWidth = Math.clamp(this.font.width(backLabel) + 24, 72, 150);
        int arrowWidth = Math.max(56, Math.max(this.font.width(Component.translatable("zaynr.menu.prev_arrow")),
            this.font.width(Component.translatable("zaynr.menu.next_arrow"))) + 22);
        int total = 2 * arrowWidth + backWidth + 2 * COLUMN_GAP;
        int x = l.cardX() + (l.cardWidth() - total) / 2;

        EntryButton prevBtn = new EntryButton(prev, ItemStack.EMPTY, Component.translatable("zaynr.menu.prev_arrow"), arrowWidth, b -> {
            if (live) {
                this.livePage--;
                this.scrollRow = 0;
                this.rebuildWidgets();
            } else if (prev != null) {
                sendItemAction(prev, "LEFT");
            }
        });
        prevBtn.active = live ? this.livePage > 0 : prev != null && !"true".equals(prev.getProperties().get("disabled"));
        prevBtn.setPosition(x, footerY);
        this.addRenderableWidget(prevBtn);

        EntryButton backBtn = new EntryButton(null, ItemStack.EMPTY, backLabel, backWidth, button -> {
            String backId = this.model.getBackActionId().isEmpty() ? "back" : this.model.getBackActionId();
            ZaynrUiManager.sendAction(this.model.getMenuId(), backId, -1, "LEFT", this.model.getProperties());
        });
        backBtn.setPosition(x + arrowWidth + COLUMN_GAP, footerY);
        this.addRenderableWidget(backBtn);

        EntryButton nextBtn = new EntryButton(next, ItemStack.EMPTY, Component.translatable("zaynr.menu.next_arrow"), arrowWidth, b -> {
            if (live) {
                this.livePage++;
                this.scrollRow = 0;
                this.rebuildWidgets();
            } else if (next != null) {
                sendItemAction(next, "LEFT");
            }
        });
        nextBtn.active = live ? this.livePage < livePages - 1 : next != null && !"true".equals(next.getProperties().get("disabled"));
        nextBtn.setPosition(x + arrowWidth + backWidth + 2 * COLUMN_GAP, footerY);
        this.addRenderableWidget(nextBtn);

        // The switch to the vanilla menu lives in the title bar's corner, not in the footer, so labels never get pushed off.
        Component vanillaLabel = serverLabel(this.model.getVanillaLabel(), "zaynr.menu.vanilla_short");
        int vanillaWidth = this.font.width(vanillaLabel) + 14;
        EntryButton vanillaBtn = new EntryButton(null, ItemStack.EMPTY, vanillaLabel, vanillaWidth, button -> {
            ZaynrConfig.get().menu.mode = "vanilla";
            ZaynrConfig.save();
            ZaynrUiManager.sendMenuMode();
            ZaynrUiManager.sendAction(this.model.getMenuId(), "__reopen", -1, "LEFT", Map.of());
            ZaynrMenuScreen.super.onClose();
        });
        vanillaBtn.setHeight(14);
        vanillaBtn.setPosition(l.cardX() + l.cardWidth() - vanillaWidth - 8, l.cardY() + 6);
        vanillaBtn.setTooltip(Tooltip.create(Component.translatable("zaynr.menu.vanilla_toggle")));
        this.addRenderableWidget(vanillaBtn);

        if (live && this.liveQuery != null && liveMatches(this.model.getItems(), this.liveQuery).isEmpty()) {
            EntryButton none = new EntryButton(null, ItemStack.EMPTY,
                Component.translatable("zaynr.menu.item_header", this.model.getProperties().getOrDefault("liveEmpty", "")),
                l.cardWidth() - 2 * SIDE_PADDING, button -> { });
            none.active = false;
            none.setPosition(l.cardX() + SIDE_PADDING, l.buttonsY());
            this.addRenderableWidget(none);
        }
    }

    private static double parseDoubleOr(String text, double fallback) {
        try {
            return text == null ? fallback : Double.parseDouble(text);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static Component formToggleLabel(FormField field, String value) {
        return Component.translatable("zaynr.menu.select_value", HexText.of(field.label()),
            Component.translatable("true".equals(value) ? "zaynr.menu.form_on" : "zaynr.menu.form_off"));
    }

    private void submitForm(List<FormField> fields) {
        Map<String, String> values = new LinkedHashMap<>();
        for (FormField field : fields) {
            values.put(field.key(), this.formValues.getOrDefault(field.key(), field.initial()));
        }
        ZaynrUiManager.sendAction(this.model.getMenuId(), "submit_form", -1, "SUBMIT", values);
        ZaynrTheme.click();
    }

    /** Slider of a form field: snaps to the field's step and keeps its label with the current value. */
    private static final class FormSlider extends net.minecraft.client.gui.components.AbstractSliderButton {
        private final FormField field;
        private final java.util.function.Consumer<String> onValue;

        FormSlider(int x, int y, int width, FormField field, double fraction, java.util.function.Consumer<String> onValue) {
            super(x, y, width, BUTTON_HEIGHT, Component.empty(), Math.clamp(fraction, 0.0, 1.0));
            this.field = field;
            this.onValue = onValue;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable("zaynr.menu.select_value", HexText.of(this.field.label()), sliderValue(this.field, this.value)));
        }

        @Override
        protected void applyValue() {
            this.onValue.accept(sliderValue(this.field, this.value));
        }
    }

    /** Pixels a button needs to draw the item's title whole: the icon and margins take 30, or 12 without one. */
    private int buttonNeed(MenuItem item) {
        return this.font.width(item.getTitle()) + (resolveItemStack(item).isEmpty() ? 14 : 32);
    }

    private static int spanWidth(Layout l, int span) {
        return span >= l.columns() ? l.cardWidth() - 2 * SIDE_PADDING : span * l.buttonWidth() + (span - 1) * COLUMN_GAP;
    }

    private void placeEntries() {
        Layout l = this.layout;
        for (int index = 0; index < this.entries.size(); index++) {
            int row = index / l.columns() - this.scrollRow;
            int column = index % l.columns();
            EntryButton entry = this.entries.get(index);
            if (entry == null) {
                continue;
            }
            entry.visible = row >= 0 && row < l.visibleRows();
            if (entry.item != null && role(entry.item).equals("section")) {
                entry.setWidth(l.cardWidth() - 2 * SIDE_PADDING);
            }
            entry.setX(l.cardX() + SIDE_PADDING + column * (l.buttonWidth() + COLUMN_GAP));
            entry.setY(l.buttonsY() + Math.max(0, row) * ROW_STEP);
        }
    }

    private void sendItemAction(MenuItem item, String clickType) {
        if (item.getActionId().isEmpty()) {
            return;
        }
        Map<String, String> values = new LinkedHashMap<>(item.getProperties());
        values.putAll(this.selectValues);
        ZaynrUiManager.sendAction(this.model.getMenuId(), item.getActionId(), item.getSlot(), clickType, values);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        Layout l = this.layout;
        if (l != null && l.totalRows() > l.visibleRows()) {
            int next = Math.clamp(this.scrollRow - (int) Math.signum(verticalAmount), 0, l.totalRows() - l.visibleRows());
            if (next != this.scrollRow) {
                this.scrollRow = next;
                placeEntries();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public static float fadeProgress(long elapsedMillis) {
        return Easing.easeOutCubic(Easing.clamp(elapsedMillis / (float) FADE_MILLIS, 0f, 1f));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Layout l = this.layout;
        float fade = fadeProgress(Util.getMillis() - this.openedAt);
        int lift = Math.round((1f - fade) * 6f);
        int cardY = l.cardY() + lift;

        extractor.fill(l.cardX() - 4, cardY - 4, l.cardX() + l.cardWidth() + 4, cardY + l.cardHeight() + 4, 0x66000000);
        dev.zellys.zaynr.gui.DialogThemeRenderer.window(extractor, l.cardX(), cardY, l.cardWidth(), l.cardHeight(), cardY + 22);

        int alpha = Math.max(4, Math.round(fade * 255f)) << 24;
        extractor.centeredText(this.font, this.model.getTitle(), l.cardX() + l.cardWidth() / 2, cardY + 10, alpha | ACCENT);
        int bodyY = l.bodyY() + lift;
        boolean first = true;
        for (FormattedCharSequence line : wrappedBody(l.cardWidth() - 2 * SIDE_PADDING)) {
            extractor.text(this.font, line, l.cardX() + l.cardWidth() / 2 - this.font.width(line) / 2, bodyY, alpha | (first ? BREADCRUMB : MUTED), false);
            first = false;
            bodyY += BODY_LINE_STEP;
        }
        extractor.fill(l.cardX() + 12, l.dividerY() + lift, l.cardX() + l.cardWidth() - 12, l.dividerY() + lift + 1, DIVIDER);
        int footerLineY = l.cardY() + l.cardHeight() - 32 + lift;
        extractor.fill(l.cardX() + 12, footerLineY, l.cardX() + l.cardWidth() - 12, footerLineY + 1, DIVIDER);

        if (l.totalRows() > l.visibleRows()) {
            int trackTop = l.buttonsY();
            int trackHeight = l.visibleRows() * ROW_STEP - 4;
            int thumbHeight = Math.max(8, trackHeight * l.visibleRows() / l.totalRows());
            int thumbTop = trackTop + (trackHeight - thumbHeight) * this.scrollRow / Math.max(1, l.totalRows() - l.visibleRows());
            int trackX = l.cardX() + l.cardWidth() - 8;
            extractor.fill(trackX, trackTop, trackX + 2, trackTop + trackHeight, 0xFF1C2029);
            extractor.fill(trackX, thumbTop, trackX + 2, thumbTop + thumbHeight, 0xFF000000 | ACCENT);
        }

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    private void submitInput() {
        if (this.inputBox == null && this.inputArea == null) {
            return;
        }
        String value = this.inputArea != null ? this.inputArea.getValue() : this.inputBox.getValue();
        ZaynrUiManager.sendAction(this.model.getMenuId(), "submit_input", -1, "SUBMIT", Map.of("value", value));
        ZaynrTheme.click();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if ((event.key() == 257 || event.key() == 335) && this.inputBox != null && this.inputBox.isFocused()) {
            submitInput();
            return true;
        }
        if ((event.key() == 257 || event.key() == 335) && this.formBoxes.stream().anyMatch(EditBox::isFocused)) {
            submitForm(parseFields(this.model.getProperties()));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) {
            for (EntryButton entry : this.entries) {
                if (entry != null && entry.visible && entry.item != null && entry.isMouseOver(event.x(), event.y())) {
                    sendItemAction(entry.item, "RIGHT");
                    ZaynrTheme.click();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        ZaynrUiManager.sendClose(this.model.getMenuId());
        super.onClose();
    }

    public static int lerpColor(int from, int to, float t) {
        int a = Math.round(((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
        int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    static final class EntryButton extends Button {
        private final MenuItem item;
        private final ItemStack icon;
        private float hover;
        private long lastFrame;

        EntryButton(MenuItem item, ItemStack icon, Component label, int width, Button.OnPress onPress) {
            super(0, 0, width, BUTTON_HEIGHT, label, onPress, DEFAULT_NARRATION);
            this.item = item;
            this.icon = icon;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
            long now = Util.getMillis();
            float delta = this.lastFrame == 0L ? 0f : Math.min(0.1f, (now - this.lastFrame) / 1000f);
            this.lastFrame = now;
            this.hover = Easing.exponentialDecay(this.hover, this.isHoveredOrFocused() ? 1f : 0f, 18f, delta);

            int x = this.getX();
            int y = this.getY();
            boolean danger = this.item != null && "danger".equals(role(this.item));
            boolean bulk = this.item != null && "bulk".equals(role(this.item));
            Font font = Minecraft.getInstance().font;
            String label = this.getMessage().getString();
            if (this.item != null && "section".equals(role(this.item))) {
                int ty = y + (this.height - 8) / 2;
                int tw = font.width(label);
                extractor.text(font, HexText.of(label), x + 2, ty, 0xFF000000 | ACCENT, false);
                extractor.fill(x + tw + 8, y + this.height / 2, x + this.width, y + this.height / 2 + 1, DIVIDER);
                return;
            }
            int accent = danger ? DANGER : bulk ? 0xE6B450 : ACCENT;
            extractor.fill(x, y, x + this.width, y + this.height, lerpColor(danger ? 0xFF241518 : bulk ? 0xFF2A2415 : 0xFF161A23, danger ? 0xFF3A1E24 : bulk ? 0xFF3D3320 : 0xFF232B3A, this.hover));
            extractor.outline(x, y, this.width, this.height, lerpColor(danger ? 0xFF5A2A30 : bulk ? 0xFF6B5A2A : 0xFF2C3240, 0xFF000000 | accent, this.hover));
            int bar = Math.round(this.hover * 2f);
            if (bar > 0) {
                extractor.fill(x + 1, y + 1, x + 1 + bar, y + this.height - 1, 0xFF000000 | accent);
            }

            boolean hasIcon = !this.icon.isEmpty();
            if (hasIcon) {
                extractor.item(this.icon, x + 4, y + 2);
            }
            int textLeft = x + (hasIcon ? 24 : 6);
            int textWidth = x + this.width - 6 - textLeft;
            if (font.width(label) > textWidth) {
                label = font.plainSubstrByWidth(label, textWidth - font.width("...")) + "...";
            }
            int base = !this.active ? 0xFF6B7280 : danger ? lerpColor(0xFFFF7B7B, 0xFFFFFFFF, this.hover) : lerpColor(0xFF000000 | TEXT, 0xFFFFFFFF, this.hover);
            int textX = hasIcon ? textLeft : x + (this.width - font.width(label)) / 2;
            int ty = y + (this.height - 8) / 2;
            int stateColor = 0;
            String body = label;
            if (this.active && !danger) {
                if (label.startsWith("✔") || label.startsWith("✓") || label.startsWith("●")) {
                    stateColor = 0xFF55E07A;
                } else if (label.startsWith("✖") || label.startsWith("✗") || label.startsWith("○") || label.startsWith("✕")) {
                    stateColor = 0xFFE05555;
                }
            }
            if (stateColor != 0 && label.length() > 1) {
                String mark = label.substring(0, 1);
                extractor.text(font, mark, textX, ty, stateColor, false);
                textX += font.width(mark);
                body = label.substring(1);
                if (stateColor == 0xFFE05555) {
                    base = lerpColor(0xFFB9A0A0, 0xFFFFFFFF, this.hover);
                }
            }
            int colon = this.active && !danger && !bulk ? body.lastIndexOf(": ") : -1;
            if (colon > 0) {
                String head = body.substring(0, colon + 2);
                extractor.text(font, HexText.of(head), textX, ty, base, false);
                extractor.text(font, HexText.of(body.substring(colon + 2)), textX + font.width(head), ty, 0xFFFFD36B, false);
            } else {
                extractor.text(font, HexText.of(body), textX, ty, base, false);
            }
        }
    }

    private ItemStack resolveItemStack(MenuItem item) {
        if (item == null || item.getId() == null || item.getId().isEmpty()) {
            return ItemStack.EMPTY;
        }
        try {
            Identifier id = Identifier.parse(item.getId());
            Item itemType = BuiltInRegistries.ITEM.getValue(id);
            if (itemType != null && itemType != Items.AIR) {
                return new ItemStack(itemType, item.getCount());
            }
        } catch (RuntimeException e) {
            if (BAD_ITEM_IDS.add(item.getId())) {
                LOGGER.debug("[Zaynr] Unknown menu item id '{}', showing a stone block instead", item.getId(), e);
            }
        }
        return new ItemStack(Items.STONE, item.getCount());
    }
}
