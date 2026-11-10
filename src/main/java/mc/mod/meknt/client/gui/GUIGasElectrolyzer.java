package mc.mod.meknt.client.gui;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.GasElectrolyzer;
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

public class GUIGasElectrolyzer extends GuiMekanismTile<GasElectrolyzer, MekanismTileContainer<GasElectrolyzer>> {

    private GuiGauge<?> central;

    public GUIGasElectrolyzer(MekanismTileContainer<GasElectrolyzer> container, Inventory inv, Component title) {
        super(container, inv, title);
        inventoryLabelY += 2;
        titleLabelY = 5;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiHorizontalPowerBar(this, tile.getEnergyContainer(), 115, 75));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.left, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 25, 13));
        central = addRenderableWidget(new GuiChemicalGauge(() -> tile.in, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 79, 13));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.right, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 133, 13));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.SMALL_RIGHT, this, 101, 39));
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.SMALL_LEFT, this, 47, 39));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleTextWithOffset(guiGraphics, 1, central.getRelativeX(), 4, TextAlignment.LEFT);
        renderInventoryText(guiGraphics, central.getRelativeX());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}