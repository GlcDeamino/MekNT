package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.recipe.Fusion;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.resources.ResourceLocation;

public class FusionEMIRecipe extends MekanismEmiRecipe<Fusion> {

    public FusionEMIRecipe(Fusion recipe, FusionCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 80);
        addInputDefinition(recipe.in());
        addChemicalOutputDefinition(List.of(recipe.out()));
    }

    @Override
    public void addWidgets(WidgetHolder widget) {
        GaugeType type1 = GaugeType.STANDARD.with(DataType.INPUT);
        initTank(widget, GuiChemicalGauge.getDummy(type1, this, 25, 13), input(0));
        GaugeType type = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widget, GuiChemicalGauge.getDummy(type, this, 133, 13), output(0)).recipeContext(this);
        addConstantProgress(widget, ProgressType.LARGE_RIGHT, 64, 39);
        widget.addText(MekNTLang.FUSION_IGNITION_TEMP.translate(MekanismUtils.getTemperatureDisplay(recipe.ignition_temp, TemperatureUnit.KELVIN, false)), 0, 64, 0x404040, false);
        widget.addText(MekNTLang.NEUTRON_FLUX.translate(recipe.neutron_flux), 0, 72, 0x404040, false);
    }
}