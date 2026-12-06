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
package dev.zellys.zaynr.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.ui.model.MenuAction;
import dev.zellys.zaynr.ui.model.MenuModel;
import dev.zellys.zaynr.ui.network.ZaynrPayload;
import dev.zellys.zaynr.ui.screen.ZaynrMenuScreen;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ZaynrUiManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("zaynr");
    private static final Gson GSON = new GsonBuilder().create();
    private static final String SUBPROTOCOL = "ui/v1";
    public static final String PROFILE_CONSUMER = "consumer";
    public static final String PROFILE_FOCUSED = "focused";
    public static final List<String> SUPPORTED_FEATURES = List.of(
        "ui_menus",
        "hub",
        "auth_gate",
        "animations",
        "custom_title"
    );
    private static final Set<String> SUPPORTED_FEATURE_SET = Collections.unmodifiableSet(new LinkedHashSet<>(SUPPORTED_FEATURES));

    private static boolean initialized = false;
    private static volatile dev.zellys.zaynr.ui.model.HubDataModel lastHubData = new dev.zellys.zaynr.ui.model.HubDataModel();
    private static volatile boolean authModuleActive = false;
    private static volatile boolean authAuthenticated = false;
    private static volatile boolean authRegistered = false;
    private static volatile String authError = "";
    private static volatile String activeProfile = PROFILE_CONSUMER;
    private static volatile Set<String> activeFeatures = SUPPORTED_FEATURE_SET;
    private static volatile boolean connectedToNexus = false;

    public record AuthStatusUpdate(boolean active, boolean authenticated, boolean registered, String error) {
    }

    private ZaynrUiManager() {}

    public static dev.zellys.zaynr.ui.model.HubDataModel getLastHubData() {
        return lastHubData;
    }

    public static boolean isAuthModuleActive() {
        return authModuleActive;
    }

    public static boolean isAuthAuthenticated() {
        return authAuthenticated;
    }

    public static boolean isAuthRegistered() {
        return authRegistered;
    }

    public static String getAuthError() {
        return authError;
    }

    public static String getActiveProfile() {
        return activeProfile;
    }

    public static Set<String> getActiveFeatures() {
        return activeFeatures;
    }

    public static boolean isHelloSent() {
        return helloSent;
    }

    public static boolean isConnectedToNexus() {
        return connectedToNexus;
    }

    public static boolean isFeatureEnabled(String featureId) {
        if (featureId == null || featureId.isBlank()) {
            return false;
        }
        return activeFeatures.contains(featureId.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isAuthGateActive() {
        return isFeatureEnabled("auth_gate") && authModuleActive && !authAuthenticated;
    }

    private static volatile boolean helloSent;
    public static final int HELLO_DELAY_TICKS = 20;
    public static final int HELLO_RETRY_TICKS = 40;
    public static final int HELLO_ATTEMPTS = 3;
    private static volatile int helloCountdown = -1;
    private static volatile int helloAttempts;

    public static void scheduleHello() {
        helloCountdown = HELLO_DELAY_TICKS;
        helloAttempts = 0;
    }

    public static boolean helloDue() {
        if (helloCountdown < 0) {
            return false;
        }
        if (connectedToNexus) {
            helloCountdown = -1;
            return false;
        }
        if (--helloCountdown > 0) {
            return false;
        }
        helloAttempts++;
        helloCountdown = helloAttempts < HELLO_ATTEMPTS ? HELLO_RETRY_TICKS : -1;
        return true;
    }

    public static void resetSessionState() {
        helloSent = false;
        helloCountdown = -1;
        helloAttempts = 0;
        authModuleActive = false;
        authAuthenticated = false;
        authRegistered = false;
        authError = "";
        activeProfile = PROFILE_CONSUMER;
        activeFeatures = SUPPORTED_FEATURE_SET;
        connectedToNexus = false;
        lastHubData = new dev.zellys.zaynr.ui.model.HubDataModel();
    }

    public static void applyProfilePayload(String data) {
        if (data == null || data.isBlank()) {
            return;
        }
        Map<?, ?> map = GSON.fromJson(data, Map.class);
        if (map == null) {
            return;
        }
        connectedToNexus = true;
        Object rawProfile = map.get("profile");
        if (rawProfile instanceof String p && PROFILE_FOCUSED.equalsIgnoreCase(p.trim())) {
            activeProfile = PROFILE_FOCUSED;
        } else {
            activeProfile = PROFILE_CONSUMER;
        }
        if (map.get("features") instanceof Iterable<?> rawList) {
            LinkedHashSet<String> intersection = new LinkedHashSet<>();
            for (Object entry : rawList) {
                if (entry instanceof String s && !s.isBlank()) {
                    String normalized = s.trim().toLowerCase(Locale.ROOT);
                    if (SUPPORTED_FEATURE_SET.contains(normalized)) {
                        intersection.add(normalized);
                    }
                }
            }
            activeFeatures = Collections.unmodifiableSet(intersection);
        } else {
            activeFeatures = SUPPORTED_FEATURE_SET;
        }
    }

    public static AuthStatusUpdate applyAuthStatusPayload(String data) {
        Map<?, ?> map = GSON.fromJson(data, Map.class);
        if (map == null) {
            return new AuthStatusUpdate(authModuleActive, authAuthenticated, authRegistered, authError);
        }
        boolean authenticated = Boolean.TRUE.equals(map.get("authenticated"));
        boolean active = map.containsKey("active") ? Boolean.TRUE.equals(map.get("active")) : (!authenticated || authModuleActive);
        boolean registered = map.containsKey("registered") ? Boolean.TRUE.equals(map.get("registered")) : authRegistered;
        String error = !authenticated && map.get("error") instanceof String e ? e : "";

        authModuleActive = active;
        authAuthenticated = authenticated;
        authRegistered = registered;
        authError = error;
        return new AuthStatusUpdate(active, authenticated, registered, error);
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        PayloadTypeRegistry.clientboundPlay().register(ZaynrPayload.TYPE, ZaynrPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ZaynrPayload.TYPE, ZaynrPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(ZaynrPayload.TYPE, ZaynrUiManager::handleIncomingPayload);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            resetSessionState();
            scheduleHello();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (helloDue()) {
                sendHello();
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> resetSessionState());
        ZaynrConfig.setSaveListener(ZaynrUiManager::sendMenuMode);
    }

    /** True when both models carry the same non-empty menu id; a payload without an id never matches. */
    public static boolean isSameMenu(MenuModel updated, MenuModel current) {
        return !updated.getMenuId().isEmpty() && updated.getMenuId().equals(current.getMenuId());
    }

    public static boolean shouldOpenScreenOnUpdate(boolean isMatchingMenuScreen, String menuMode) {
        return !isMatchingMenuScreen && !"vanilla".equalsIgnoreCase(menuMode);
    }

    public static void handleIncomingPayload(ZaynrPayload payload, ClientPlayNetworking.Context context) {
        if (!SUBPROTOCOL.equals(payload.subprotocol())) {
            return;
        }

        String type = payload.messageType();
        String data = payload.data();

        switch (type) {
            case "open" -> {
                try {
                    MenuModel model = GSON.fromJson(data, MenuModel.class);
                    if (model == null) {
                        return;
                    }
                    if (!isFeatureEnabled("ui_menus") || "vanilla".equalsIgnoreCase(ZaynrConfig.get().menu.mode) || isAuthGateActive()) {
                        return;
                    }
                    Minecraft client = context.client();
                    client.execute(() -> {
                        if (client.gui != null) {
                            client.gui.setScreen(new ZaynrMenuScreen(model));
                        }
                    });
                } catch (Exception e) {
                    LOGGER.error("[Zaynr] Failed to parse open menu model", e);
                }
            }
            case "update" -> {
                try {
                    MenuModel updated = GSON.fromJson(data, MenuModel.class);
                    if (updated == null || updated.getMenuId().isEmpty()) {
                        return;
                    }
                    Minecraft client = context.client();
                    client.execute(() -> {
                        if (client.gui == null) {
                            return;
                        }
                        if (client.gui.screen() instanceof ZaynrMenuScreen menuScreen
                                && isSameMenu(updated, menuScreen.getModel())) {
                            if (isFeatureEnabled("ui_menus")) {
                                menuScreen.updateModel(updated);
                            } else {
                                client.gui.setScreen(null);
                            }
                        } else if (isFeatureEnabled("ui_menus") && !isAuthGateActive() && shouldOpenScreenOnUpdate(false, ZaynrConfig.get().menu.mode)) {
                            client.gui.setScreen(new ZaynrMenuScreen(updated));
                        }
                    });
                } catch (Exception e) {
                    LOGGER.error("[Zaynr] Failed to process menu update", e);
                }
            }
            case "close" -> {
                Minecraft client = context.client();
                client.execute(() -> {
                    if (client.gui != null && client.gui.screen() instanceof ZaynrMenuScreen) {
                        client.gui.setScreen(null);
                    }
                });
            }
            case "open_hub" -> {
                if (!isFeatureEnabled("hub")) {
                    return;
                }
                Minecraft client = context.client();
                client.execute(() -> {
                    if (client.gui == null) {
                        return;
                    }
                    if (client.gui.screen() instanceof ZaynrMenuScreen menuScreen) {
                        menuScreen.onClose();
                    }
                    requestHubData();
                    client.gui.setScreen(new dev.zellys.zaynr.gui.ZaynrInGameMenuScreen(null));
                });
            }
            case "hub_data" -> {
                if (!isFeatureEnabled("hub")) {
                    return;
                }
                try {
                    dev.zellys.zaynr.ui.model.HubDataModel hubData = GSON.fromJson(data, dev.zellys.zaynr.ui.model.HubDataModel.class);
                    if (hubData != null) {
                        lastHubData = hubData;
                        Minecraft client = context.client();
                        client.execute(() -> {
                            if (client.gui != null && client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrInGameMenuScreen hubScreen) {
                                hubScreen.updateHubData(hubData);
                            }
                        });
                    }
                } catch (Exception e) {
                    LOGGER.error("[Zaynr] Failed to parse hub data", e);
                }
            }
            case "auth_status" -> {
                try {
                    AuthStatusUpdate status = applyAuthStatusPayload(data);
                    Minecraft client = context.client();
                    client.execute(() -> {
                        if (client.gui == null) {
                            return;
                        }
                        if (!isFeatureEnabled("auth_gate") || !status.active() || status.authenticated()) {
                            if (client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrAuthScreen) {
                                client.gui.setScreen(null);
                            }
                        } else if (client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrAuthScreen authScreen) {
                            authScreen.updateStatus(status.registered(), status.error());
                        } else {
                            client.gui.setScreen(new dev.zellys.zaynr.gui.ZaynrAuthScreen(status.registered(), status.error()));
                        }
                    });
                } catch (Exception e) {
                    LOGGER.error("[Zaynr] Failed to parse auth status", e);
                }
            }
            case "feedback" -> routeFeedback(context.client(), data, "info");
            case "welcome", "profile_update" -> {
                try {
                    applyProfilePayload(data);
                    LOGGER.info("[Zaynr] Active profile updated to {} ({} features)", activeProfile, activeFeatures.size());
                    Minecraft client = context.client();
                    client.execute(() -> {
                        if (client.gui == null) {
                            return;
                        }
                        if (!isFeatureEnabled("ui_menus") && client.gui.screen() instanceof ZaynrMenuScreen) {
                            client.gui.setScreen(null);
                        } else if (!isFeatureEnabled("auth_gate") && client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrAuthScreen) {
                            client.gui.setScreen(null);
                        } else if (!isFeatureEnabled("hub") && client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrInGameMenuScreen) {
                            client.gui.setScreen(null);
                        }
                    });
                } catch (Exception e) {
                    LOGGER.warn("[Zaynr] Failed to parse profile payload", e);
                }
            }
            case "error" -> {
                LOGGER.warn("[Zaynr] Server UI error: {}", data);
                routeFeedback(context.client(), data, "error");
            }
            default -> {}
        }
    }

    private static void routeFeedback(Minecraft client, String data, String defaultStatus) {
        try {
            Map<?, ?> map = GSON.fromJson(data, Map.class);
            if (map == null || !(map.get("message") instanceof String msg) || msg.isBlank()) {
                return;
            }
            String status = map.get("status") instanceof String s ? s : defaultStatus;
            client.execute(() -> {
                if (client.gui != null && client.gui.screen() instanceof dev.zellys.zaynr.gui.ZaynrInGameMenuScreen hubScreen) {
                    hubScreen.handleServerMessage(msg, status);
                }
            });
        } catch (Exception e) {
            LOGGER.debug("[Zaynr] Ignoring non-JSON feedback payload: {}", data);
        }
    }

    public static void sendAuthSubmit(String action, String password) {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put("action", action);
        map.put("password", password);
        String json = GSON.toJson(map);
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "auth_submit", json));
    }

    /** Mod version from fabric.mod.json; the single source for UI and handshake. */
    public static String modVersion() {
        return FabricLoader.getInstance()
            .getModContainer("zaynr")
            .map(c -> c.getMetadata().getVersion().getFriendlyString())
            .orElse("dev");
    }

    public static String buildHelloPayload(String modVersion, String menuMode) {
        Map<String, Object> helloMap = new LinkedHashMap<>();
        helloMap.put("protocol", SUBPROTOCOL);
        helloMap.put("version", modVersion != null && !modVersion.isBlank() ? modVersion : "dev");
        helloMap.put("client", "fabric");
        helloMap.put("mode", menuMode != null && !menuMode.isBlank() ? menuMode : "custom");
        helloMap.put("features", SUPPORTED_FEATURES);
        return GSON.toJson(helloMap);
    }

    public static void sendHello() {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        String json = buildHelloPayload(modVersion(), ZaynrConfig.get().menu.mode);
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "hello", json));
        helloSent = true;
    }

    public static void sendMenuMode() {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        Map<String, Object> modeMap = new HashMap<>();
        modeMap.put("mode", ZaynrConfig.get().menu.mode);
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "menu_mode", GSON.toJson(modeMap)));
    }

    /** Tells the server the next menu comes from the K screen, so its Back returns here. */
    public static void sendOrigin(String origin) {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "origin", GSON.toJson(Map.of("origin", origin))));
    }

    public static void requestHubData() {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "request_hub", "{}"));
    }

    public static void sendAction(String menuId, String actionId, int slot, String clickType, Map<String, String> values) {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        MenuAction action = new MenuAction(menuId, actionId, slot, clickType, values != null ? values : Collections.emptyMap());
        String json = GSON.toJson(action);
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "action", json));
    }

    public static void sendClose(String menuId) {
        if (!ClientPlayNetworking.canSend(ZaynrPayload.TYPE)) {
            return;
        }
        ClientPlayNetworking.send(new ZaynrPayload(SUBPROTOCOL, "close", menuId != null ? menuId : ""));
    }
}
