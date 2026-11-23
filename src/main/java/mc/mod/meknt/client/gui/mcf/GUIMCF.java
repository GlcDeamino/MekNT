package mc.mod.meknt.client.gui.mcf;

import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.tile.mcf.MCFCasing;

import java.util.Collections;
import java.util.List;

import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.graph.GuiDoubleGraph;
import mekanism.client.gui.element.tab.GuiHeatTab;
import mekanism.client.gui.element.tab.GuiWarningTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.IWarningTracker;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import mekanism.generators.client.recipe_viewer.GeneratorsRVRecipeType;
import mekanism.generators.common.GeneratorsLang;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GUIMCF extends GuiMekanismTile<MCFCasing, MekanismTileContainer<MCFCasing>> {

    private GuiDoubleGraph heatGraph;


    public GUIMCF(MekanismTileContainer<MCFCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
        imageWidth = 195;
        imageHeight += 89;
        inventoryLabelX = 6;
        inventoryLabelY = imageHeight - 92;
        titleLabelY = 5;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        // addRenderableWidget(new GUIFissionTab(this, tile, FissionTab.STAT)); 
        addRenderableWidget(new GuiInnerScreen(this, 45, 17, 105, 56, () -> {
            var multiblock = tile.getMultiblock();
            return List.of(
                  GeneratorsLang.GAS_BURN_RATE.translate(Math.floor(multiblock.burnRate * 100) / 100),
                  GeneratorsLang.REACTOR_PLASMA.translate(MekanismUtils.getTemperatureDisplay(multiblock.getPlasmaTemp(), TemperatureUnit.KELVIN, true)),
                  MekNTLang.MAX_PLASMA_TEMP.translate(MekanismUtils.getTemperatureDisplay(multiblock.getMaxPlasmaTemperature(), TemperatureUnit.KELVIN, true)),
                  MekNTLang.MCF_COIL_TEMP.translate(MekanismUtils.getTemperatureDisplay(multiblock.coilTemp, TemperatureUnit.KELVIN, true))
            );
        }).spacing(1).recipeViewerCategories(GeneratorsRVRecipeType.FISSION));
        addRenderableWidget(new GuiFluidGauge(() -> tile.getMultiblock().inLiquidHe, () -> tile.getMultiblock().getFluidTanks((Direction) null), GaugeType.STANDARD, this, 6, 13)
              .setLabel(GeneratorsLang.FISSION_COOLANT_TANK.translateColored(EnumColor.AQUA)));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().inTank, () -> tile.getMultiblock().getChemicalTanks((Direction) null), GaugeType.SMALL, this, 25, 13)
              .setLabel(GeneratorsLang.FISSION_FUEL_TANK.translateColored(EnumColor.DARK_GREEN)));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().inActivation, () -> tile.getMultiblock().getChemicalTanks((Direction) null), GaugeType.SMALL, this, 25, 43)
              .setLabel(MekNTLang.ACTIVATION_INPUT.translateColored(EnumColor.BRIGHT_PINK)));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().outLiquidHe, () -> tile.getMultiblock().getChemicalTanks((Direction) null), GaugeType.STANDARD, this, 152, 13)
              .setLabel(GeneratorsLang.FISSION_HEATED_COOLANT_TANK.translateColored(EnumColor.ORANGE)));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().outTank, () -> tile.getMultiblock().getChemicalTanks((Direction) null), GaugeType.SMALL, this, 171, 13)
              .setLabel(GeneratorsLang.FISSION_WASTE_TANK.translateColored(EnumColor.BROWN)));
        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().outActivation, () -> tile.getMultiblock().getChemicalTanks((Direction) null), GaugeType.SMALL, this, 171, 43)
              .setLabel(MekNTLang.ACTIVATION_OUTPUT.translateColored(EnumColor.RED)));
        addRenderableWidget(new GuiHeatTab(this, () -> {
            Component environment = MekanismUtils.getTemperatureDisplay(tile.getMultiblock().lastEnvironmentLoss, TemperatureUnit.KELVIN, false);
            return Collections.singletonList(MekanismLang.DISSIPATED_RATE.translate(environment));
        }));
        heatGraph = addRenderableWidget(new GuiDoubleGraph(this, 5, 123, imageWidth - 10, 38,
              temp -> MekanismUtils.getTemperatureDisplay(temp, TemperatureUnit.KELVIN, true)));
        heatGraph.setMinScale(2e9);
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        drawScrollingString(guiGraphics, MekanismLang.TEMPERATURE_LONG.translate(""), 0, 93, TextAlignment.LEFT, titleTextColor(), 5, false);
        drawScrollingString(guiGraphics, GeneratorsLang.FISSION_HEAT_GRAPH.translate(), 0, 114, TextAlignment.LEFT, titleTextColor(), 5, false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        heatGraph.addData(tile.getMultiblock().getPlasmaTemp());
    }

    @Override
    protected void addWarningTab(IWarningTracker warningTracker) {
        //Move the tab to the right side of the gui so it doesn't intersect the heat tab
        addRenderableWidget(new GuiWarningTab(this, warningTracker, false));
    }
}