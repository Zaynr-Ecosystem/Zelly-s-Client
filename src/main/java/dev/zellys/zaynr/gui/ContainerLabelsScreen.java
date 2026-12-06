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
package dev.zellys.zaynr.gui;

import dev.zellys.zaynr.config.ZaynrConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Settings of the container screens: label places per screen and the furnace recipe book button. */
public class ContainerLabelsScreen extends Screen {

    /** Screen class name and the vanilla language key that names it. */
    private static final String[][] SCREENS = {
        {"ContainerScreen", "container.chest"},
        {"ShulkerBoxScreen", "container.shulkerBox"},
        {"CraftingScreen", "container.crafting"},
        {"FurnaceScreen", "container.furnace"},
        {"BlastFurnaceScreen", "container.blast_furnace"},
        {"SmokerScreen", "container.smoker"},
        {"AnvilScreen", "block.minecraft.anvil"},
        {"SmithingScreen", "block.minecraft.smithing_table"},
        {"GrindstoneScreen", "block.minecraft.grindstone"},
        {"EnchantmentScreen", "container.enchant"},
        {"BrewingStandScreen", "container.brewing"},
        {"CartographyTableScreen", "container.cartography_table"},
        {"LoomScreen", "container.loom"},
        {"StonecutterScreen", "container.stonecutter"},
        {"DispenserScreen", "container.dispenser"},
        {"HopperScreen", "container.hopper"},
        {"CrafterScreen", "container.crafter"},
        {"MerchantScreen", "entity.minecraft.villager"},
    };
    private static final int ROW = 22;
    private static final int WIDTH = 150;

    private final Screen parent;
    private int selected;

    public ContainerLabelsScreen(Screen parent) {
        super(Component.translatable("zaynr.config.containers.title"));
        this.parent = parent;
    }

    private static Component state(boolean on, String whenOn, String whenOff) {
        return Component.translatable("zaynr.config.containers." + (on ? whenOn : whenOff));
    }

    @Override
    protected void init() {
        ZaynrConfig.ContainerConfig config = ZaynrConfig.get().containers;
        int left = this.width / 2 - WIDTH - 4;
        int right = this.width / 2 + 4;
        int y = 30;
        toggle(left, y, "pack", Component.translatable(config.packLayout ? "options.on" : "options.off"), () -> config.packLayout = !config.packLayout);
        toggle(right, y, "inventory", state(config.inventoryLabel, "shown", "hidden"), () -> config.inventoryLabel = !config.inventoryLabel);
        toggle(left, y += ROW, "button", state(config.moveRecipeButton, "moved", "vanilla"), () -> config.moveRecipeButton = !config.moveRecipeButton);

        String screen = SCREENS[this.selected][0];
        add(Button.builder(Component.translatable("zaynr.config.containers.screen",
                Component.translatable(SCREENS[this.selected][1])), button -> {
                    this.selected = (this.selected + 1) % SCREENS.length;
                    this.rebuildWidgets();
                }), right, y, WIDTH, "screen");

        ZaynrConfig.LabelOffset offset = config.offsets.getOrDefault(screen, new ZaynrConfig.LabelOffset());
        y += 6;
        stepper(left, y += ROW, "title_x", "offset", () -> offset.titleX, v -> store(screen, offset).titleX = v);
        stepper(right, y, "title_y", "offset", () -> offset.titleY, v -> store(screen, offset).titleY = v);
        stepper(left, y += ROW, "inventory_x", "offset", () -> offset.inventoryX, v -> store(screen, offset).inventoryX = v);
        stepper(right, y, "inventory_y", "offset", () -> offset.inventoryY, v -> store(screen, offset).inventoryY = v);
        stepper(left, y += ROW, "button_x", "button_offset", () -> config.recipeButtonX, v -> config.recipeButtonX = v);
        stepper(right, y, "button_y", "button_offset", () -> config.recipeButtonY, v -> config.recipeButtonY = v);

        this.addRenderableWidget(Button.builder(Component.translatable("zaynr.config.containers.reset"), button -> {
            ZaynrConfig.ContainerConfig fresh = new ZaynrConfig.ContainerConfig();
            config.offsets.clear();
            config.recipeButtonX = fresh.recipeButtonX;
            config.recipeButtonY = fresh.recipeButtonY;
            ZaynrConfig.save();
            this.rebuildWidgets();
        }).bounds(left, y + ROW + 8, WIDTH, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(right, y + ROW + 8, WIDTH, 20).build());
    }

    private static ZaynrConfig.LabelOffset store(String screen, ZaynrConfig.LabelOffset offset) {
        ZaynrConfig.get().containers.offsets.put(screen, offset);
        return offset;
    }

    private void add(Button.Builder builder, int x, int y, int width, String key) {
        Button button = builder.bounds(x, y, width, 20).build();
        button.setTooltip(Tooltip.create(Component.translatable("zaynr.config.containers." + key + ".tip")));
        this.addRenderableWidget(button);
    }

    private void toggle(int x, int y, String key, Component state, Runnable flip) {
        add(Button.builder(Component.translatable("zaynr.config.containers." + key, state), button -> {
            flip.run();
            ZaynrConfig.save();
            this.rebuildWidgets();
        }), x, y, WIDTH, key);
    }

    private void stepper(int x, int y, String key, String tip, IntSupplier get, IntConsumer set) {
        for (int step : new int[] {-1, 1}) {
            add(Button.builder(Component.translatable("zaynr.config.containers." + (step < 0 ? "minus" : "plus")), button -> {
                set.accept(Math.max(-200, Math.min(200, get.getAsInt() + step)));
                ZaynrConfig.save();
                this.rebuildWidgets();
            }), step < 0 ? x : x + WIDTH - 20, y, 20, tip);
        }
        Button value = Button.builder(Component.translatable("zaynr.config.containers." + key, get.getAsInt()), button -> { })
                .bounds(x + 22, y, WIDTH - 44, 20).build();
        value.active = false;
        this.addRenderableWidget(value);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
