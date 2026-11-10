package mc.mod.meknt.client.gui;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.bar.GuiHorizontalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.CombustionChamber;

public class GUICombustionChamber extends GuiMekanismTile<CombustionChamber, MekanismTileContainer<CombustionChamber>> {

    private GuiGauge<?> centerGauge;

    public GUICombustionChamber(MekanismTileContainer<CombustionChamber> container, Inventory inv, Component title) {
        super(container, inv, title);
        inventoryLabelY += 2;
        titleLabelY = 5;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiHorizontalPowerBar(this, tile.energy, 115, 75));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.fuel, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 25, 13));
        centerGauge = addRenderableWidget(new GuiChemicalGauge(() -> tile.out, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 79, 13));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.oxidizer, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 133, 13));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.SMALL_RIGHT, this, 47, 39));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.SMALL_LEFT, this, 101, 39));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleTextWithOffset(guiGraphics, 1, centerGauge.getRelativeX(), 4, TextAlignment.LEFT);
        renderInventoryText(guiGraphics, centerGauge.getRelativeX());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}