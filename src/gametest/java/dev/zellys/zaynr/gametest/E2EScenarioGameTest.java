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
package dev.zellys.zaynr.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zellys.zaynr.config.ZaynrConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class E2EScenarioGameTest implements FabricClientGameTest {
    private static final String SERVER_ENV = "ZC_E2E_SERVER";
    private static final int JOIN_TIMEOUT_TICKS = 1200;
    private static final String E2E = "zg debug e2e ";
    private static final List<String> MESSAGES = new CopyOnWriteArrayList<>();
    private static boolean listening;

    private static final List<String> BACK = List.of("Back", "Atrás", "Volver");
    private static final List<String> NEXT = List.of("Next >", "Siguiente >", "▶", "►");
    private static final List<String> NEXUS_NEXT = List.of("Siguiente", "Next", "►");
    private static final List<String> NEXUS_PREV = List.of("Anterior", "Previous", "◄");
    private static final List<String> PREV = List.of("< Previous", "< Anterior", "◀", "◄");

    @Override
    public void runTest(ClientGameTestContext context) {
        String address = System.getenv(SERVER_ENV);
        if (address == null || address.isBlank()) {
            return;
        }
        if (!listening) {
            listening = true;
            ClientReceiveMessageEvents.GAME.register((message, overlay) -> MESSAGES.add(message.getString()));
            ActionBar.listen(MESSAGES::add);
        }
        String previousMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client,
            ServerAddress.parseString(address), new ServerData("e2e", address, ServerData.Type.OTHER), false, null));
        context.waitFor(client -> client.player != null && client.level != null, JOIN_TIMEOUT_TICKS);
        context.waitTicks(100);

        cmd(context, "gamerule keep_inventory false", "gamemode creative", "clear @s", "time set day", "weather clear",
            "tp @s 405 230 405");
        context.runOnClient(client -> client.player.getAbilities().flying = true);
        context.waitTicks(60);
        cmd(context, "fill 386 199 386 424 199 424 stone", "fill 386 200 386 424 200 424 stone", "fill 386 201 386 424 210 424 air");

        claimFlow(context);
        nonMemberFlags(context);
        secondParty(context);
        playerVersusPlayer(context);
        guideBook(context);
        greetings(context);
        for (String mode : List.of("vanilla", "custom")) {
            navigation(context, mode);
        }
        for (String mode : List.of("vanilla", "custom")) {
            nexusNavigation(context, mode);
        }
        nexusCommands(context);
        setMode(context, previousMode);
        graves(context);
        useMenus(context);
        stoneMenu(context);
        plainPlayerReplies(context);
        setMode(context, previousMode);

        cmd(context, E2E + "report e2e-done pass");
        context.waitTicks(20);
        context.runOnClient(client -> client.disconnect(new TitleScreen(), false));
        context.waitFor(client -> client.level == null, JOIN_TIMEOUT_TICKS);
        context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
        context.waitTicks(5);
    }

    private static void claimFlow(ClientGameTestContext context) {
        setMode(context, "vanilla");
        cmd(context, "zg claim");
        report(context, "claim-no-claim-dialog", waitForScreen(context) && labels(context).stream().anyMatch(l -> l.contains("tool") || l.contains("herramienta")),
            String.join("|", labels(context)));
        shot(context, "guard_claim_no_claim_vanilla");
        closeScreen(context);
        cmd(context, "zg claim help", "zg region help");
        shot(context, "guard_module_help_chat_vanilla");
        cmd(context, "zg claim wand");
        slot(context, 0);
        cmd(context, E2E + "assert claim-wand-held holding golden_shovel");
        rightClickBlockBelow(context, 400, 400);
        rightClickBlockBelow(context, 410, 410);
        cmd(context, "tp @s 405 201 405 0 -90");
        sneakRightClick(context);
        cmd(context, E2E + "assert claim-create claim 405 200 405",
            E2E + "assert claim-create-bounds bounds 405 200 405 400 400 410 410");
        cmd(context, "zg claim wand");
        slot(context, 0);
        rightClickBlockBelow(context, 410, 410);
        rightClickBlockBelow(context, 414, 414);
        note(context, "resize");
        cmd(context, E2E + "assert claim-resize bounds 405 200 405 400 400 414 414");
        cmd(context, "zg claim wand", "zg claim subdivide");
        slot(context, 0);
        rightClickBlockBelow(context, 401, 401);
        rightClickBlockBelow(context, 404, 404);
        note(context, "subdivide");
        cmd(context, E2E + "assert claim-subdivide subclaim 402 200 402",
            E2E + "assert claim-parent-kept claim 412 200 412");
        cmd(context, "zg claim");
        report(context, "claim-menu-opens", waitForScreen(context), screenName(context));
        closeScreen(context);
    }

    private static void nonMemberFlags(ClientGameTestContext context) {
        cmd(context, E2E + "bypass off", "item replace entity @s hotbar.1 with stone",
            "setblock 409 201 406 oak_door[half=lower]", "setblock 409 202 406 oak_door[half=upper]");
        slot(context, 1);
        look(context, 412, 201, 408, 414.5, 200.5, 408.5);
        click(context, 1);
        context.waitTicks(10);
        note(context, "control-build");
        cmd(context, E2E + "assert control-owner-builds block 414 201 408 stone");
        look(context, 412, 201, 408, 409.5, 201.5, 406.5);
        click(context, 1);
        context.waitTicks(10);
        cmd(context, E2E + "assert control-owner-uses-door data 409 201 406 open=true");
        look(context, 412, 201, 408, 414.5, 201.5, 408.5);
        click(context, 0);
        context.waitTicks(10);
        cmd(context, E2E + "assert control-owner-breaks block 414 201 408 air", E2E + "bypass on");
        cmd(context, "tp @s 412 201 408 0 90", E2E + "owner stranger", E2E + "bypass off",
            "summon cow 409 201 410 {NoAI:1b,Tags:[\"e2e_cow\"]}",
            "setblock 412 201 411 chest", "fill 409 201 406 409 202 406 air", "setblock 409 201 406 oak_door[half=lower]", "setblock 409 202 406 oak_door[half=upper]",
            "item replace entity @s hotbar.1 with stone", "item replace entity @s hotbar.2 with flint_and_steel",
            "item replace entity @s hotbar.3 with water_bucket");
        slot(context, 0);
        look(context, 412, 201, 408, 412.5, 200.5, 408.5);
        click(context, 0);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-break block 412 200 408 stone");

        slot(context, 1);
        look(context, 412, 201, 408, 414.5, 200.5, 408.5);
        click(context, 1);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-build block 414 201 408 air");

        slot(context, 2);
        click(context, 1);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-fire block 414 201 408 air");

        slot(context, 3);
        click(context, 1);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-bucket block 414 201 408 air");

        slot(context, 0);
        look(context, 412, 201, 408, 412.5, 201.5, 411.5);
        click(context, 1);
        context.waitTicks(15);
        boolean container = context.computeOnClient(client -> client.gui.screen() instanceof AbstractContainerScreen<?>);
        report(context, "flag-chest-access", !container, "container screen opened");
        closeScreen(context);

        look(context, 412, 201, 408, 409.5, 201.5, 406.5);
        click(context, 1);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-use data 409 201 406 open=false");

        look(context, 412, 201, 408, 409.5, 201.6, 410.5);
        click(context, 0);
        context.waitTicks(10);
        cmd(context, E2E + "assert flag-animals healthy e2e_cow");

        cmd(context, "summon cow 406 201 412 {NoAI:1b,Tags:[\"e2e_tnt_cow\"]}", "summon tnt 407 201 410 {fuse:20}");
        context.waitTicks(60);
        cmd(context, E2E + "assert flag-tnt-blocks block 407 200 410 stone",
            E2E + "assert flag-tnt-blocks-near block 408 200 411 stone",
            E2E + "assert flag-tnt-entities healthy e2e_tnt_cow",
            E2E + "bypass on", E2E + "owner me", "kill @e[tag=e2e_cow]", "kill @e[tag=e2e_tnt_cow]");
    }

    /**
     * Mob griefing (a real zombie trampling farmland, with a control outside the claim) and item drop and
     * pickup as a non-member.
     */
    private static void secondParty(ClientGameTestContext context) {
        // Adult zombies only: a baby is too small to trample farmland and one in twenty spawns as one.
        cmd(context, "gamemode creative", "tp @s 405 206 405",
            "setblock 406 200 406 farmland[moisture=7]", "setblock 420 200 420 farmland[moisture=7]",
            "summon zombie 406.5 205 406.5 {IsBaby:0b}", "summon zombie 420.5 205 420.5 {IsBaby:0b}");
        context.waitTicks(60);
        cmd(context, E2E + "assert flag-mob-griefing block 406 200 406 farmland",
            E2E + "assert flag-mob-griefing-control block 420 200 420 dirt", "kill @e[type=zombie]",
            "kill @e[type=item]", "setblock 406 200 406 stone", "setblock 420 200 420 stone");

        cmd(context, "tp @s 407 201 407", "gamemode survival", "clear @s", "give @s diamond 1", E2E + "owner stranger",
            E2E + "flag item-drop false", E2E + "flag item-pickup false", E2E + "bypass off");
        slot(context, 0);
        KeyMapping drop = context.computeOnClient(client -> client.options.keyDrop);
        context.getInput().pressKey(drop);
        context.waitTicks(15);
        cmd(context, E2E + "assert flag-item-drop has diamond",
            "summon item 407.5 201.2 407.5 {Item:{id:\"minecraft:emerald\",count:1},PickupDelay:0}");
        context.waitTicks(30);
        cmd(context, E2E + "assert flag-item-pickup lacks emerald", E2E + "flag item-pickup true");
        context.waitTicks(30);
        cmd(context, E2E + "assert flag-item-pickup-control has emerald", E2E + "flag item-drop true");
        slot(context, 0);
        context.getInput().pressKey(drop);
        context.waitTicks(5);
        cmd(context, E2E + "assert flag-item-drop-control lacks diamond", E2E + "bypass on", E2E + "owner me",
            "kill @e[type=item]", "clear @s", "gamemode creative");
    }

    /**
     * Player versus player against a second connected player, outside the claim: damage with
     * PvP on for both, none with either side off (the attacker is told why), and damage again once restored.
     */
    private static void playerVersusPlayer(ClientGameTestContext context) {
        boolean present = false;
        for (int tick = 0; tick < 600 && !present; tick += 20) {
            present = context.computeOnClient(client -> client.level.players().size() > 1
                || client.player.connection.getOnlinePlayers().size() > 1);
            context.waitTicks(20);
        }
        report(context, "pvp-second-player", present, "second player online " + present);
        cmd(context, E2E + "config pvp toggle_cooldown_seconds 0", "gamerule natural_health_regeneration false",
            "gamemode survival", "clear @s", "give @s diamond_sword", "gamemode survival E2ETarget",
            "tp E2ETarget 422 201 392", E2E + "as E2ETarget zg pvp on", "zg pvp on");
        slot(context, 0);
        look(context, 420, 201, 392, 422.5, 202.0, 392.5);
        context.waitTicks(40);
        strike(context);
        cmd(context, E2E + "assert pvp-both-on-damages health E2ETarget hurt");

        cmd(context, E2E + "as E2ETarget zg pvp off", "effect give E2ETarget instant_health 1 5");
        context.waitTicks(40);
        cmd(context, E2E + "assert pvp-healed health E2ETarget full");
        MESSAGES.clear();
        strike(context);
        cmd(context, E2E + "assert pvp-victim-off-no-damage health E2ETarget full");
        report(context, "pvp-victim-off-reply", MESSAGES.stream().anyMatch(m -> m.contains("[ZG]") && m.contains("PvP")),
            String.join(" / ", MESSAGES));

        cmd(context, E2E + "as E2ETarget zg pvp on", "zg pvp off");
        context.waitTicks(40);
        strike(context);
        cmd(context, E2E + "assert pvp-attacker-off-no-damage health E2ETarget full");

        cmd(context, "zg pvp on");
        context.waitTicks(40);
        strike(context);
        cmd(context, E2E + "assert pvp-restored-damages health E2ETarget hurt",
            E2E + "config pvp toggle_cooldown_seconds 30", "gamerule natural_health_regeneration true",
            "kick E2ETarget", "clear @s", "gamemode creative");
    }

    /** One full-strength hit on whatever the crosshair is on. */
    private static void strike(ClientGameTestContext context) {
        context.waitTicks(25);
        click(context, 0);
        context.waitTicks(10);
    }

    /** In book mode the guide arrives as a written book that cannot be dropped. */
    private static void guideBook(ClientGameTestContext context) {
        cmd(context, "gamemode survival", "clear @s", "tp @s 388 201 388", "zn guide");
        context.waitTicks(30);
        closeScreen(context);
        cmd(context, E2E + "assert guide-book-given has written_book");
        for (int index = 0; index < 9; index++) {
            if (context.computeOnClient(client -> client.player.getMainHandItem().getItem().toString().contains("written_book"))) {
                break;
            }
            slot(context, index);
        }
        KeyMapping drop = context.computeOnClient(client -> client.options.keyDrop);
        context.getInput().pressKey(drop);
        context.waitTicks(15);
        cmd(context, E2E + "assert guide-book-locked has written_book", "clear @s", "gamemode creative");
    }

    private static void greetings(ClientGameTestContext context) {
        cmd(context, "zg messages delivery claim.greeting_message chat", "zg messages delivery claim.farewell_message chat", "tp @s 405 201 405", "zg claim greeting Hola E2E", "zg claim farewell Adios E2E");
        walk(context, 395, 405, -90, 0);
        context.waitTicks(80);
        MESSAGES.clear();
        walk(context, 396, 405, -90, 30);
        long greet = MESSAGES.stream().filter(m -> m.contains("Hola E2E")).count();
        report(context, "note-walk", true, context.computeOnClient(client -> (int) client.player.getX() + " " + (int) client.player.getZ()
            + " flying=" + client.player.getAbilities().flying) + " / " + String.join(" / ", MESSAGES));
        report(context, "greeting-on", greet == 1, "seen " + greet);
        context.waitTicks(80);
        MESSAGES.clear();
        walk(context, 404, 405, 90, 30);
        long bye = MESSAGES.stream().filter(m -> m.contains("Adios E2E")).count();
        report(context, "farewell-on", bye == 1, "seen " + bye);
        cmd(context, "tp @s 405 201 405", "zg claim greeting off", "zg claim farewell off");
        walk(context, 395, 405, -90, 0);
        context.waitTicks(80);
        MESSAGES.clear();
        walk(context, 396, 405, -90, 30);
        walk(context, 404, 405, 90, 30);
        long any = MESSAGES.stream().filter(m -> m.contains("Hola E2E") || m.contains("Adios E2E")).count();
        report(context, "greeting-off", greet == 1 && any == 0, "seen " + any + " after on " + greet);
        cmd(context, "zg messages delivery claim.greeting_message default", "zg messages delivery claim.farewell_message default");
    }

    private static void navigation(ClientGameTestContext context, String mode) {
        setMode(context, mode);
        String p = "nav-" + mode + "-";
        report(context, "note-link-" + mode, true, "hello=" + dev.zellys.zaynr.ui.ZaynrUiManager.isHelloSent()
            + " connected=" + dev.zellys.zaynr.ui.ZaynrUiManager.isConnectedToNexus()
            + " ui_menus=" + dev.zellys.zaynr.ui.ZaynrUiManager.isFeatureEnabled("ui_menus"));
        cmd(context, "zg config");
        boolean opened = waitForScreen(context);
        report(context, p + "config-opens", opened, screenName(context));
        if (!opened) {
            return;
        }
        List<String> first = labels(context);
        shot(context, "guard_config_page1_" + label(mode));
        boolean next = press(context, NEXT);
        report(context, p + "pager-has-next", next, String.join("|", first.subList(Math.max(0, first.size() - 5), first.size())));
        context.waitTicks(10);
        waitForScreen(context);
        List<String> second = labels(context);
        shot(context, "guard_config_page2_" + label(mode));
        report(context, p + "next-changes-page", next && !second.equals(first), "same labels");
        boolean prev = press(context, PREV);
        report(context, p + "pager-has-prev", prev, String.join("|", second));
        context.waitTicks(10);
        waitForScreen(context);
        report(context, p + "prev-restores-page", prev && labels(context).equals(first), String.join("|", labels(context)));
        closeScreen(context);
        cmd(context, "zg config graves");
        report(context, p + "graves-settings-opens", waitForScreen(context), screenName(context));
        shot(context, "guard_graves_settings_" + label(mode));
        closeScreen(context);

        cmd(context, "tp @s 408 201 408", "zg claim");
        waitForScreen(context);
        List<String> claimMenu = labels(context);
        shot(context, "guard_claim_menu_" + label(mode));
        boolean perms = press(context, List.of("Permissions", "Permisos"));
        report(context, p + "open-permissions", perms, String.join("|", claimMenu));
        context.waitTicks(10);
        waitForScreen(context);
        shot(context, "guard_claim_permissions_" + label(mode));
        boolean back = perms && press(context, BACK);
        List<String> child = labels(context);
        report(context, p + "child-has-back", back, String.join("|", child.subList(Math.max(0, child.size() - 4), child.size())));
        context.waitTicks(10);
        waitForScreen(context);
        report(context, p + "back-returns-parent", back && labels(context).equals(claimMenu), String.join("|", labels(context)));
        closeScreen(context);
    }

    private static void graves(ClientGameTestContext context) {
        cmd(context, "gamemode survival", "clear @s", "effect clear @s", "give @s diamond 3", "tp @s 395 201 395");
        context.waitTicks(20);
        cmd(context, "kill @s");
        context.waitTicks(40);
        context.runOnClient(client -> client.player.respawn());
        context.waitFor(client -> client.player != null && client.player.isAlive(), JOIN_TIMEOUT_TICKS);
        context.waitTicks(40);
        closeScreen(context);
        cmd(context, E2E + "assert grave-created graves 1", E2E + "assert grave-block grave-block",
            E2E + "assert grave-compass has compass");
        String graveCut = menuInBothModes(context, "zg graves", "graves_menu");
        report(context, "fix-graves-labels-fit", graveCut.isEmpty(), graveCut);
        slot(context, 0);
        cmd(context, E2E + "assert grave-compass-held holding compass");
        context.runOnClient(client -> client.player.setXRot(-90));
        sneakRightClick(context);
        boolean menu = waitForScreen(context);
        report(context, "grave-compass-menu", menu, screenName(context));
        String graveMode = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        shot(context, "guard_grave_menu_" + label(graveMode));
        closeScreen(context);
        setMode(context, "custom".equals(graveMode) ? "vanilla" : "custom");
        sneakRightClick(context);
        waitForScreen(context);
        shot(context, "guard_grave_menu_" + label("custom".equals(graveMode) ? "vanilla" : "custom"));
        closeScreen(context);
        setMode(context, graveMode);
        sneakRightClick(context);
        waitForScreen(context);
        MESSAGES.clear();
        report(context, "grave-path-button", menu && press(context, List.of("Show the way", "Mostrar el camino")), String.join("|", labels(context)));
        context.waitTicks(20);
        report(context, "grave-path-shown", MESSAGES.stream().anyMatch(m -> m.contains("10")), String.join(" / ", MESSAGES));
        closeScreen(context);
        cmd(context, E2E + "config graves teleport.enabled true", "tp @s 0 ~ 0");
        context.waitTicks(20);
        slot(context, 0);
        context.runOnClient(client -> client.player.setXRot(-90));
        sneakRightClick(context);
        waitForScreen(context);
        report(context, "grave-teleport-button", press(context, List.of("Teleport to the grave", "Teletransportarse a la tumba")), String.join("|", labels(context)));
        context.waitTicks(40);
        closeScreen(context);
        cmd(context, E2E + "assert grave-teleport near 395 201 395 4", E2E + "config graves teleport.enabled false",
            E2E + "expire-graves");
        context.waitTicks(10);
        cmd(context, E2E + "assert grave-expired graves 0", E2E + "assert grave-block-removed block 395 201 395 air",
            "gamemode creative");
    }

    /** Nexus screens: paged config (Prev | Home | Next), clan create form with Back. Shots are prefixed nexus_. */
    private static void nexusNavigation(ClientGameTestContext context, String mode) {
        setMode(context, mode);
        String np = "nexus-" + mode + "-";
        cmd(context, "zn config");
        boolean opened = waitForScreen(context);
        report(context, np + "config-opens", opened, screenName(context));
        if (opened) {
            List<String> first = labels(context);
            shot(context, "nexus_config_page1_" + label(mode));
            boolean next = press(context, NEXUS_NEXT);
            report(context, np + "pager-has-next", next, String.join("|", first));
            context.waitTicks(10);
            waitForScreen(context);
            List<String> second = labels(context);
            shot(context, "nexus_config_page2_" + label(mode));
            report(context, np + "next-changes-page", next && !second.equals(first), "same labels");
            boolean prev = press(context, NEXUS_PREV);
            report(context, np + "pager-has-prev", prev, String.join("|", second));
            context.waitTicks(10);
            waitForScreen(context);
            report(context, np + "prev-restores-page", prev && labels(context).equals(first), String.join("|", labels(context)));
        }
        closeScreen(context);

        cmd(context, "zn clans");
        boolean clans = waitForScreen(context);
        List<String> clanMenu = labels(context);
        shot(context, "nexus_clans_" + label(mode));
        boolean create = clans && press(context, List.of("Create clan", "Crear clan"));
        report(context, np + "clan-create-button", create, String.join("|", clanMenu));
        context.waitTicks(10);
        waitForScreen(context);
        shot(context, "nexus_clan_create_form_" + label(mode));
        boolean back = create && press(context, BACK);
        report(context, np + "clan-form-has-back", back, String.join("|", labels(context)));
        context.waitTicks(10);
        waitForScreen(context);
        report(context, np + "clan-back-returns-menu", back && labels(context).equals(clanMenu), String.join("|", labels(context)));
        closeScreen(context);
    }

    private static boolean passed(String message) {
        return message.contains("Test passed") || message.contains("Prueba superada");
    }

    /** Nexus commands checked from the player side: position asserted with a vanilla execute, replies read from chat. */
    private static void nexusCommands(ClientGameTestContext context) {
        cmd(context, "tp @s 400 201 400", "zn homes set e2ehome", "tp @s 388 201 388", "zn homes tp e2ehome");
        context.waitTicks(120);
        MESSAGES.clear();
        cmd(context, "execute positioned 400 201 400 if entity @s[distance=..3]");
        report(context, "nexus-homes-set-and-tp", MESSAGES.stream().anyMatch(m -> passed(m)), String.join(" / ", MESSAGES));
        cmd(context, "zn homes del e2ehome");

        cmd(context, "tp @s 388 201 388", "zn tppos 410 201 410");
        context.waitTicks(40);
        MESSAGES.clear();
        cmd(context, "execute positioned 410 201 410 if entity @s[distance=..3]");
        report(context, "nexus-tppos", MESSAGES.stream().anyMatch(m -> passed(m)), String.join(" / ", MESSAGES));

        MESSAGES.clear();
        cmd(context, "zn homes help");
        context.waitTicks(10);
        report(context, "nexus-homes-help", MESSAGES.stream().anyMatch(m -> m.contains("/zn homes")), String.join(" / ", MESSAGES));
        MESSAGES.clear();
        cmd(context, "zn clans help");
        context.waitTicks(10);
        report(context, "nexus-clans-help", !MESSAGES.isEmpty(), "no reply");

        nexusReply(context, "nexus-mydata-view", "zn mydata view", "Your data on this server", "Tus datos en este servidor");
        nexusReply(context, "nexus-mydata-export", "zn mydata export", "Your data was written to", "Tus datos se guardaron en");
        nexusReply(context, "nexus-mydata-usage", "zn mydata nonsense", "Usage: /zn mydata", "Uso: /zn mydata");
        nexusReply(context, "nexus-data-network", "zn data network", "Outgoing network calls of Nexus", "Llamadas de red salientes de Nexus");
        nexusReply(context, "nexus-data-purge", "zn data purge", "Old data removed", "Datos antiguos borrados", "Nothing to remove", "Nada que borrar");
    }

    /** Runs one Nexus command and passes when a chat reply holds one of the expected texts (English or Spanish). */
    private static void nexusReply(ClientGameTestContext context, String name, String command, String... expected) {
        MESSAGES.clear();
        cmd(context, command);
        context.waitTicks(30);
        boolean ok = MESSAGES.stream().anyMatch(m -> java.util.Arrays.stream(expected).anyMatch(m::contains));
        report(context, name, ok, String.join(" / ", MESSAGES));
    }

    private static void useMenus(ClientGameTestContext context) {
        cmd(context, E2E + "assert use-menus-no-user suggest-as-player user absent",
            E2E + "assert use-menus-claim suggest-as-player claim present",
            E2E + "assert use-menus-no-admin suggest-as-player admin absent",
            E2E + "assert use-menus-no-debug suggest-as-player debug absent",
            E2E + "assert use-menus-staff-admin suggest admin present");
    }

    private static void stoneMenu(ClientGameTestContext context) {
        String cut = menuInBothModes(context, "zg stone", "stones_menu");
        report(context, "fix-stone-labels-fit", cut.isEmpty(), cut);
    }

    /** Opens a menu in both renderers at GUI Scale 3, shoots it and returns the labels that do not fit their button. */
    private static String menuInBothModes(ClientGameTestContext context, String command, String shotName) {
        String before = context.computeOnClient(client -> ZaynrConfig.get().menu.mode);
        recommendedWindow(context);
        StringBuilder problems = new StringBuilder();
        for (String mode : List.of("vanilla", "custom")) {
            closeScreen(context);
            setMode(context, mode);
            cmd(context, command);
            if (!waitForScreen(context)) {
                problems.append(label(mode)).append(" no screen ");
                continue;
            }
            shot(context, "fix_" + shotName + "_" + label(mode));
            List<String> cut = context.computeOnClient(client -> {
                List<String> out = new ArrayList<>();
                collect(client.gui.screen(), out, b -> b.getWidth() > 24 && client.font.width(b.getMessage()) > b.getWidth() - 4
                    ? b.getMessage().getString() : "");
                out.removeIf(String::isEmpty);
                return out;
            });
            if (!cut.isEmpty()) {
                problems.append(label(mode)).append(' ').append(String.join("|", cut)).append(' ');
            }
        }
        closeScreen(context);
        setMode(context, before);
        return problems.toString().trim();
    }

    /** The client setup the wiki recommends: 1920x1080 window, GUI Scale 3. */
    private static void recommendedWindow(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        context.runOnClient(client -> {
            client.options.guiScale().set(3);
            client.resizeGui();
        });
        context.waitTicks(10);
    }

    /**
     * Every denial, wait or wrong use must answer a plain player with a prefixed line (chat or action bar). The runner
     * gives operator back when it sees the "e2e-reop" help line, and only then can the results be reported.
     */
    private static void plainPlayerReplies(ClientGameTestContext context) {
        recommendedWindow(context);
        String name = context.computeOnClient(client -> client.player.getGameProfile().name());
        cmd(context, "deop " + name);
        context.waitTicks(40);
        String admin = reply(context, "zg_admin", null, "zg admin", "[ZG]", "No permission|Sin permiso");
        String config = reply(context, "zg_config", null, "zg config", "[ZG]", "No permission|Sin permiso");
        String pvp = reply(context, "zg_pvp_on_cooldown", "zg pvp off", "zg pvp on", "[ZG]", "Wait|Espera");
        String newbie = reply(context, "zg_pvp_newbie", null, "zg pvp newbie", "[ZG]", "newbie|novato");
        String helpUser = reply(context, "zg_help_user", null, "zg help user", "[ZG]", "commands|Comandos");
        String helpRegion = reply(context, "zg_help_region", null, "zg help region", "[ZG]", "commands|Comandos");
        String stones = reply(context, "zg_stone_list", null, "zg stone list", "[ZG]", "Protection stones|Piedras de protección");
        String about = reply(context, "bp_about", null, "bp about", "", "BlockProt");
        String usage = reply(context, "bp_addall_usage", null, "bp friends addall", "[BPR]", "addall");
        String self = reply(context, "bp_addall_self", null, "bp friends addall " + name, "[BPR]", "yourself|ti mismo");
        String unknown = reply(context, "bp_addall_unknown", null, "bp friends addall E2ENobody123", "[BPR]", "not found|no encontrado");
        boolean connected = context.computeOnClient(client -> client.level != null);
        cmd(context, "zg help e2e-reop");
        context.waitTicks(40);
        report(context, "fix-zg-admin-reply", admin.isEmpty(), admin);
        report(context, "fix-zg-config-reply", config.isEmpty(), config);
        report(context, "fix-zg-pvp-on-reply", pvp.isEmpty(), pvp);
        report(context, "fix-zg-pvp-newbie-reply", newbie.isEmpty(), newbie);
        report(context, "fix-zg-help-user-reply", helpUser.isEmpty() && connected, helpUser);
        report(context, "fix-zg-help-region-reply", helpRegion.isEmpty() && connected, helpRegion);
        report(context, "fix-zg-stone-list-reply", stones.isEmpty() && connected, stones);
        report(context, "fix-bp-about-reply", about.isEmpty() && connected, about);
        report(context, "fix-bp-addall-usage", usage.isEmpty(), usage);
        report(context, "fix-bp-addall-self", self.isEmpty(), self);
        report(context, "fix-bp-addall-unknown", unknown.isEmpty(), unknown);
    }

    /**
     * Runs {@code command} in both renderers; empty when each time a line with the prefix and the expected text (English
     * or Spanish, a regular expression) arrived, else what did.
     */
    private static String reply(ClientGameTestContext context, String shotName, String before, String command, String prefix,
                                String expected) {
        StringBuilder problems = new StringBuilder();
        var wanted = java.util.regex.Pattern.compile(expected, java.util.regex.Pattern.CASE_INSENSITIVE);
        for (String mode : List.of("vanilla", "custom")) {
            closeScreen(context);
            setMode(context, mode);
            if (before != null) {
                cmd(context, before);
            }
            // Past the action bar throttle, and slow enough that a non-operator is not kicked for spamming.
            context.waitTicks(40);
            MESSAGES.clear();
            cmd(context, command);
            // Shot right away: an action bar line fades after three seconds.
            shot(context, "fix_" + shotName + "_" + label(mode));
            context.waitTicks(30);
            // A command may answer with a menu instead of a line (bp about): its title counts as the reply.
            String title = context.computeOnClient(client -> client.gui.screen() == null ? "" : client.gui.screen().getTitle().getString());
            if (!title.isEmpty()) {
                MESSAGES.add(title);
            }
            if (MESSAGES.stream().noneMatch(m -> m.contains(prefix) && wanted.matcher(m).find())) {
                problems.append(label(mode)).append(": ").append(String.join(" / ", MESSAGES)).append(' ');
            }
        }
        return problems.toString().trim();
    }

    private static void note(ClientGameTestContext context, String tag) {
        String hit = context.computeOnClient(client -> String.valueOf(client.hitResult == null ? "null" : client.hitResult.getType())
            + " sel=" + client.player.getInventory().getSelectedSlot() + " held=" + client.player.getMainHandItem().getItem());
        List<String> last = MESSAGES.subList(Math.max(0, MESSAGES.size() - 3), MESSAGES.size());
        report(context, "note-" + tag, true, hit + " / " + String.join(" / ", last));
        MESSAGES.clear();
    }

    private static void setMode(ClientGameTestContext context, String mode) {
        context.runOnClient(client -> {
            ZaynrConfig.get().menu.mode = mode;
            dev.zellys.zaynr.ui.ZaynrUiManager.sendMenuMode();
        });
        context.waitTicks(10);
    }

    private static String label(String mode) {
        return "custom".equals(mode) ? "mod" : "vanilla";
    }

    private static void shot(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(10);
        context.takeScreenshot(name);
    }

    private static void cmd(ClientGameTestContext context, String... commands) {
        for (String command : commands) {
            context.runOnClient(client -> client.player.connection.sendCommand(command));
            context.waitTicks(10);
        }
    }

    static void report(ClientGameTestContext context, String name, boolean ok, String detail) {
        String clean = detail == null ? "" : detail.replaceAll("[^\\p{L}\\p{N} |/:._-]", "");
        cmd(context, E2E + "report " + name + (ok ? " pass " : " fail ") + clean.substring(0, Math.min(150, clean.length())));
    }

    private static void click(ClientGameTestContext context, int button) {
        context.waitTicks(2);
        context.runOnClient(client -> {
            var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
            var hit = client.hitResult;
            if (button == 0) {
                if (hit instanceof net.minecraft.world.phys.EntityHitResult entity) {
                    client.gameMode.attack(client.player, entity.getEntity());
                } else if (hit instanceof net.minecraft.world.phys.BlockHitResult block && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    client.gameMode.startDestroyBlock(block.getBlockPos(), block.getDirection());
                }
                return;
            }
            if (hit instanceof net.minecraft.world.phys.EntityHitResult entity) {
                client.gameMode.interact(client.player, entity.getEntity(), entity, hand);
            } else if (hit instanceof net.minecraft.world.phys.BlockHitResult block && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                client.gameMode.useItemOn(client.player, hand, block);
            } else {
                client.gameMode.useItem(client.player, hand);
            }
        });
    }

    private static void slot(ClientGameTestContext context, int index) {
        KeyMapping key = context.computeOnClient(client -> client.options.keyHotbarSlots[index]);
        context.getInput().pressKey(key);
        context.waitTicks(5);
    }

    private static void rightClickBlockBelow(ClientGameTestContext context, int x, int z) {
        cmd(context, "tp @s " + x + " 201 " + z + " 0 90");
        context.waitTicks(5);
        click(context, 1);
        context.waitTicks(10);
    }

    private static void look(ClientGameTestContext context, int x, int y, int z, double tx, double ty, double tz) {
        double dx = tx - (x + 0.5);
        double dy = ty - (y + 1.62);
        double dz = tz - (z + 0.5);
        float yaw = (float) Math.toDegrees(-Math.atan2(dx, dz));
        float pitch = (float) Math.toDegrees(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        cmd(context, "tp @s " + x + " " + y + " " + z + " " + yaw + " " + pitch);
        context.waitTicks(5);
    }

    private static void sneakRightClick(ClientGameTestContext context) {
        KeyMapping shift = context.computeOnClient(client -> client.options.keyShift);
        context.getInput().holdKey(shift);
        context.waitTicks(5);
        click(context, 1);
        context.waitTicks(10);
        context.getInput().releaseKey(shift);
        context.waitTicks(5);
    }

    private static void walk(ClientGameTestContext context, int x, int z, float yaw, int ticks) {
        cmd(context, "tp @s " + x + " 201 " + z + " " + yaw + " 0");
        context.waitTicks(10);
        if (ticks <= 0) {
            return;
        }
        KeyMapping up = context.computeOnClient(client -> client.options.keyUp);
        context.getInput().holdKey(up);
        context.waitTicks(ticks);
        context.getInput().releaseKey(up);
        context.waitTicks(20);
    }

    private static boolean press(ClientGameTestContext context, List<String> labels) {
        boolean ok = context.computeOnClient(client -> pressExact(client.gui.screen(), labels));
        // A long menu keeps its fixed size and scrolls: bring the rows below into view until the button can be pressed.
        for (int step = 0; step < 15 && !ok; step++) {
            context.runOnClient(client -> client.gui.screen().mouseScrolled(client.gui.screen().width / 2.0, client.gui.screen().height / 2.0, 0, -1));
            context.waitTicks(2);
            ok = context.computeOnClient(client -> pressExact(client.gui.screen(), labels));
        }
        context.waitTicks(10);
        return ok;
    }

    private static boolean pressExact(GuiEventListener parent, List<String> labels) {
        if (parent instanceof AbstractButton button && button.active
                && labels.stream().anyMatch(l -> button.getMessage().getString().trim().contains(l))) {
            return button.keyPressed(new net.minecraft.client.input.KeyEvent(InputConstants.KEY_RETURN, 0, 0));
        }
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                if (pressExact(child, labels)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<String> labels(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            List<String> out = new ArrayList<>();
            collect(client.gui.screen(), out, b -> b.getMessage().getString());
            return out;
        });
    }

    private static void collect(GuiEventListener parent, List<String> out, Function<AbstractButton, String> label) {
        if (parent instanceof AbstractButton button) {
            out.add(label.apply(button));
        }
        if (parent instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                collect(child, out, label);
            }
        }
    }

    private static boolean waitForScreen(ClientGameTestContext context) {
        for (int tick = 0; tick < 100; tick += 5) {
            if (context.computeOnClient(client -> client.gui.screen() instanceof net.minecraft.client.gui.screens.dialog.DialogScreen<?>
                    || client.gui.screen() instanceof dev.zellys.zaynr.ui.screen.ZaynrMenuScreen)) {
                context.waitTicks(5);
                return true;
            }
            context.waitTicks(5);
        }
        return false;
    }

    private static String screenName(ClientGameTestContext context) {
        return context.computeOnClient(client -> client.gui.screen() == null ? "none" : client.gui.screen().getClass().getSimpleName());
    }

    private static void closeScreen(ClientGameTestContext context) {
        for (int attempt = 0; attempt < 5 && context.computeOnClient(client -> client.gui.screen() != null); attempt++) {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(10);
        }
    }
}
