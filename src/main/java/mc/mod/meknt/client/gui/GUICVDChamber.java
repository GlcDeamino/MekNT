package mc.mod.meknt.client.gui;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.CVDChamber;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.GuiGasMode;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.IProgressInfoHandler;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUICVDChamber extends GuiMekanismTile<CVDChamber, MekanismTileContainer<CVDChamber>> {

    // 两个输入化学罐 + 尾气输出罐
    private GuiElement chemIn1Gauge;

    public GUICVDChamber(MekanismTileContainer<CVDChamber> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getEnergyUsed));

        // 输入1
        chemIn1Gauge = addRenderableWidget(new GuiChemicalGauge(() -> tile.chemIn1, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 8, 15)
                .warning(WarningType.NO_MATCHING_RECIPE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT)));
        // 输入2
        addRenderableWidget(new GuiChemicalGauge(() -> tile.chemIn2, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 30, 15)
                .warning(WarningType.NO_MATCHING_RECIPE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT)));
        // 尾气输出
        addRenderableWidget(new GuiChemicalGauge(() -> tile.chemExhaust, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 120, 15)
                .warning(WarningType.NO_SPACE_IN_OUTPUT, tile.getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE)));

        // 能量竖条
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 15)
                .warning(WarningType.NOT_ENOUGH_ENERGY, tile.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY))
                .warning(WarningType.NOT_ENOUGH_ENERGY_REDUCED_RATE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE)));


        // 尾气排放按钮（和电解器GuiGasMode一致）
        addRenderableWidget(new GuiGasMode(this, 145, 72, false, () -> tile.dumpExhaust, tile.getBlockPos(), 0));

        addRenderableWidget(new GuiProgress(new IProgressInfoHandler() {

            @Override
            public double getProgress() {
                return (double)tile.progress / (double)CVDChamber.PROGRESS_MAX;
            }
            
        }, ProgressType.BAR, this, 71, 38));
    }

    @SuppressWarnings("null")
    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // CVD没有流体/化学互斥，不需要切换可见，直接沿用标题绘制方式对齐电解器
        renderTitleTextWithOffset(guiGraphics, chemIn1Gauge.getRelativeRight());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
