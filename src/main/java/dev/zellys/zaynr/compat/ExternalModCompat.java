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
package dev.zellys.zaynr.compat;

import net.fabricmc.loader.api.FabricLoader;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ExternalModCompat {

    public static final String CHAT_ANIMATION = "chatanimation";
    public static final String SMOOTH_GUI = "smoothgui";
    public static final String SMOOTH_HUD = "smoothhud";
    public static final String SMOOTH_JOIN = "smoothjoin";
    public static final String SMOOTH_SCROLL = "smoothscroll";
    public static final String SMOOTH_SCROLLING_REFURBISHED = "smoothscrollingrefurbished";
    public static final String SMOOTH_SWAPPING = "smoothswapping";
    public static final String SMOOTH_TEXTURE_FIX = "smoothtexturefix";
    public static final String CINEMATIC_RESPAWN = "cinematic_respawn";
    public static final String CINEMATIC_INTERACTIONS = "cinematic";
    public static final String CINEMATIC_ZOOM = "cinematiczoom";
    public static final String IMMERSIVE_UI = "immersiveui";
    public static final String IMMERSIVE_HOTBAR = "immersive-hotbar";
    public static final String IMMERSIVE_OVERLAYS = "immersiveoverlays";
    public static final String ANIMATED_HEARTS = "animatedhearts";
    public static final String SMOOTH_PLAYER_ANIMATIONS = "smoothplayeranimations";
    public static final String FANCY_WORLD_ANIMATIONS = "fwa";
    public static final String MOD_MENU = "modmenu";

    private ExternalModCompat() {}

    public static boolean isModLoaded(String modId) {
        if (modId == null || modId.isEmpty()) {
            return false;
        }
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static boolean isChatAnimationLoaded() {
        return isModLoaded(CHAT_ANIMATION);
    }

    public static boolean isSmoothGuiLoaded() {
        return isModLoaded(SMOOTH_GUI);
    }

    public static boolean isSmoothHudLoaded() {
        return isModLoaded(SMOOTH_HUD);
    }

    public static boolean isSmoothJoinLoaded() {
        return isModLoaded(SMOOTH_JOIN);
    }

    public static boolean isSmoothScrollLoaded() {
        return isModLoaded(SMOOTH_SCROLL) || isModLoaded(SMOOTH_SCROLLING_REFURBISHED);
    }

    public static boolean isSmoothSwappingLoaded() {
        return isModLoaded(SMOOTH_SWAPPING);
    }

    public static boolean isSmoothTextureFixLoaded() {
        return isModLoaded(SMOOTH_TEXTURE_FIX);
    }

    public static boolean isCinematicRespawnLoaded() {
        return isModLoaded(CINEMATIC_RESPAWN);
    }

    public static boolean isCinematicInteractionsLoaded() {
        return isModLoaded(CINEMATIC_INTERACTIONS);
    }

    public static boolean isCinematicZoomLoaded() {
        return isModLoaded(CINEMATIC_ZOOM);
    }

    public static boolean isImmersiveUiLoaded() {
        return isModLoaded(IMMERSIVE_UI);
    }

    public static boolean isImmersiveHotbarLoaded() {
        return isModLoaded(IMMERSIVE_HOTBAR);
    }

    public static boolean isImmersiveOverlaysLoaded() {
        return isModLoaded(IMMERSIVE_OVERLAYS);
    }

    public static boolean isAnimatedHeartsLoaded() {
        return isModLoaded(ANIMATED_HEARTS);
    }

    public static boolean isSmoothPlayerAnimationsLoaded() {
        return isModLoaded(SMOOTH_PLAYER_ANIMATIONS);
    }

    public static boolean isFancyWorldAnimationsLoaded() {
        return isModLoaded(FANCY_WORLD_ANIMATIONS);
    }

    public static boolean isModMenuLoaded() {
        return isModLoaded(MOD_MENU);
    }

    public static Map<String, Boolean> getLoadedStatusMap() {
        Map<String, Boolean> status = new LinkedHashMap<>();
        status.put(CHAT_ANIMATION, isChatAnimationLoaded());
        status.put(SMOOTH_GUI, isSmoothGuiLoaded());
        status.put(SMOOTH_HUD, isSmoothHudLoaded());
        status.put(SMOOTH_JOIN, isSmoothJoinLoaded());
        status.put(SMOOTH_SCROLL, isModLoaded(SMOOTH_SCROLL));
        status.put(SMOOTH_SCROLLING_REFURBISHED, isModLoaded(SMOOTH_SCROLLING_REFURBISHED));
        status.put(SMOOTH_SWAPPING, isSmoothSwappingLoaded());
        status.put(SMOOTH_TEXTURE_FIX, isSmoothTextureFixLoaded());
        status.put(CINEMATIC_RESPAWN, isCinematicRespawnLoaded());
        status.put(CINEMATIC_INTERACTIONS, isCinematicInteractionsLoaded());
        status.put(CINEMATIC_ZOOM, isCinematicZoomLoaded());
        status.put(IMMERSIVE_UI, isImmersiveUiLoaded());
        status.put(IMMERSIVE_HOTBAR, isImmersiveHotbarLoaded());
        status.put(IMMERSIVE_OVERLAYS, isImmersiveOverlaysLoaded());
        status.put(ANIMATED_HEARTS, isAnimatedHeartsLoaded());
        status.put(SMOOTH_PLAYER_ANIMATIONS, isSmoothPlayerAnimationsLoaded());
        status.put(FANCY_WORLD_ANIMATIONS, isFancyWorldAnimationsLoaded());
        status.put(MOD_MENU, isModMenuLoaded());
        return status;
    }
}
