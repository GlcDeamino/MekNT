package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.Combustion;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;

public class CombustionEMIRecipe extends MekanismEmiRecipe<Combustion> {

    public CombustionEMIRecipe(Combustion recipe, CombustionCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 64);
        addInputDefinition(recipe.fuel());
        addInputDefinition(recipe.oxidizer());
        addChemicalOutputDefinition(List.of(recipe.out()));
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        GaugeType fuel = GaugeType.STANDARD.with(DataType.INPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(fuel, this, 25, 13), input(0));
        GaugeType oxidizer = GaugeType.STANDARD.with(DataType.INPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(oxidizer, this, 133, 13), input(1));
        GaugeType type = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(type, this, 79, 13), output(0)).recipeContext(this);
        addConstantProgress(widgetHolder, ProgressType.SMALL_RIGHT, 47, 39);
        addConstantProgress(widgetHolder, ProgressType.SMALL_LEFT, 101, 39);
    }
}