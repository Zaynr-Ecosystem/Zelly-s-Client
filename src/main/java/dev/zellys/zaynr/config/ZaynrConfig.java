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
package dev.zellys.zaynr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ZaynrConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("zaynr");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path resolveConfigPath() {
        try {
            var loader = FabricLoader.getInstance();
            if (loader != null && loader.getConfigDir() != null) {
                return loader.getConfigDir().resolve("zaynr.json");
            }
        } catch (Throwable e) {
            LOGGER.debug("[Zaynr] FabricLoader not ready, using fallback config path");
        }
        return Path.of("config", "zaynr.json");
    }

    private static final Path CONFIG_PATH = resolveConfigPath();

    private static ZaynrConfig INSTANCE;
    private static volatile Runnable saveListener;
    private static long lastKnownModifiedMillis = -1L;

    public MenuConfig menu = new MenuConfig();
    public AnimationConfig animations = new AnimationConfig();
    public ContainerConfig containers = new ContainerConfig();

    public static final String DEFAULT_CHAT_PREFIX = "[ZN]";
    public static final int DEFAULT_CHAT_PREFIX_COLOR = 0xB79CFF;
    public static final int DEFAULT_CONSOLE_MAX_LINES = 3;
    public static final int DEFAULT_MENU_WIDTH = 460;
    public static final int DEFAULT_MENU_HEIGHT = 320;
    public static final int MIN_MENU_WIDTH = 320;
    public static final int MAX_MENU_WIDTH = 640;
    public static final int MIN_MENU_HEIGHT = 200;
    public static final int MAX_MENU_HEIGHT = 480;

    public static class MenuConfig {
        /** Coloured tag before every chat line the mod writes. */
        public String chatPrefix = DEFAULT_CHAT_PREFIX;
        /** RRGGBB colour of that tag. */
        public String chatPrefixColor = "B79CFF";
        /** Most lines the hub console bar grows to before a long message is wrapped and cut. */
        public int consoleMaxLines = DEFAULT_CONSOLE_MAX_LINES;
        /** Width in pixels of the card every server menu is drawn in (the screen still caps it). */
        public int menuWidth = DEFAULT_MENU_WIDTH;
        /** Height in pixels of that card. */
        public int menuHeight = DEFAULT_MENU_HEIGHT;
        /** Entries of the menu that "Play" opens on the title screen. One entry only: Play goes straight to it. */
        public boolean playDirect = true;
        public boolean playServerList = true;
        public boolean playSingleplayer = true;
        public boolean enabled = true;
        public boolean customSplash = true;
        public String mode = "custom";
        public String serverAddress = "";
        public String serverName = "";
        public boolean reduceMotion = false;
        /** Click sound on mod-rendered menus. */
        public boolean uiSounds = true;
        public boolean showAlphaDisclaimer = false;
        public boolean creditsShown = false;
    }

    /** Container screens: label places and the furnace recipe book button. */
    public static class ContainerConfig {
        /** Place the labels where the active resource pack's gui_layout.json leaves room. */
        public boolean packLayout = true;
        public boolean inventoryLabel = true;
        public boolean moveRecipeButton = true;
        /** Pixels added to the vanilla button place; the default is just outside the panel's left edge. */
        public int recipeButtonX = -42;
        public int recipeButtonY = 0;
        /** Extra pixels per screen, keyed by screen class name. */
        public java.util.Map<String, LabelOffset> offsets = new java.util.LinkedHashMap<>();
    }

    public static class LabelOffset {
        public int titleX;
        public int titleY;
        public int inventoryX;
        public int inventoryY;
    }

    public static void resetVisualDefaults(ZaynrConfig config) {
        if (config == null) {
            return;
        }
        boolean preservedCreditsShown = config.menu != null && config.menu.creditsShown;
        config.menu = new MenuConfig();
        config.menu.creditsShown = preservedCreditsShown;
        config.animations = new AnimationConfig();
        config.containers = new ContainerConfig();
    }

    public static class AnimationConfig {
        public boolean enabled = true;
        public boolean smoothScreen = true;
        public boolean smoothHotbar = true;
        public boolean smoothChat = true;
        public boolean smoothScroll = true;
        public boolean smoothSwapping = true;
        public boolean containerGlow = true;
        /** RRGGBB of the container slot glow. */
        public String containerGlowColor = "A8D8FF";
        /** Light plate behind container titles, so resource pack art cannot hide them. Invisible on vanilla textures. */
        public boolean containerLabelBackdrop = true;
        public boolean darkDialogs = true;
        public boolean respectExternalMods = true;
        public float screenDisplacement = 10.0f;
        public int screenDurationMs = 220;
        public float hotbarSpeed = 24.0f;
        public int chatFadeDurationMs = 180;
        public float scrollSpeed = 16.0f;
        public float swappingSpeed = 18.0f;
        /** Hotbar pulse length in ms (was hardcoded 250). */
        public int hotbarPulseMs = 250;
        /** Idle time in ms after which the hotbar animation resets (was hardcoded 600). */
        public int hotbarResetMs = 600;

        /** Hand height gained or lost per tick while swapping: 18 is the default (0.32), 22.5 is vanilla (0.4). */
        public float swapStep() {
            return Math.max(0.04f, Math.min(0.4f, swappingSpeed * (0.32f / 18.0f)));
        }
    }

    /** The configured card width, kept inside the supported range. */
    public static int menuWidth() {
        return Math.clamp(get().menu.menuWidth, MIN_MENU_WIDTH, MAX_MENU_WIDTH);
    }

    /** The configured card height, kept inside the supported range. */
    public static int menuHeight() {
        return Math.clamp(get().menu.menuHeight, MIN_MENU_HEIGHT, MAX_MENU_HEIGHT);
    }

    public static void setSaveListener(Runnable listener) {
        saveListener = listener;
    }

    public static synchronized ZaynrConfig get() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }

    public static synchronized void load() {
        load(CONFIG_PATH);
    }

    public static synchronized void load(Path path) {
        lastLoadError = null;
        migrateLegacyConfig(path);
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                INSTANCE = GSON.fromJson(reader, ZaynrConfig.class);
                lastKnownModifiedMillis = Files.getLastModifiedTime(path).toMillis();
            } catch (Exception e) {
                LOGGER.error("[Zaynr] Failed to read config, using defaults", e);
                backupBrokenConfig(path);
                INSTANCE = null;
            }
        }
        if (INSTANCE == null) {
            INSTANCE = new ZaynrConfig();
            save(path);
        }
    }

    private static void migrateLegacyConfig(Path path) {
        try {
            ConfigMigration.run(path).ifPresent(backup -> LOGGER.info("[Zaynr] Config migrated to {}, old copy kept in {}", path.getFileName(), backup));
        } catch (IOException e) {
            LOGGER.error("[Zaynr] Config migration failed, starting from defaults", e);
        }
    }

    /** Last load failure, shown by /zc reload; null when the last load was clean. */
    private static volatile String lastLoadError;

    public static String lastLoadError() {
        return lastLoadError;
    }

    private static void backupBrokenConfig(Path path) {
        try {
            Path bak = path.resolveSibling(path.getFileName() + ".bak");
            Files.copy(path, bak, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            lastLoadError = path + " (copy kept as " + bak.getFileName() + ")";
        } catch (IOException ioe) {
            lastLoadError = path.toString();
        }
    }

    public static synchronized boolean reloadIfModified() {
        return reloadIfModified(CONFIG_PATH);
    }

    public static synchronized boolean reloadIfModified(Path path) {
        if (path == null || !Files.exists(path)) {
            return false;
        }
        try {
            long currentModified = Files.getLastModifiedTime(path).toMillis();
            if (currentModified != lastKnownModifiedMillis) {
                load(path);
                return true;
            }
        } catch (IOException e) {
            LOGGER.warn("[Zaynr] Failed to stat config path {}", path, e);
        }
        return false;
    }

    public static synchronized void save() {
        save(CONFIG_PATH);
    }

    public static synchronized void save(Path path) {
        if (INSTANCE == null) {
            INSTANCE = new ZaynrConfig();
        }
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(INSTANCE, writer);
            }
            lastKnownModifiedMillis = Files.getLastModifiedTime(path).toMillis();
        } catch (Exception e) {
            LOGGER.error("[Zaynr] Failed to write config", e);
        }
        Runnable listener = saveListener;
        if (listener != null) {
            listener.run();
        }
    }
}
