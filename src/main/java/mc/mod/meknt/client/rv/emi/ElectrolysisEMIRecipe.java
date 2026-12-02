package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.recipe.type.Electrolysis;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

public class ElectrolysisEMIRecipe extends MekanismEmiRecipe<Electrolysis> {

    public ElectrolysisEMIRecipe(Electrolysis recipe, ElectrolysisCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 64);
        if (recipe.in().isChemical()) {
            addInputDefinition(recipe.in().chemical());
        }
        if (recipe.in().isFluid()) {
            addInputDefinition(recipe.in().fluid());
        }
        addChemicalOutputDefinition(List.of(recipe.left()));
        addChemicalOutputDefinition(List.of(recipe.right()));
        if (recipe.extra() != null) {
            addChemicalOutputDefinition(List.of(recipe.extra()));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        Electrolysis r = recipe;

        // ===== 输入（和GUI一样，坐标5,10）二选一渲染 =====
        if (r.in().isChemical()) {
            var inChemGauge = GuiChemicalGauge.getDummy(GaugeType.SMALL.with(DataType.INPUT), this, 5, 15);
            initTank(widgetHolder, inChemGauge, input(0)).recipeContext(this);
        } else if (r.in().isFluid()) {
            var inFluidGauge = GuiFluidGauge.getDummy(GaugeType.SMALL.with(DataType.INPUT), this, 5, 15);
            initTank(widgetHolder, inFluidGauge, input(0)).recipeContext(this);
        }

        // 左化学输出 58,18
        GaugeType leftType = GaugeType.SMALL.with(DataType.OUTPUT_1);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(leftType, this, 58, 18), output(0)).recipeContext(this);

        GaugeType rightType = GaugeType.SMALL.with(DataType.OUTPUT_2);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(rightType, this, 100, 18), output(1)).recipeContext(this);

        if (r.extra() != null) {
            GaugeType extraType = GaugeType.SMALL.with(DataType.EXTRA);
            initTank(widgetHolder, GuiChemicalGauge.getDummy(extraType, this, 5, 45), output(2)).recipeContext(this);
        } else {
            GaugeType extraType = GaugeType.SMALL.with(DataType.EXTRA);
            initTank(widgetHolder, GuiChemicalGauge.getDummy(extraType, this, 5, 45), EmiIngredient.of(Ingredient.EMPTY));
        }

        // 进度条，对齐GUI 80,30，BI双向进度
        addConstantProgress(widgetHolder, ProgressType.BI, 80, 30);
    }
}
