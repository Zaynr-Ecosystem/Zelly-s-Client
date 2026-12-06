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
package dev.zellys.zaynr.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.zellys.zaynr.config.ZaynrConfig;
import dev.zellys.zaynr.gui.ZaynrConfigScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import dev.zellys.zaynr.ui.ModChat;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ZaynrCommand {

    private static final List<String> ANIM_FEATURES = List.of(
            "swapping", "glow", "dialogs", "screen", "hotbar", "chat", "scroll"
    );

    public static List<String> getAnimFeatures() {
        return ANIM_FEATURES;
    }

    private static final List<String> SPEED_FEATURES = List.of(
            "screen", "hotbar", "chat", "scroll", "swapping"
    );

    private ZaynrCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            registerCommands(dispatcher, "zc");
            registerCommands(dispatcher, "zaynr");
        });
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, String root) {
        LiteralArgumentBuilder<FabricClientCommandSource> cmd = ClientCommands.literal(root)
                .executes(ctx -> {
                    sendHelp(ctx.getSource());
                    return 1;
                });

        cmd.then(ClientCommands.literal("help")
                .executes(ctx -> {
                    sendHelp(ctx.getSource());
                    return 1;
                }));

        cmd.then(ClientCommands.literal("list")
                .executes(ctx -> {
                    sendList(ctx.getSource());
                    return 1;
                }));

        cmd.then(ClientCommands.literal("gui")
                .executes(ctx -> {
                    ctx.getSource().getClient().execute(() -> {
                        ctx.getSource().getClient().gui.setScreen(new ZaynrConfigScreen(null));
                    });
                    return 1;
                }));

        cmd.then(ClientCommands.literal("welcome")
                .executes(ctx -> {
                    ctx.getSource().getClient().execute(() -> {
                        ctx.getSource().getClient().gui.setScreen(new dev.zellys.zaynr.gui.ZaynrWelcomeScreen());
                    });
                    return 1;
                }));

        cmd.then(ClientCommands.literal("reload")
                .executes(ctx -> {
                    ZaynrConfig.load();
                    String err = ZaynrConfig.lastLoadError();
                    ctx.getSource().sendFeedback(err == null
                            ? ModChat.say("zaynr.cmd.reloaded")
                            : ModChat.say("zaynr.cmd.reload_failed", err));
                    return 1;
                }));

        cmd.then(ClientCommands.literal("reset")
                .executes(ctx -> {
                    ZaynrConfig.resetVisualDefaults(ZaynrConfig.get());
                    ZaynrConfig.save();
                    ctx.getSource().sendFeedback(ModChat.say("zaynr.cmd.reset"));
                    return 1;
                }));

        cmd.then(ClientCommands.literal("menu")
                .then(ClientCommands.argument("mode", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(List.of("custom", "vanilla"), builder))
                        .executes(ctx -> {
                            String mode = StringArgumentType.getString(ctx, "mode").toLowerCase();
                            if (!mode.equals("custom") && !mode.equals("vanilla")) {
                                ctx.getSource().sendError(ModChat.say("zaynr.cmd.invalid_mode", mode));
                                return 0;
                            }
                            ZaynrConfig.get().menu.mode = mode;
                            ZaynrConfig.save();
                            ctx.getSource().sendFeedback(ModChat.say("zaynr.cmd.menu_mode", Component.translatable(mode.equals("vanilla") ? "zaynr.menu.mode.vanilla" : "zaynr.menu.mode.custom")));
                            return 1;
                        })));

        cmd.then(ClientCommands.literal("disclaimer")
                .then(ClientCommands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean val = BoolArgumentType.getBool(ctx, "enabled");
                            ZaynrConfig.get().menu.showAlphaDisclaimer = val;
                            ZaynrConfig.save();
                            ctx.getSource().sendFeedback(ModChat.say("zaynr.cmd.disclaimer", formatBoolMasc(val)));
                            return 1;
                        })));

        cmd.then(ClientCommands.literal("motion")
                .then(ClientCommands.argument("reduce", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean val = BoolArgumentType.getBool(ctx, "reduce");
                            ZaynrConfig.get().menu.reduceMotion = val;
                            ZaynrConfig.save();
                            ctx.getSource().sendFeedback(ModChat.say("zaynr.cmd.motion", formatBoolFem(val)));
                            return 1;
                        })));

        cmd.then(ClientCommands.literal("anim")
                .then(ClientCommands.argument("caracteristica", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(ANIM_FEATURES, builder))
                        .executes(ctx -> {
                            String feature = StringArgumentType.getString(ctx, "caracteristica").toLowerCase();
                            return toggleAnim(ctx.getSource(), feature, null);
                        })
                        .then(ClientCommands.argument("enabled", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    String feature = StringArgumentType.getString(ctx, "caracteristica").toLowerCase();
                                    boolean val = BoolArgumentType.getBool(ctx, "enabled");
                                    return toggleAnim(ctx.getSource(), feature, val);
                                }))));

        cmd.then(ClientCommands.literal("speed")
                .then(ClientCommands.argument("caracteristica", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(SPEED_FEATURES, builder))
                        .then(ClientCommands.argument("valor", FloatArgumentType.floatArg(0.01f))
                                .executes(ctx -> {
                                    String feature = StringArgumentType.getString(ctx, "caracteristica").toLowerCase();
                                    float val = FloatArgumentType.getFloat(ctx, "valor");
                                    return setSpeed(ctx.getSource(), feature, val);
                                }))));

        dispatcher.register(cmd);
    }

    private static int toggleAnim(FabricClientCommandSource source, String feature, Boolean explicit) {
        ZaynrConfig.AnimationConfig cfg = ZaynrConfig.get().animations;
        boolean newState;
        switch (feature) {
            case "swapping" -> {
                newState = explicit != null ? explicit : !cfg.smoothSwapping;
                cfg.smoothSwapping = newState;
            }
            case "glow" -> {
                newState = explicit != null ? explicit : !cfg.containerGlow;
                cfg.containerGlow = newState;
            }
            case "dialogs" -> {
                newState = explicit != null ? explicit : !cfg.darkDialogs;
                cfg.darkDialogs = newState;
            }
            case "screen" -> {
                newState = explicit != null ? explicit : !cfg.smoothScreen;
                cfg.smoothScreen = newState;
            }
            case "hotbar" -> {
                newState = explicit != null ? explicit : !cfg.smoothHotbar;
                cfg.smoothHotbar = newState;
            }
            case "chat" -> {
                newState = explicit != null ? explicit : !cfg.smoothChat;
                cfg.smoothChat = newState;
            }
            case "scroll" -> {
                newState = explicit != null ? explicit : !cfg.smoothScroll;
                cfg.smoothScroll = newState;
            }
            default -> {
                source.sendError(ModChat.say("zaynr.cmd.unknown_feature", feature));
                return 0;
            }
        }
        ZaynrConfig.save();
        source.sendFeedback(ModChat.say("zaynr.cmd.anim_state", feature, formatBoolFem(newState)));
        return 1;
    }

    private static int setSpeed(FabricClientCommandSource source, String feature, float val) {
        ZaynrConfig.AnimationConfig cfg = ZaynrConfig.get().animations;
        switch (feature) {
            case "screen" -> cfg.screenDurationMs = (int) val;
            case "hotbar" -> cfg.hotbarSpeed = val;
            case "chat" -> cfg.chatFadeDurationMs = (int) val;
            case "scroll" -> cfg.scrollSpeed = val;
            case "swapping" -> cfg.swappingSpeed = val;
            default -> {
                source.sendError(ModChat.say("zaynr.cmd.unknown_speed", feature));
                return 0;
            }
        }
        ZaynrConfig.save();
        source.sendFeedback(ModChat.say("zaynr.cmd.speed_set", feature, Float.toString(val)));
        return 1;
    }

    private static void sendHelp(FabricClientCommandSource source) {
        source.sendFeedback(Component.translatable("zaynr.cmd.help.header"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.help"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.list"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.menu"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.disclaimer"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.motion"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.anim"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.speed"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.reset"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.reload"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.gui"));
        source.sendFeedback(Component.translatable("zaynr.cmd.help.welcome"));
    }

    private static void sendList(FabricClientCommandSource source) {
        ZaynrConfig cfg = ZaynrConfig.get();
        source.sendFeedback(Component.translatable("zaynr.cmd.list.header"));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.menu",
                cfg.menu.mode, formatBoolMasc(cfg.menu.showAlphaDisclaimer), formatBoolMasc(cfg.menu.reduceMotion)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.anim_global", formatBoolMasc(cfg.animations.enabled)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.swapping",
                formatBoolMasc(cfg.animations.smoothSwapping), Float.toString(cfg.animations.swappingSpeed)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.glow", formatBoolMasc(cfg.animations.containerGlow)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.dialogs", formatBoolMasc(cfg.animations.darkDialogs)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.screen",
                formatBoolMasc(cfg.animations.smoothScreen), Integer.toString(cfg.animations.screenDurationMs)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.hotbar",
                formatBoolMasc(cfg.animations.smoothHotbar), Float.toString(cfg.animations.hotbarSpeed)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.chat",
                formatBoolMasc(cfg.animations.smoothChat), Integer.toString(cfg.animations.chatFadeDurationMs)));
        source.sendFeedback(Component.translatable("zaynr.cmd.list.scroll",
                formatBoolMasc(cfg.animations.smoothScroll), Float.toString(cfg.animations.scrollSpeed)));
    }

    private static Component formatBoolMasc(boolean val) {
        return Component.translatable(val ? "zaynr.cmd.enabled_m" : "zaynr.cmd.disabled_m");
    }

    private static Component formatBoolFem(boolean val) {
        return Component.translatable(val ? "zaynr.cmd.enabled_f" : "zaynr.cmd.disabled_f");
    }
}
