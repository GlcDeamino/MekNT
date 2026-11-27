package mc.mod.meknt.client.gui;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.bar.GuiChemicalBar;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.client.gui.widgets.GUISlotProgress;
import mc.mod.meknt.tile.ArcFurnace;

public class GUIArcFurnace extends GuiMekanismTile<ArcFurnace, MekanismTileContainer<ArcFurnace>> {

    private GUISlotProgress[] progresses = new GUISlotProgress[27];

    public GUIArcFurnace(MekanismTileContainer<ArcFurnace> container, Inventory inv, Component title) {
        super(container, inv, title);
        imageWidth = 185;
        imageHeight += 89;
        inventoryLabelX = 6;
        inventoryLabelY = imageHeight - 92;
        titleLabelY = 5;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        for (int x = 0; x < 9; ++x)
        for (int y = 0; y < 3; ++y) {
            addRenderableWidget(progresses[x + 9 * y] = new GUISlotProgress(this, x * 18 + 8, y * 18 + 17, ArcFurnace.PROGRESS_MAX));
        }
        addRenderableWidget(new GuiChemicalBar(this, GuiChemicalBar.getProvider(tile.extra, tile.getChemicalTanks(null)), 170, 16, 4, 52, false));
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.energy, 170, 96));
        addRenderableWidget(new GuiEnergyTab(this, tile.energy, tile::getActive));
    }

    @Override
    public void containerTick() {
        super.containerTick();
        for (int i = 0; i < 27; ++i) {
            progresses[i].setProgress(tile.progresses[i]);
        }
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}