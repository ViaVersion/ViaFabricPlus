/*
 * This file is part of ViaFabricPlus - https://github.com/ViaVersion/ViaFabricPlus
 * Copyright (C) 2021-2027 the original authors
 *                         - Florian Reuth <git@florianreuth.de>
 *                         - RK_01/RaphiMC
 * Copyright (C) 2023-2027 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.viaversion.viafabricplus.features.c0_28;

import com.google.common.collect.Lists;
import com.viaversion.viafabricplus.ViaFabricPlus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("DataFlowIssue")
public final class GridItemSelectionScreen extends Screen {

    private static final int MAX_ROW_DIVIDER = 9;
    private static final int ITEM_XY_BOX_DIMENSION_CLASSIC = 25;
    private static final int SIDE_OFFSET = 15;
    private static final int ITEM_XY_BOX_DIMENSION_MODERN = 16;
    private static final int WOOL_PANEL_COLUMNS = 7;
    private static final List<Item> WOOL_COLORS = Items.WOOL.asList();

    public List<List<Item>> itemGrid = null;
    public ItemStack selectedItem = null;
    private List<List<Item>> woolGrid = List.of();
    private boolean woolSelectionMode = false;
    private Item selectedWoolColor = null;

    public GridItemSelectionScreen() {
        super(Component.nullToEmpty("Classic item selection"));
    }

    @Override
    protected void init() {
        woolSelectionMode = false;
        selectedWoolColor = null;
        // Not cached with the grid since CPE CustomBlocks support differs per server, not per version
        woolGrid = Lists.partition(WOOL_COLORS.stream().filter(ViaFabricPlus.api().limitations()::itemExistsInConnection).toList(), WOOL_PANEL_COLUMNS);
        if (itemGrid != null) {
            return;
        }
        final List<Item> allowedItems = new ArrayList<>();
        // Calculate all visible items
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR || !item.requiredFeatures().contains(FeatureFlags.VANILLA)) {
                continue;
            }
            if (item != Items.WOOL.white() && WOOL_COLORS.contains(item)) {
                continue;
            }
            if (ViaFabricPlus.api().limitations().itemExistsInConnection(item)) {
                allowedItems.add(item);
            }
        }

        itemGrid = Lists.partition(allowedItems, MAX_ROW_DIVIDER);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent click, final boolean doubled) {
        if (woolSelectionMode) {
            if (isInsideWoolPanel(click.x(), click.y())) {
                if (selectedWoolColor != null) {
                    selectItem(selectedWoolColor);
                }
            } else {
                woolSelectionMode = false;
                selectedWoolColor = null;
            }
            return true;
        }

        if (selectedItem != null) {
            if (selectedItem.getItem() == Items.WOOL.white()) {
                woolSelectionMode = true;
                selectedItem = null;
                return true;
            }

            selectItem(selectedItem.getItem());
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(final KeyEvent input) {
        if (minecraft.options.keyInventory.matches(input)) {
            if (woolSelectionMode) {
                woolSelectionMode = false;
                selectedWoolColor = null;
                return true;
            }

            this.onClose();
            return true;
        }
        if (input.isEscape() && woolSelectionMode) {
            woolSelectionMode = false;
            selectedWoolColor = null;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        super.extractRenderState(context);
        final int mouseX = context.mouseX();
        final int mouseY = context.mouseY();
        if (woolSelectionMode) {
            renderWoolColors(context, mouseX, mouseY);
            return;
        }

        final int halfWidth = this.width / 2;
        final int halfHeight = this.height / 2;

        final int boxWidth = ITEM_XY_BOX_DIMENSION_CLASSIC * MAX_ROW_DIVIDER + SIDE_OFFSET * 2;
        final int boxHeight = ITEM_XY_BOX_DIMENSION_CLASSIC * itemGrid.size() + SIDE_OFFSET * 2 + SIDE_OFFSET;

        final int renderX = halfWidth - boxWidth / 2;
        final int renderY = halfHeight - boxHeight / 2;

        context.fill(renderX, renderY, renderX + boxWidth, renderY + boxHeight, Integer.MIN_VALUE);
        context.centeredText(font, "Select block", renderX + boxWidth / 2, renderY + SIDE_OFFSET, -1);

        final Item hoveredItem = renderItems(context, itemGrid, renderX, renderY, mouseX, mouseY);
        selectedItem = hoveredItem != null ? hoveredItem.getDefaultInstance() : null;
    }

    private void renderWoolColors(final GuiGraphicsExtractor context, final int mouseX, final int mouseY) {
        final int renderX = getWoolPanelX();
        final int renderY = getWoolPanelY();
        final int boxWidth = getWoolPanelWidth();
        final int boxHeight = getWoolPanelHeight();

        context.fill(renderX, renderY, renderX + boxWidth, renderY + boxHeight, Integer.MIN_VALUE);
        context.centeredText(font, "Select wool color", renderX + boxWidth / 2, renderY + SIDE_OFFSET, -1);

        selectedWoolColor = renderItems(context, woolGrid, renderX, renderY, mouseX, mouseY);
    }

    private @Nullable Item renderItems(final GuiGraphicsExtractor context, final List<List<Item>> grid, final int renderX, final int renderY, final int mouseX, final int mouseY) {
        Item hoveredItem = null;
        int y = renderY + SIDE_OFFSET + SIDE_OFFSET;
        for (final List<Item> items : grid) {
            int x = renderX + SIDE_OFFSET;
            for (final Item item : items) {
                if (mouseX > x && mouseY > y && mouseX < x + ITEM_XY_BOX_DIMENSION_CLASSIC && mouseY < y + ITEM_XY_BOX_DIMENSION_CLASSIC) {
                    context.fill(x, y, x + ITEM_XY_BOX_DIMENSION_CLASSIC, y + ITEM_XY_BOX_DIMENSION_CLASSIC, Integer.MAX_VALUE);
                    hoveredItem = item;
                }
                context.item(item.getDefaultInstance(), x + ITEM_XY_BOX_DIMENSION_MODERN / 4, y + ITEM_XY_BOX_DIMENSION_MODERN / 4);
                x += ITEM_XY_BOX_DIMENSION_CLASSIC;
            }
            y += ITEM_XY_BOX_DIMENSION_CLASSIC;
        }
        return hoveredItem;
    }

    private void selectItem(final Item item) {
        final ItemStack stack = item.getDefaultInstance();
        this.minecraft.gameMode.handleCreativeModeItemAdd(stack, minecraft.player.getInventory().getSelectedSlot() + 36); // Beta Inventory Tracker
        this.minecraft.player.getInventory().setSelectedItem(stack);
        this.minecraft.player.inventoryMenu.broadcastChanges();

        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        this.onClose();
    }

    private int getWoolPanelWidth() {
        return ITEM_XY_BOX_DIMENSION_CLASSIC * WOOL_PANEL_COLUMNS + SIDE_OFFSET * 2;
    }

    private int getWoolPanelHeight() {
        return ITEM_XY_BOX_DIMENSION_CLASSIC * woolGrid.size() + SIDE_OFFSET * 2 + SIDE_OFFSET;
    }

    private int getWoolPanelX() {
        return this.width / 2 - getWoolPanelWidth() / 2;
    }

    private int getWoolPanelY() {
        return this.height / 2 - getWoolPanelHeight() / 2;
    }

    private boolean isInsideWoolPanel(final double mouseX, final double mouseY) {
        final int renderX = getWoolPanelX();
        final int renderY = getWoolPanelY();
        return mouseX > renderX && mouseY > renderY && mouseX < renderX + getWoolPanelWidth() && mouseY < renderY + getWoolPanelHeight();
    }

}
