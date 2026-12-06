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
package dev.zellys.zaynr;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.zellys.zaynr.anim.Easing;
import dev.zellys.zaynr.command.ZaynrCommand;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrAuthScreen;
import dev.zellys.zaynr.gui.ZaynrConfigScreen;
import dev.zellys.zaynr.gui.ZaynrCreditsScreen;
import dev.zellys.zaynr.gui.HubCommands;
import dev.zellys.zaynr.gui.HubLayout;
import dev.zellys.zaynr.gui.HubTabs;
import dev.zellys.zaynr.gui.ZaynrInGameMenuScreen;
import dev.zellys.zaynr.gui.ZaynrWelcomeScreen;
import dev.zellys.zaynr.i18n.ZaynrLanguageFallback;
import dev.zellys.zaynr.keybind.ZaynrKeybinds;
import dev.zellys.zaynr.ui.ZaynrUiManager;
import dev.zellys.zaynr.ui.model.HubDataModel;
import dev.zellys.zaynr.ui.model.MenuAction;
import dev.zellys.zaynr.ui.model.MenuModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZaynrModTest {

    @Test
    void testModIdConstant() {
        assertEquals("zaynr", ZaynrClient.MOD_ID);
        assertEquals("zelly:clientmod", ZaynrClient.CHANNEL_ID);
        assertEquals(ZaynrClient.CHANNEL_ID,
                dev.zellys.zaynr.ui.network.ZaynrPayload.CHANNEL_ID.toString());
    }

    @Test
    void testConfigDefaults() {
        ZaynrConfig config = new ZaynrConfig();
        assertNotNull(config.menu);
        assertTrue(config.menu.enabled);
        assertEquals("custom", config.menu.mode);

        assertNotNull(config.animations);
        assertTrue(config.animations.enabled);
        assertTrue(config.animations.smoothScreen);
        assertTrue(config.animations.smoothHotbar);
        assertTrue(config.animations.smoothChat);
        assertTrue(config.animations.smoothScroll);
        assertTrue(config.animations.smoothSwapping);
        assertTrue(config.animations.containerGlow);
        assertTrue(config.animations.darkDialogs);
    }

    @Test
    void testEasingMath() {
        assertEquals(0.0f, Easing.easeOutQuad(0.0f), 0.001f);
        assertEquals(1.0f, Easing.easeOutQuad(1.0f), 0.001f);
        assertTrue(Easing.easeOutQuad(0.5f) > 0.5f);

        assertEquals(0.0f, Easing.easeOutCubic(0.0f), 0.001f);
        assertEquals(1.0f, Easing.easeOutCubic(1.0f), 0.001f);

        assertEquals(0.0f, Easing.smoothStep(0.0f), 0.001f);
        assertEquals(0.5f, Easing.smoothStep(0.5f), 0.001f);
        assertEquals(1.0f, Easing.smoothStep(1.0f), 0.001f);
    }

    @Test
    void testHubDataModelParsing() {
        String json = "{\"isAdmin\":true,\"player\":{\"name\":\"TestUser\"},\"modules\":{\"auth\":true,\"clans\":false}}";
        HubDataModel model = new Gson().fromJson(json, HubDataModel.class);

        assertNotNull(model);
        assertTrue(model.isAdmin);
        assertEquals("TestUser", model.player.name);
        assertTrue(model.isModuleEnabled("auth"));
        assertFalse(model.isModuleEnabled("clans"));
        assertTrue(model.isModuleEnabled("nonexistent"));
    }

    @Test
    void testMenuActionModel() {
        MenuAction action = new MenuAction("main", "spawn", 0, "LEFT", Map.of("key", "val"));
        assertEquals("main", action.getMenuId());
        assertEquals("spawn", action.getActionId());
        assertEquals(0, action.getSlot());
        assertEquals("LEFT", action.getClickType());
        assertEquals("val", action.getValues().get("key"));
    }

    @Test
    void claimSettingsMenuFromGuardParsesWithIconsAndMemberInput() {
        String settings = "{\"menuId\":\"guard-7\",\"title\":\"Claim Settings\",\"body\":[\"Owner: Zar. Area: 100 blocks. Members: 1.\"],"
                + "\"rows\":2,\"items\":["
                + "{\"slot\":0,\"id\":\"minecraft:player_head\",\"title\":\"Members\",\"lore\":[],\"count\":1,\"actionId\":\"a0\"},"
                + "{\"slot\":1,\"id\":\"minecraft:name_tag\",\"title\":\"Add member\",\"lore\":[],\"count\":1,\"actionId\":\"a1\"},"
                + "{\"slot\":2,\"id\":\"minecraft:tnt\",\"title\":\"Explosions: deny\",\"lore\":[],\"count\":1,\"actionId\":\"a2\"}],"
                + "\"backActionId\":\"exit\"}";
        MenuModel model = new Gson().fromJson(settings, MenuModel.class);
        assertEquals("Claim Settings", model.getTitle());
        assertEquals(3, model.getItems().size());
        assertEquals("minecraft:tnt", model.findItemAtSlot(2).getId());
        assertEquals("a1", model.findItemAtSlot(1).getActionId());
        assertEquals("exit", model.getBackActionId());

        String addMember = "{\"menuId\":\"guard-7\",\"title\":\"Claim Settings\",\"body\":[],\"rows\":1,\"items\":[],"
                + "\"backActionId\":\"exit\",\"properties\":{\"inputKey\":\"claim_member\",\"inputLabel\":\"Player name\","
                + "\"inputInitialValue\":\"\",\"inputConfirmLabel\":\"Add member\",\"inputMaxLength\":\"32\"}}";
        MenuModel input = new Gson().fromJson(addMember, MenuModel.class);
        assertEquals("claim_member", input.getProperties().get("inputKey"));
        assertEquals("Add member", input.getProperties().get("inputConfirmLabel"));
        assertTrue(input.getItems().isEmpty());
    }

    @Test
    void testMenuModelDefaultTitle() {
        MenuModel empty = new MenuModel();
        assertFalse(empty.getTitle().isBlank());
        assertFalse("Zaynr Menu".equals(empty.getTitle()));

        MenuModel nullTitle = new MenuModel("m1", null, 3);
        assertFalse(nullTitle.getTitle().isBlank());
        assertFalse("Zaynr Menu".equals(nullTitle.getTitle()));

        MenuModel custom = new MenuModel("m2", "Custom Server Menu", 3);
        assertEquals("Custom Server Menu", custom.getTitle());
    }

    @Test
    void testTranslationParity() throws Exception {
        String[] spanishLocales = {"es_es.json", "es_mx.json", "es_ar.json", "es_cl.json"};
        JsonObject enObj = loadLocale("en_us.json");

        JsonObject esRef = null;
        for (String locale : spanishLocales) {
            JsonObject obj = loadLocale(locale);
            assertEquals(enObj.keySet(), obj.keySet(), locale + " keys must match en_us.json");
            for (String k : enObj.keySet()) {
                String enVal = enObj.get(k).getAsString();
                String esVal = obj.get(k).getAsString();
                assertFalse(enVal.isBlank(), "en_us.json value for " + k + " must not be blank");
                assertFalse(esVal.isBlank(), locale + " value for " + k + " must not be blank");
                assertEquals(countPlaceholders(enVal), countPlaceholders(esVal),
                        locale + " placeholder count mismatch for " + k);
            }
            if (esRef == null) {
                esRef = obj;
            } else {
                for (String k : esRef.keySet()) {
                    assertEquals(esRef.get(k).getAsString(), obj.get(k).getAsString(),
                            locale + " value for " + k + " must match unified Spanish text");
                }
            }
        }

        assertNotNull(esRef);
        assertEquals("JUGAR", esRef.get("zaynr.menu.play").getAsString());
        assertEquals("OPCIONES", esRef.get("zaynr.menu.options").getAsString());
        assertEquals("SALIR", esRef.get("zaynr.menu.quit").getAsString());
        assertEquals("MENÚ PERSONALIZADO", esRef.get("zaynr.menu.subtitle").getAsString());

        assertEquals("PLAY", enObj.get("zaynr.menu.play").getAsString());
        assertEquals("OPTIONS", enObj.get("zaynr.menu.options").getAsString());
        assertEquals("QUIT", enObj.get("zaynr.menu.quit").getAsString());
        assertEquals("◆ Select", enObj.get("zaynr.menu.select_hint").getAsString());
        assertEquals("MENU", enObj.get("zaynr.menu.default_title").getAsString());
        assertTrue(enObj.has("key.zaynr.toggle_menu_mode"));
        assertTrue(enObj.has("zaynr.menu.mode_toggled"));
        assertTrue(enObj.has("zaynr.menu.mode.custom"));
        assertTrue(enObj.has("zaynr.menu.mode.vanilla"));
        assertTrue(enObj.has("zaynr.menu.input_submit"));
        assertEquals("Developed by Zar - Zaynr Ecosystem | Mod v%s",
                enObj.get("zaynr.menu.footer_credit").getAsString());
        assertEquals("Desarrollado por Zar - Zaynr Ecosystem | Mod v%s",
                esRef.get("zaynr.menu.footer_credit").getAsString());

        assertTrue(enObj.has("zaynr.menu.input_label"), "en_us.json must define zaynr.menu.input_label");
        assertTrue(enObj.has("zaynr.menu.input_hint"), "en_us.json must define zaynr.menu.input_hint");
        assertTrue(enObj.has("zaynr.hub.tab.credits"), "en_us.json must define zaynr.hub.tab.credits");
        assertTrue(enObj.has("zaynr.credits.button"), "en_us.json must define zaynr.credits.button");
        assertEquals("Gian", enObj.get("zaynr.credits.gian.name").getAsString());
        assertEquals("Gian", esRef.get("zaynr.credits.gian.name").getAsString());
        assertEquals("Title buttons (Play, Options, Quit) and feature ideas - CC BY 4.0",
                enObj.get("zaynr.credits.gian.role").getAsString());
        assertEquals("Botones del título (Jugar, Opciones, Salir) e ideas de funciones - CC BY 4.0",
                esRef.get("zaynr.credits.gian.role").getAsString());
        assertEquals("Milo Pavone Pingaro (Zizlar)", enObj.get("zaynr.credits.zizlar.name").getAsString());
        assertEquals("Milo Pavone Pingaro (Zizlar)", esRef.get("zaynr.credits.zizlar.name").getAsString());
        assertEquals("Resource pack and main screen art - CC BY 4.0", enObj.get("zaynr.credits.zizlar.role").getAsString());
        assertEquals("Pack de recursos y arte de la pantalla principal - CC BY 4.0", esRef.get("zaynr.credits.zizlar.role").getAsString());
    }

    @Test
    void testReferencedTexturesExistAndThirdPartyTitleBackgroundIsGone() throws Exception {
        Path assets = Path.of("src", "main", "resources", "assets", "zaynr");
        assertTrue(Files.notExists(assets.resolve("textures/gui/title/background.png")),
                "the third-party title background must not ship");
        var texture = java.util.regex.Pattern.compile("(?:\"zaynr\",\s*\"|assets/zaynr/)(textures/[a-z0-9_./-]+[.]png)");
        java.util.ArrayList<String> missing = new java.util.ArrayList<>();
        int found = 0;
        try (var stream = Files.walk(Path.of("src", "main", "java"))) {
            for (Path source : stream.filter(p -> p.toString().endsWith(".java")).toList()) {
                var matcher = texture.matcher(Files.readString(source));
                while (matcher.find()) {
                    found++;
                    if (Files.notExists(assets.resolve(matcher.group(1)))) {
                        missing.add(source.getFileName() + ": " + matcher.group(1));
                    }
                }
            }
        }
        assertTrue(found >= 4, "expected the title screen textures to be found, got " + found);
        assertTrue(missing.isEmpty(), "missing textures: " + missing);
    }

    @Test
    void testNoVisibleComponentLiteralInMainSources() throws Exception {
        Path mainSrc = Path.of("src", "main", "java");
        assertTrue(Files.isDirectory(mainSrc), "src/main/java must exist");
        List<String> violations;
        try (var stream = Files.walk(mainSrc)) {
            violations = stream
                .filter(p -> p.toString().endsWith(".java"))
                .flatMap(p -> {
                    try {
                        List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
                        java.util.ArrayList<String> found = new java.util.ArrayList<>();
                        for (int i = 0; i < lines.size(); i++) {
                            if (lines.get(i).contains("Component.literal(")) {
                                found.add(mainSrc.relativize(p) + ":" + (i + 1) + ": " + lines.get(i).trim());
                            }
                        }
                        return found.stream();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
        }
        assertTrue(violations.isEmpty(), "Visible Component.literal found in main sources: " + violations);
    }

    @Test
    void testInGameMenuFiveTabsAndNoVirtualCommands() throws Exception {
        assertEquals(
            List.of("zaynr.hub.tab.protection_short", "zaynr.hub.tab.homes", "zaynr.hub.tab.teleports", "zaynr.hub.tab.pranks"),
            HubTabs.tabKeysFor("focused", null)
        );
        assertEquals(
            List.of("zaynr.hub.tab.homes", "zaynr.hub.tab.teleports", "zaynr.hub.tab.clans_short",
                "zaynr.hub.tab.protection_short", "zaynr.hub.tab.mod_settings", "zaynr.hub.tab.credits"),
            HubTabs.tabKeysFor("consumer", null)
        );
        dev.zellys.zaynr.ui.model.HubDataModel hub = new dev.zellys.zaynr.ui.model.HubDataModel();
        hub.modules.put("clans", false);
        hub.modules.put("toolkit", false);
        hub.modules.put("guard_claims", false);
        hub.modules.put("guard_locks", false);
        hub.modules.put("guard_graves", false);
        assertEquals(List.of("zaynr.hub.tab.homes", "zaynr.hub.tab.teleports", "zaynr.hub.tab.mod_settings", "zaynr.hub.tab.credits"),
            HubTabs.tabKeysFor("consumer", hub));
        assertFalse(HubTabs.tabKeysFor("focused", hub).contains("zaynr.hub.tab.pranks"));

        StringBuilder all = new StringBuilder();
        for (String name : List.of("ZaynrInGameMenuScreen", "HubHomesTab", "HubWarpsTab", "HubTravelTab", "HubClansTab",
            "HubGuardTabs", "HubCreditsTab", "HubModSettingsTab", "HubEntries", "HubCommands", "HubConsole", "HubTabs")) {
            try (InputStream classStream = ZaynrInGameMenuScreen.class.getResourceAsStream(name + ".class")) {
                assertNotNull(classStream, name + ".class must be on test classpath");
                all.append(new String(classStream.readAllBytes(), StandardCharsets.ISO_8859_1));
            }
        }
        String classBytes = all.toString();
        for (String forbidden : List.of("zn craft", "zn ec", "zn trash", "zn anvil", "zn kit", "zn repair")) {
            assertFalse(classBytes.contains(forbidden),
                    "The hub must not contain non-vanilla virtual command: " + forbidden);
        }
        for (String gone : List.of("zn sethome", "zn delhome", "zn renamehome", "zn home ", "zn warp ", "zg lock")) {
            assertFalse(classBytes.contains(gone), "The hub sends a command the server does not have: " + gone);
        }
        for (String required : List.of("zg blockprot", "zg claim wand", "zn homes set ", "zn homes rename ", "zn homes menu", "zn clans create ", "zn clans chat ")) {
            assertTrue(classBytes.contains(required),
                    "The hub must contain command: " + required);
        }
    }

    @Test
    void hubHomeAndWarpCommandsMatchTheServerCommandTree() {
        assertEquals("zn homes set base", HubCommands.homeSetCommand("base"));
        assertEquals("zn homes tp base", HubCommands.homeTeleportCommand("base"));
        assertEquals("zn homes del base", HubCommands.homeDeleteCommand("base"));
        assertEquals("zn homes rename base farm", HubCommands.homeRenameCommand("base", "farm"));
        assertEquals("zn warps tp spawn", HubCommands.warpCommand("spawn"));
    }

    @Test
    void hubBackReturnsToTheTabThePlayerCameFrom() {
        List<String> tabs = List.of("homes", "teleports", "clans");
        java.util.Deque<String> history = new java.util.ArrayDeque<>();
        assertEquals("homes", HubTabs.backTab(history, tabs, "teleports"));
        assertNull(HubTabs.backTab(history, tabs, "homes"));
        history.push("homes");
        history.push("clans");
        assertEquals("clans", HubTabs.backTab(history, tabs, "teleports"));
        history.push("gone");
        assertEquals("clans", HubTabs.backTab(history, tabs, "teleports"));
    }

    @Test
    void hubOffersClaimingFirstToAPlayerWithoutClaims() {
        dev.zellys.zaynr.ui.model.HubDataModel data = new dev.zellys.zaynr.ui.model.HubDataModel();
        assertFalse(HubTabs.needsFirstClaim(data));
        data.protection = new dev.zellys.zaynr.ui.model.HubDataModel.ProtectionInfo();
        assertTrue(HubTabs.needsFirstClaim(data));
        data.protection.claims = 2;
        assertFalse(HubTabs.needsFirstClaim(data));
    }

    @Test
    void updateWithoutMenuIdNeverMatchesTheOpenMenu() {
        MenuModel open = new MenuModel();
        open.setMenuId("homes");
        MenuModel same = new MenuModel();
        same.setMenuId("homes");
        assertTrue(ZaynrUiManager.isSameMenu(same, open));
        assertFalse(ZaynrUiManager.isSameMenu(new MenuModel(), open));
        assertFalse(ZaynrUiManager.isSameMenu(new MenuModel(), new MenuModel()));
    }

    @Test
    void testUiManagerUpdateFallbackAndInputSanitization() {
        assertTrue(ZaynrUiManager.shouldOpenScreenOnUpdate(false, "custom"));
        assertFalse(ZaynrUiManager.shouldOpenScreenOnUpdate(true, "custom"));
        assertFalse(ZaynrUiManager.shouldOpenScreenOnUpdate(false, "vanilla"));

        assertEquals("my_base", HubCommands.sanitizeToken("  my base  "));
        assertEquals("", HubCommands.sanitizeToken("   "));
        assertEquals("hello clan", HubCommands.sanitizeMessage(" hello\nclan\r "));
    }

    @Test
    void testAnimFeaturesAndLiveConfigReload(@TempDir Path tempDir) throws Exception {
        List<String> expected = List.of("swapping", "glow", "dialogs", "screen", "hotbar", "chat", "scroll");
        assertEquals(expected, ZaynrCommand.getAnimFeatures());
        for (String retracted : List.of("hearts", "doll", "soulexp", "vignette")) {
            assertFalse(ZaynrCommand.getAnimFeatures().contains(retracted),
                    "Retracted feature must not be present: " + retracted);
        }

        Path configFile = tempDir.resolve("zaynr.json");
        Files.writeString(configFile, "{\"menu\":{\"mode\":\"custom\"}}", StandardCharsets.UTF_8);
        long initialMillis = Files.getLastModifiedTime(configFile).toMillis();

        ZaynrConfig.load(configFile);
        assertEquals("custom", ZaynrConfig.get().menu.mode);
        assertFalse(ZaynrConfig.reloadIfModified(configFile));

        Files.writeString(configFile, "{\"menu\":{\"mode\":\"vanilla\"}}", StandardCharsets.UTF_8);
        Files.setLastModifiedTime(configFile, FileTime.fromMillis(initialMillis + 5000L));
        assertTrue(ZaynrConfig.reloadIfModified(configFile));
        assertEquals("vanilla", ZaynrConfig.get().menu.mode);
        assertFalse(ZaynrConfig.reloadIfModified(configFile));
    }

    @Test
    void testAuthGateStateTransitionsAndKeybindRouting() {
        ZaynrUiManager.resetSessionState();
        assertFalse(ZaynrUiManager.isAuthModuleActive());
        assertFalse(ZaynrUiManager.isAuthAuthenticated());
        assertFalse(ZaynrUiManager.isAuthGateActive());

        // Inactive auth module on server: K opens hub, M toggles menu mode
        ZaynrUiManager.applyAuthStatusPayload("{\"active\":false,\"authenticated\":true,\"registered\":false}");
        assertFalse(ZaynrUiManager.isAuthModuleActive());
        assertFalse(ZaynrUiManager.isAuthGateActive());
        assertEquals(ZaynrKeybinds.KeyActionTarget.HUB_MENU,
                ZaynrKeybinds.resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()));
        assertEquals(ZaynrKeybinds.KeyActionTarget.TOGGLE_MODE,
                ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), true));

        // Active & unauthenticated & unregistered: K and M only route to auth screen (Register)
        ZaynrUiManager.applyAuthStatusPayload("{\"active\":true,\"authenticated\":false,\"registered\":false}");
        assertTrue(ZaynrUiManager.isAuthModuleActive());
        assertFalse(ZaynrUiManager.isAuthAuthenticated());
        assertFalse(ZaynrUiManager.isAuthRegistered());
        assertTrue(ZaynrUiManager.isAuthGateActive());
        assertEquals(ZaynrKeybinds.KeyActionTarget.AUTH_SCREEN,
                ZaynrKeybinds.resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()));
        assertEquals(ZaynrKeybinds.KeyActionTarget.AUTH_SCREEN,
                ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), true));
        assertEquals(ZaynrKeybinds.KeyActionTarget.AUTH_SCREEN,
                ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), false));

        // Real-time update: registered toggles to true + error while still unauthenticated
        ZaynrUiManager.applyAuthStatusPayload("{\"authenticated\":false,\"registered\":true,\"error\":\"Wrong pass\"}");
        assertTrue(ZaynrUiManager.isAuthModuleActive());
        assertFalse(ZaynrUiManager.isAuthAuthenticated());
        assertTrue(ZaynrUiManager.isAuthRegistered());
        assertEquals("Wrong pass", ZaynrUiManager.getAuthError());
        assertTrue(ZaynrUiManager.isAuthGateActive());

        // Authenticated: auth gate lifts and errors clear
        ZaynrUiManager.applyAuthStatusPayload("{\"authenticated\":true}");
        assertTrue(ZaynrUiManager.isAuthAuthenticated());
        assertFalse(ZaynrUiManager.isAuthGateActive());
        assertEquals("", ZaynrUiManager.getAuthError());
        assertEquals(ZaynrKeybinds.KeyActionTarget.HUB_MENU,
                ZaynrKeybinds.resolveOpenMenuAction(ZaynrUiManager.isAuthGateActive()));
        assertEquals(ZaynrKeybinds.KeyActionTarget.TOGGLE_MODE,
                ZaynrKeybinds.resolveToggleModeAction(ZaynrUiManager.isAuthGateActive(), true));

        // Logout transitions back to active auth gate in real time
        ZaynrUiManager.applyAuthStatusPayload("{\"authenticated\":false,\"registered\":true}");
        assertTrue(ZaynrUiManager.isAuthGateActive());
        assertTrue(ZaynrUiManager.isAuthRegistered());

        ZaynrUiManager.resetSessionState();
        assertFalse(ZaynrUiManager.isAuthModuleActive());
        assertFalse(ZaynrUiManager.isAuthGateActive());
    }

    @Test
    void testAuthPasswordNeverEchoedOrLogged() throws Exception {
        assertEquals("*********", ZaynrAuthScreen.maskPasswordForDisplay("secret123"));
        assertEquals("", ZaynrAuthScreen.maskPasswordForDisplay(""));

        try (InputStream uiClass = ZaynrUiManager.class.getResourceAsStream("ZaynrUiManager.class")) {
            assertNotNull(uiClass);
            String bytes = new String(uiClass.readAllBytes(), StandardCharsets.ISO_8859_1);
            assertFalse(bytes.contains("Password submitted"), "Must never log passwords");
        }
        try (InputStream authClass = ZaynrAuthScreen.class.getResourceAsStream("ZaynrAuthScreen.class")) {
            assertNotNull(authClass);
            String bytes = new String(authClass.readAllBytes(), StandardCharsets.ISO_8859_1);
            assertFalse(bytes.contains("zn auth login"), "Auth screen must submit via payload, never chat commands");
            assertFalse(bytes.contains("zn auth register"), "Auth screen must submit via payload, never chat commands");
        }
    }

    @Test
    void testMenuModelInputPropertiesAndActionPayload() {
        MenuModel model = new MenuModel("nx-7", "Search", 2);
        model.setProperties(Map.of(
            "inputKey", "query",
            "inputLabel", "Query",
            "inputInitialValue", "abc",
            "inputConfirmLabel", "Search"
        ));
        assertEquals("query", model.getProperties().get("inputKey"));
        assertEquals("abc", model.getProperties().get("inputInitialValue"));

        MenuAction submit = new MenuAction("nx-7", "submit_input", -1, "SUBMIT", Map.of("value", "abc"));
        assertEquals("submit_input", submit.getActionId());
        assertEquals("abc", submit.getValues().get("value"));
    }

    @Test
    void testHubButtonLabelsFitBounds() throws Exception {
        Map<String, Integer> buttonWidths = Map.ofEntries(
            Map.entry("zaynr.hub.tab.travel", 73),
            Map.entry("zaynr.hub.tab.clans_short", 73),
            Map.entry("zaynr.hub.tab.protection_short", 73),
            Map.entry("zaynr.hub.tab.mod_settings", 73),
            Map.entry("zaynr.hub.tab.credits", 73),
            Map.entry("zaynr.hub.credits.open_screen", 200),
            Map.entry("zaynr.credits.button", 84),
            Map.entry("zaynr.credits.continue", 130),
            Map.entry("zaynr.credits.back", 130),
            Map.entry("zaynr.hub.header.zn_admin", 52),
            Map.entry("zaynr.hub.header.zg_admin", 52),
            Map.entry("zaynr.hub.homes.create_btn", 116),
            Map.entry("zaynr.hub.homes.menu_btn", 120),
            Map.entry("zaynr.hub.travel.view_homes", 110),
            Map.entry("zaynr.hub.travel.view_warps", 110),
            Map.entry("zaynr.hub.homes.go_btn", 50),
            Map.entry("zaynr.hub.homes.relocate_btn", 66),
            Map.entry("zaynr.hub.homes.rename_btn", 68),
            Map.entry("zaynr.hub.homes.delete_btn", 79),
            Map.entry("zaynr.hub.homes.confirm_delete_btn", 79),
            Map.entry("zaynr.hub.btn.clan_chat_send", 131),
            Map.entry("zaynr.hub.btn.spawn", 211),
            Map.entry("zaynr.hub.btn.back", 211),
            Map.entry("zaynr.hub.btn.warps", 211),
            Map.entry("zaynr.hub.btn.clan_create", 211),
            Map.entry("zaynr.hub.btn.clan_list", 211),
            Map.entry("zaynr.hub.btn.clan_menu", 211),
            Map.entry("zaynr.hub.btn.clan_home", 211),
            Map.entry("zaynr.hub.btn.clan_roster", 211),
            Map.entry("zaynr.hub.btn.clan_profile", 211),
            Map.entry("zaynr.hub.btn.clan_leave", 211),
            Map.entry("zaynr.hub.btn.clan_disband", 211),
            Map.entry("zaynr.hub.btn.clan_disband_confirm", 211),
            Map.entry("zaynr.hub.btn.claim_list", 211),
            Map.entry("zaynr.hub.btn.claim_menu", 211),
            Map.entry("zaynr.hub.btn.claim_start", 428),
            Map.entry("zaynr.hub.btn.graves", 211),
            Map.entry("zaynr.hub.btn.pvp", 211),
            Map.entry("zaynr.hub.btn.region_list", 211),
            Map.entry("zaynr.hub.btn.stone", 211),
            Map.entry("zaynr.hub.btn.guard_settings", 211),
            Map.entry("zaynr.hub.btn.guard_help", 211),
            Map.entry("zaynr.menu.prot_blockprot", 428),
            Map.entry("zaynr.hub.mod.menu_mode", 211),
            Map.entry("zaynr.hub.mod.splash", 211),
            Map.entry("zaynr.hub.mod.dialogs", 211),
            Map.entry("zaynr.hub.mod.glow", 211),
            Map.entry("zaynr.hub.mod.anim", 211),
            Map.entry("zaynr.hub.mod.screen", 211),
            Map.entry("zaynr.hub.mod.chat", 211),
            Map.entry("zaynr.hub.mod.hotbar", 211),
            Map.entry("zaynr.hub.mod.motion", 211),
            Map.entry("zaynr.hub.mod.scroll", 211)
        );

        String[] allLocales = {"en_us.json", "es_es.json", "es_mx.json", "es_ar.json", "es_cl.json"};
        for (String locale : allLocales) {
            JsonObject obj = loadLocale(locale);
            String longestOff = obj.get("zaynr.hub.state.off_fp").getAsString();
            String hkStyle = obj.get("zaynr.config.menu_style.custom").getAsString();
            for (Map.Entry<String, Integer> entry : buttonWidths.entrySet()) {
                String key = entry.getKey();
                assertTrue(obj.has(key), locale + " missing button key " + key);
                String raw = obj.get(key).getAsString();
                String rendered = raw;
                if (key.equals("zaynr.hub.travel.view_warps")) {
                    rendered = String.format(raw, "99");
                } else if (key.equals("zaynr.hub.mod.menu_mode")) {
                    rendered = String.format(raw, hkStyle);
                } else if (key.startsWith("zaynr.hub.mod.") && raw.contains("%s")) {
                    rendered = String.format(raw, longestOff);
                }
                int estimatedPx = estimateMcTextWidth(rendered) + 6;
                assertTrue(
                    estimatedPx <= entry.getValue(),
                    locale + " button label '" + rendered + "' (" + key + ") estimated "
                        + estimatedPx + "px exceeds width " + entry.getValue() + "px"
                );
            }
        }
    }

    @Test
    void testProfileNegotiationConsumerFocusedUnknownVanillaAndLiveReload() {
        ZaynrUiManager.resetSessionState();
        assertEquals("consumer", ZaynrUiManager.getActiveProfile());
        assertTrue(ZaynrUiManager.isFeatureEnabled("ui_menus"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("hub"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("auth_gate"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("animations"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("custom_title"));

        String helloJson = ZaynrUiManager.buildHelloPayload("0.1.0-alpha", "custom");
        JsonObject hello = new Gson().fromJson(helloJson, JsonObject.class);
        assertEquals("0.1.0-alpha", hello.get("version").getAsString());
        assertTrue(hello.has("features"));
        assertTrue(hello.getAsJsonArray("features").toString().contains("ui_menus"));
        assertTrue(hello.getAsJsonArray("features").toString().contains("custom_title"));

        ZaynrUiManager.applyProfilePayload(
            "{\"status\":\"ok\",\"profile\":\"focused\",\"features\":[\"hub\",\"animations\",\"future_focused_spell\"]}"
        );
        assertEquals("focused", ZaynrUiManager.getActiveProfile());
        assertTrue(ZaynrUiManager.isFeatureEnabled("hub"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("animations"));
        assertFalse(ZaynrUiManager.isFeatureEnabled("ui_menus"));
        assertFalse(ZaynrUiManager.isFeatureEnabled("future_focused_spell"));

        ZaynrUiManager.applyProfilePayload(
            "{\"profile\":\"consumer\",\"features\":[\"ui_menus\"]}"
        );
        assertEquals("consumer", ZaynrUiManager.getActiveProfile());
        assertTrue(ZaynrUiManager.isFeatureEnabled("ui_menus"));
        assertFalse(ZaynrUiManager.isFeatureEnabled("hub"));
        assertFalse(ZaynrUiManager.isFeatureEnabled("animations"));

        ZaynrUiManager.resetSessionState();
        assertEquals("consumer", ZaynrUiManager.getActiveProfile());
        assertTrue(ZaynrUiManager.isFeatureEnabled("animations"));
        assertTrue(ZaynrUiManager.isFeatureEnabled("custom_title"));
    }

    @Test
    void testSessionStateFieldsVolatileForCrossThreadDisconnectReset() throws Exception {
        List<String> sessionFields = List.of(
            "lastHubData",
            "authModuleActive",
            "authAuthenticated",
            "authRegistered",
            "authError",
            "activeProfile",
            "activeFeatures",
            "connectedToNexus"
        );
        for (String fieldName : sessionFields) {
            Field field = ZaynrUiManager.class.getDeclaredField(fieldName);
            assertTrue(
                Modifier.isVolatile(field.getModifiers()),
                "ZaynrUiManager." + fieldName + " must be volatile for safe publication across Netty disconnect and client threads"
            );
        }
    }

    @Test
    void testConfigScreenLayoutNoClippingOrOverlap() {
        int[][] sizes = {{427, 240}, {640, 360}};
        for (int[] size : sizes) {
            int w = size[0];
            int h = size[1];
            ZaynrConfigScreen.Layout l = ZaynrConfigScreen.computeLayout(w, h);
            String ctx = w + "x" + h;

            assertTrue(l.boxX() >= 0, ctx + " boxX clipped");
            assertTrue(l.boxY() >= 0, ctx + " boxY clipped");
            assertTrue(l.boxX() + l.boxWidth() <= w, ctx + " box right clipped");
            assertTrue(l.boxY() + l.boxHeight() <= h, ctx + " box bottom clipped");
            assertTrue(l.headerY() >= l.boxY() + 4, ctx + " header outside box");
            assertTrue(l.tabY() >= l.subheaderY() + 8, ctx + " tabs overlap subheader");
            assertTrue(l.contentY() > l.tabSepY(), ctx + " content overlaps tab separator");
            assertTrue(l.cardH() >= 22, ctx + " toggle cards too short");
            assertTrue(l.rowBottom(3) < l.bottomSepY(), ctx + " row 3 overlaps bottom separator (" + l.rowBottom(3) + " vs " + l.bottomSepY() + ")");
            assertTrue(l.bottomY() > l.bottomSepY(), ctx + " bottom buttons overlap separator");
            assertTrue(l.bottomY() + l.bottomBtnH() <= l.boxY() + l.boxHeight() - 2, ctx + " bottom buttons overflow box");
            assertTrue(l.col2X() + l.colW() <= l.boxX() + l.boxWidth() - 4, ctx + " right column overflows box");
        }

        ZaynrConfigScreen.Layout desktop = ZaynrConfigScreen.computeLayout(640, 360);
        assertEquals(480, desktop.boxWidth());
        assertEquals(280, desktop.boxHeight());
        assertEquals(30, desktop.cardH());
        assertEquals(34, desktop.rowH());
    }

    @Test
    void testInGameMenuLayoutNoClippingOrOverlap() {
        int[][] sizes = {{427, 240}, {640, 360}};
        for (int[] size : sizes) {
            int w = size[0];
            int h = size[1];
            HubLayout l = HubLayout.compute(w, h);
            String ctx = w + "x" + h;

            assertTrue(l.panelX() >= 0, ctx + " panelX clipped (" + l.panelX() + ")");
            assertTrue(l.panelY() >= 0, ctx + " panelY clipped (" + l.panelY() + ")");
            assertTrue(l.panelRight() <= w, ctx + " panel right clipped (" + l.panelRight() + " > " + w + ")");
            assertTrue(l.panelBottom() <= h, ctx + " panel bottom clipped (" + l.panelBottom() + " > " + h + ")");

            assertTrue(l.headerBtnY() >= l.panelY() + 2, ctx + " header buttons clipped");
            assertTrue(l.headerBtnY() + 16 <= l.headerSepY(), ctx + " header buttons overlap header separator");
            assertTrue(l.tabY() > l.headerSepY(), ctx + " tabs overlap header separator");
            assertTrue(l.toggleBtnY() > l.tabY() + l.tabH(), ctx + " toggle button overlaps tabs");
            assertTrue(l.barY() + l.barH() < l.footerY(), ctx + " console bar overlaps footer");
            assertTrue(l.footerY() + 8 <= l.panelBottom() - 2, ctx + " footer overflows panel");

            int innerRight = l.panelRight() - l.innerMargin();
            assertTrue(l.rightColX() + l.colW() <= innerRight, ctx + " two-column grid overflows panel");

            assertTrue(l.homeCreateX() + l.homeCreateW() <= innerRight, ctx + " home create button overflows panel");
            assertTrue(l.homeDelX() + l.homeDelW() <= innerRight, ctx + " home delete button overflows panel");
            assertTrue(l.homeStartY() > l.homeInputY() + l.homeInputH(), ctx + " home rows overlap input row");
            int homeLastRowBottom = l.homeStartY() + (2 * l.homeRowStride()) + l.homeRowH();
            assertTrue(homeLastRowBottom < l.homePageY(), ctx + " home rows overlap pagination");
            assertTrue(l.homePageY() + 16 < l.travelActionsY1(), ctx + " home pagination overlaps travel actions");
            assertTrue(l.travelActionsY1() + l.travelActionBtnH() < l.travelActionsY2(), ctx + " travel action rows overlap");
            assertTrue(l.travelActionsY2() + l.travelActionBtnH() < l.barY(), ctx + " travel actions overlap console bar");

            int warpLastRowBottom = l.warpStartY() + (2 * l.warpRowStride()) + l.warpBtnH();
            assertTrue(warpLastRowBottom < l.warpPageY(), ctx + " warp rows overlap pagination");
            assertTrue(l.warpPageY() + 16 < l.warpBackY(), ctx + " warp pagination overlaps back button");
            assertTrue(l.warpBackY() + l.travelActionBtnH() < l.barY(), ctx + " warp back button overlaps console bar");

            assertTrue(l.clanChatSendX() + l.clanChatSendW() <= innerRight, ctx + " clan chat send overflows panel");
            assertTrue(l.clanBtnY() > l.cardY() + l.cardH(), ctx + " clan buttons overlap info card");
            int clanLastRowBottom = l.clanBtnY() + (3 * l.clanRowStride()) + l.clanBtnH();
            assertTrue(clanLastRowBottom < l.barY(), ctx + " clan rows overlap console bar");

            assertTrue(l.protBtnY() > l.cardY() + l.protCardH(), ctx + " protection buttons overlap header card");
            int protLastRowBottom = l.protBtnY() + (4 * l.protRowStride()) + l.protBtnH();
            assertTrue(protLastRowBottom < l.barY(), ctx + " protection rows overlap console bar");

            int modLastRowBottom = l.modBtnY() + (5 * l.modRowStride()) + l.modBtnH();
            assertTrue(modLastRowBottom < l.barY(), ctx + " mod settings rows overlap console bar");

            assertTrue(l.creditsCard1Y() > l.contentY() + 10, ctx + " credits card 1 overlaps header");
            assertTrue(l.creditsCard2Y() > l.creditsCard1Y() + l.creditsCardH(), ctx + " credits cards overlap");
            assertTrue(l.creditsBtnY() > l.creditsCard2Y() + l.creditsCardH(), ctx + " credits open button overlaps card 2");
            assertTrue(l.creditsBtnY() + l.creditsBtnH() < l.barY(), ctx + " credits open button overlaps console bar");
        }

        HubLayout desktop = HubLayout.compute(640, 360);
        assertEquals(460, desktop.panelWidth());
        assertEquals(285, desktop.panelHeight());
    }

    @Test
    void testSpanishDefaultLanguageFallbackResolution() {
        assertEquals("en_us", ZaynrLanguageFallback.resolveModLocale("en_us"));
        assertEquals("en_us", ZaynrLanguageFallback.resolveModLocale("en_gb"));
        assertEquals("en_us", ZaynrLanguageFallback.resolveModLocale("en_au"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("es_es"));
        assertEquals("es_mx", ZaynrLanguageFallback.resolveModLocale("es_mx"));
        assertEquals("es_ar", ZaynrLanguageFallback.resolveModLocale("es_ar"));
        assertEquals("es_cl", ZaynrLanguageFallback.resolveModLocale("es_cl"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("es_uy"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("fr_fr"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("pt_br"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("de_de"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale("xx_unknown"));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale(""));
        assertEquals("es_es", ZaynrLanguageFallback.resolveModLocale(null));

        assertFalse(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us")));
        assertFalse(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "en_gb")));
        assertFalse(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "es_es")));
        assertFalse(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "es_mx")));
        assertTrue(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "es_uy")));
        assertTrue(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "fr_fr")));
        assertTrue(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "pt_br")));
        assertTrue(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of("en_us", "unknown_lang")));
        assertTrue(ZaynrLanguageFallback.shouldApplySpanishFallback(List.of()));

        Map<String, String> spanish = ZaynrLanguageFallback.loadSpanishFromClasspath();
        assertEquals("JUGAR", spanish.get("zaynr.menu.play"));
        assertEquals("Créditos", spanish.get("zaynr.hub.tab.credits"));

        Map<String, String> baseWithFrenchVanilla = Map.of(
            "menu.game", "Menu du jeu",
            "zaynr.menu.play", "PLAY",
            "zaynr.hub.tab.credits", "Credits"
        );
        Map<String, String> merged = ZaynrLanguageFallback.mergeSpanishFallback(baseWithFrenchVanilla, spanish);
        assertEquals("Menu du jeu", merged.get("menu.game"));
        assertEquals("JUGAR", merged.get("zaynr.menu.play"));
        assertEquals("Créditos", merged.get("zaynr.hub.tab.credits"));
    }

    @Test
    void testCreditsFirstRunConfigPersistence(@TempDir Path tempDir) {
        ZaynrCreditsScreen.resetSessionFirstRunFlag();
        Path configFile = tempDir.resolve("zaynr.json");

        ZaynrConfig.load(configFile);
        ZaynrConfig cfg = ZaynrConfig.get();
        assertFalse(cfg.menu.creditsShown, "Fresh config must default creditsShown to false");
        assertTrue(ZaynrCreditsScreen.shouldShowOnStartup(cfg));

        cfg.menu.creditsShown = true;
        ZaynrConfig.save(configFile);
        assertFalse(ZaynrCreditsScreen.shouldShowOnStartup(cfg));

        ZaynrConfig.load(configFile);
        assertTrue(ZaynrConfig.get().menu.creditsShown, "creditsShown must persist across reloads");

        ZaynrConfig.resetVisualDefaults(ZaynrConfig.get());
        assertTrue(ZaynrConfig.get().menu.creditsShown, "Resetting visual defaults must preserve creditsShown");
    }

    @Test
    void testCreditsAndWelcomeLayoutsNoClippingOrOverlap() {
        int[][] sizes = {{427, 240}, {640, 360}, {960, 540}};
        for (int[] size : sizes) {
            int w = size[0];
            int h = size[1];
            String ctx = w + "x" + h;

            ZaynrCreditsScreen.Layout cl = ZaynrCreditsScreen.computeLayout(w, h);
            assertTrue(cl.boxX() >= 0, ctx + " credits boxX clipped");
            assertTrue(cl.boxY() >= 0, ctx + " credits boxY clipped");
            assertTrue(cl.boxRight() <= w, ctx + " credits boxRight clipped");
            assertTrue(cl.boxBottom() <= h, ctx + " credits boxBottom clipped");
            assertTrue(cl.subtitleY() > cl.titleY() + 8, ctx + " credits subtitle overlaps title");
            assertTrue(cl.topSepY() > cl.subtitleY() + 8, ctx + " credits separator overlaps subtitle");
            assertTrue(cl.card1Y() > cl.topSepY(), ctx + " credits card 1 overlaps top separator");
            assertTrue(cl.card2Y() > cl.card1Y() + cl.cardH(), ctx + " credits cards overlap");
            assertTrue(cl.noteY() > cl.card2Y() + cl.cardH(), ctx + " credits note overlaps card 2");
            assertTrue(cl.noteY() + 18 <= cl.bottomSepY(), ctx + " credits note overlaps bottom separator");
            assertTrue(cl.buttonY() > cl.bottomSepY(), ctx + " credits button overlaps bottom separator");
            assertTrue(cl.buttonY() + cl.buttonH() <= cl.boxBottom() - 4, ctx + " credits button overflows box");

            ZaynrWelcomeScreen.Layout wl = ZaynrWelcomeScreen.computeLayout(w, h);
            assertTrue(wl.boxX() >= 0, ctx + " welcome boxX clipped");
            assertTrue(wl.boxY() >= 0, ctx + " welcome boxY clipped");
            assertTrue(wl.boxX() + wl.boxWidth() <= w, ctx + " welcome box right clipped");
            assertTrue(wl.boxY() + wl.boxHeight() <= h, ctx + " welcome box bottom clipped");
            assertTrue(wl.creditY() > wl.lastFeatureBottom(), ctx + " welcome credit overlaps last feature line");
            assertTrue(wl.creditY() + wl.creditMaxHeight() <= wl.buttonY() - 2, ctx + " welcome credit covered by bottom buttons");
            assertTrue(wl.buttonY() + wl.buttonH() <= wl.boxY() + wl.boxHeight() - 4, ctx + " welcome buttons overflow box");
        }
    }

    private JsonObject loadLocale(String locale) throws Exception {
        InputStream stream = getClass().getResourceAsStream("/assets/zaynr/lang/" + locale);
        assertNotNull(stream, locale + " must exist");
        return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), JsonObject.class);
    }

    private static int estimateMcTextWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            width += switch (c) {
                case 'i', '!', '.', ',', ':', ';', '\'', '|' -> 2;
                case 'l', 'í', 'Í' -> 3;
                case ' ', 't', 'I', '[', ']' -> 4;
                case 'f', 'k', '(', ')', '<', '>', '{', '}' -> 5;
                default -> 6;
            };
        }
        return width;
    }

    private static int countPlaceholders(String value) {
        int count = 0;
        int idx = 0;
        while ((idx = value.indexOf("%s", idx)) != -1) {
            count++;
            idx += 2;
        }
        return count;
    }

    @org.junit.jupiter.api.Test
    void guardSelectFormPropertiesBecomeCyclingSelects() {
        java.util.Map<String, String> properties = new java.util.LinkedHashMap<>();
        properties.put("selectKeys", "member,level");
        properties.put("select.member.label", "Member");
        properties.put("select.member.options", "[{\"id\":\"u1\",\"label\":\"Notch: Build\"},{\"id\":\"u2\",\"label\":\"Jeb: Access\"}]");
        properties.put("select.member.initial", "u2");
        properties.put("select.level.label", "Trust level");
        properties.put("select.level.options", "broken");
        java.util.List<dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.Select> selects =
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.parseSelects(properties);
        org.junit.jupiter.api.Assertions.assertEquals(1, selects.size());
        org.junit.jupiter.api.Assertions.assertEquals("u2", selects.get(0).initial());
        org.junit.jupiter.api.Assertions.assertEquals("Notch: Build", selects.get(0).options().get(0).label());
    }

    @Test
    void helloWaitsForChannelRegistrationAndRetriesUntilWelcome() {
        ZaynrUiManager.resetSessionState();
        ZaynrUiManager.scheduleHello();
        int sent = 0;
        int firstAt = -1;
        int total = ZaynrUiManager.HELLO_DELAY_TICKS + ZaynrUiManager.HELLO_RETRY_TICKS * ZaynrUiManager.HELLO_ATTEMPTS + 10;
        for (int tick = 1; tick <= total; tick++) {
            if (ZaynrUiManager.helloDue()) {
                sent++;
                if (firstAt < 0) {
                    firstAt = tick;
                }
            }
        }
        org.junit.jupiter.api.Assertions.assertEquals(ZaynrUiManager.HELLO_DELAY_TICKS, firstAt);
        org.junit.jupiter.api.Assertions.assertEquals(ZaynrUiManager.HELLO_ATTEMPTS, sent);

        ZaynrUiManager.resetSessionState();
        ZaynrUiManager.scheduleHello();
        for (int tick = 1; tick <= ZaynrUiManager.HELLO_DELAY_TICKS; tick++) {
            ZaynrUiManager.helloDue();
        }
        ZaynrUiManager.applyProfilePayload("{\"profile\":\"consumer\"}");
        for (int tick = 0; tick < ZaynrUiManager.HELLO_RETRY_TICKS * 3; tick++) {
            org.junit.jupiter.api.Assertions.assertFalse(ZaynrUiManager.helloDue());
        }
        ZaynrUiManager.resetSessionState();
    }

    @Test
    void serverMenusUseLabelledDialogButtonsThatFitTheScreen() {
        org.junit.jupiter.api.Assertions.assertEquals(1, dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.columnsFor(3));
        org.junit.jupiter.api.Assertions.assertEquals(2, dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.columnsFor(22));
        dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.Layout small =
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(427, 240, 6, 0, false, 22);
        org.junit.jupiter.api.Assertions.assertTrue(small.cardY() >= 6 && small.cardY() + small.cardHeight() <= 240 - 6);
        org.junit.jupiter.api.Assertions.assertEquals(11, small.totalRows());
        org.junit.jupiter.api.Assertions.assertTrue(small.visibleRows() >= 1 && small.visibleRows() < small.totalRows());
        org.junit.jupiter.api.Assertions.assertTrue(small.buttonWidth() >= 120, "labels need room: " + small.buttonWidth());
        dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.Layout large =
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(960, 540, 2, 2, true, 4);
        org.junit.jupiter.api.Assertions.assertEquals(large.totalRows(), large.visibleRows());
        org.junit.jupiter.api.Assertions.assertTrue(large.buttonsY() > large.fieldsY());
        org.junit.jupiter.api.Assertions.assertEquals(0f, dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.fadeProgress(0L));
        org.junit.jupiter.api.Assertions.assertEquals(1f, dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.fadeProgress(1000L));
    }

    @Test
    void dangerButtonsGoLast() {
        dev.zellys.zaynr.ui.model.MenuItem del = new dev.zellys.zaynr.ui.model.MenuItem(0, "minecraft:barrier", "Delete", List.of(), 1, "a0");
        del.getProperties().put("role", "danger");
        dev.zellys.zaynr.ui.model.MenuItem ok = new dev.zellys.zaynr.ui.model.MenuItem(1, "minecraft:book", "List", List.of(), 1, "a1");
        List<dev.zellys.zaynr.ui.model.MenuItem> out = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.dangerLast(List.of(del, ok));
        org.junit.jupiter.api.Assertions.assertSame(ok, out.get(0));
        org.junit.jupiter.api.Assertions.assertSame(del, out.get(1));
    }

    @Test
    void menuCardSizeIsASettingWithTheOldSizeAsDefault() {
        var menu = ZaynrConfig.get().menu;
        int width = menu.menuWidth;
        int height = menu.menuHeight;
        try {
            org.junit.jupiter.api.Assertions.assertEquals(460, new ZaynrConfig().menu.menuWidth);
            org.junit.jupiter.api.Assertions.assertEquals(320, new ZaynrConfig().menu.menuHeight);
            menu.menuWidth = 460;
            menu.menuHeight = 320;
            var base = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(960, 540, 1, 0, 0, 4, 1, 100, 0);
            org.junit.jupiter.api.Assertions.assertEquals(460, base.cardWidth());
            org.junit.jupiter.api.Assertions.assertEquals(320, base.cardHeight());
            menu.menuWidth = 520;
            menu.menuHeight = 380;
            var bigger = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(960, 540, 1, 0, 0, 4, 1, 100, 0);
            org.junit.jupiter.api.Assertions.assertEquals(520, bigger.cardWidth());
            org.junit.jupiter.api.Assertions.assertEquals(380, bigger.cardHeight());
            menu.menuWidth = 5000;
            menu.menuHeight = -3;
            org.junit.jupiter.api.Assertions.assertEquals(ZaynrConfig.MAX_MENU_WIDTH, ZaynrConfig.menuWidth());
            org.junit.jupiter.api.Assertions.assertEquals(ZaynrConfig.MIN_MENU_HEIGHT, ZaynrConfig.menuHeight());
            var small = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(300, 200, 1, 0, 0, 4, 1, 100, 0);
            org.junit.jupiter.api.Assertions.assertTrue(small.cardWidth() <= 300 - 16 && small.cardHeight() <= 200 - 12);
        } finally {
            menu.menuWidth = width;
            menu.menuHeight = height;
        }
    }

    @Test
    void menuCardKeepsOneFixedSizeOnEveryScreen() {
        var few = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(640, 360, 1, 0, 0, 4, 1, 100, 0);
        var many = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(640, 360, 4, 0, 0, 40, 2, 100, 0);
        var wideLabels = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(640, 360, 1, 0, 0, 10, 2, 400, 420);
        org.junit.jupiter.api.Assertions.assertEquals(few.cardWidth(), many.cardWidth());
        org.junit.jupiter.api.Assertions.assertEquals(few.cardWidth(), wideLabels.cardWidth());
        org.junit.jupiter.api.Assertions.assertEquals(few.cardHeight(), many.cardHeight());
        org.junit.jupiter.api.Assertions.assertEquals(few.cardX(), many.cardX());
        org.junit.jupiter.api.Assertions.assertEquals(few.cardY(), many.cardY());
        org.junit.jupiter.api.Assertions.assertTrue(many.cardWidth() <= 640 - 16 && many.cardHeight() <= 360 - 12);
        // A label too wide for its column takes a whole row instead of widening the card.
        org.junit.jupiter.api.Assertions.assertTrue(dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.spansRow(420, 640, 2));
        org.junit.jupiter.api.Assertions.assertFalse(dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.spansRow(100, 640, 2));
        // A small screen still fits.
        var small = dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.computeLayout(300, 200, 1, 0, 0, 10, 1, 100, 0);
        org.junit.jupiter.api.Assertions.assertTrue(small.cardWidth() <= 300 - 16 && small.cardHeight() <= 200 - 12);
    }

    @org.junit.jupiter.api.Test
    void liveSearchMatchesEveryWordWithoutAccentsAndOnlyHiddenResults() {
        var plain = new dev.zellys.zaynr.ui.model.MenuItem(0, "minecraft:paper", "Home", java.util.List.of(), 1, "a0");
        var result = new dev.zellys.zaynr.ui.model.MenuItem(1, "minecraft:paper", "Timeout", java.util.List.of(), 1, "a1");
        result.getProperties().put("live", "auth login timeout seconds tiempo de inicio de sesion");
        var items = java.util.List.of(plain, result);
    

        org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(result),
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.liveMatches(items, "Sesión login"));
        org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(),
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.liveMatches(items, "login banana"));
        org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(),
            dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.liveMatches(items, " "));
    }

    @org.junit.jupiter.api.Test
    void theLastButtonOfARowCoversTheEmptyCellsAfterIt() {
        var item = new dev.zellys.zaynr.ui.model.MenuItem(0, "minecraft:paper", "A", java.util.List.of(), 1, "a0");
        var slots = java.util.Arrays.asList(item, item, item, null, item);
        var screen = java.util.stream.IntStream.of(0, 1, 2, 4)
            .map(i -> dev.zellys.zaynr.ui.screen.ZaynrMenuScreen.span(slots, i, 2)).boxed().toList();
        org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(1, 1, 2, 2), screen);
    }
}
