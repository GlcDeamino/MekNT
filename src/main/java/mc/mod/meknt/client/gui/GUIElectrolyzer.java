package mc.mod.meknt.client.gui;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.Electrolyzer;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.GuiGasMode;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.tile.machine.TileEntityElectrolyticSeparator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUIElectrolyzer extends GuiConfigurableTile<Electrolyzer, MekanismTileContainer<Electrolyzer>> {

    private GuiElement chemicalInputGauge;
    private GuiElement fluidInputGauge;

    public GUIElectrolyzer(MekanismTileContainer<Electrolyzer> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getEnergyUsed));

        // ===== 输入：化学输入 和 流体输入 放在同一个坐标（5,10），运行时互斥显示 =====
        chemicalInputGauge = addRenderableWidget(new GuiChemicalGauge(() -> tile.inChem, () -> tile.getChemicalTanks(null), GaugeType.SMALL, this, 5, 10)
                .warning(WarningType.NO_MATCHING_RECIPE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT)));

        fluidInputGauge = addRenderableWidget(new GuiFluidGauge(() -> tile.inFluid, () -> tile.getFluidTanks(null), GaugeType.SMALL, this, 5, 10)
                .warning(WarningType.NO_MATCHING_RECIPE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT)));

        // 左化学输出
        addRenderableWidget(new GuiChemicalGauge(() -> tile.left, () -> tile.getChemicalTanks(null), GaugeType.SMALL, this, 58, 18)
                .warning(WarningType.NO_SPACE_IN_OUTPUT, tile.getWarningCheck(TileEntityElectrolyticSeparator.NOT_ENOUGH_SPACE_LEFT_OUTPUT_ERROR)));
        // 右化学输出
        addRenderableWidget(new GuiChemicalGauge(() -> tile.right, () -> tile.getChemicalTanks(null), GaugeType.SMALL, this, 100, 18)
                .warning(WarningType.NO_SPACE_IN_OUTPUT, tile.getWarningCheck(TileEntityElectrolyticSeparator.NOT_ENOUGH_SPACE_RIGHT_OUTPUT_ERROR)));

        // 流体输出
        addRenderableWidget(new GuiChemicalGauge(() -> tile.extra, () -> tile.getChemicalTanks(null), GaugeType.SMALL, this, 5, 40)
                .warning(WarningType.NO_SPACE_IN_OUTPUT, tile.getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE)));

        // 能量条
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 15)
                .warning(WarningType.NOT_ENOUGH_ENERGY, tile.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY))
                .warning(WarningType.NOT_ENOUGH_ENERGY_REDUCED_RATE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE)));

        // 进度条
        addRenderableWidget(new GuiProgress(tile::getActive, ProgressType.BI, this, 80, 30)
                .warning(WarningType.INPUT_DOESNT_PRODUCE_OUTPUT, tile.getWarningCheck(RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT)));

        // 左右排放按钮
        addRenderableWidget(new GuiGasMode(this, 7, 72, false, () -> tile.dumpLeft, tile.getBlockPos(), 0));
        addRenderableWidget(new GuiGasMode(this, 159, 72, true, () -> tile.dumpRight, tile.getBlockPos(), 1));
    }

    @SuppressWarnings("null")
@Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // 互斥渲染：判断当前配方是不是流体输入
        boolean isFluidRecipe = tile.getRecipe() != null && tile.getRecipe().in_fluid() != null;
        chemicalInputGauge.visible = !isFluidRecipe;
        fluidInputGauge.visible = isFluidRecipe;

        renderTitleTextWithOffset(guiGraphics, chemicalInputGauge.getRelativeRight());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
