package mc.mod.meknt.client.rv;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.client.rv.base.MSRRecipe;
import mc.mod.meknt.client.rv.emi.CombustionCategory;
import mc.mod.meknt.client.rv.emi.CombustionEMIRecipe;
import mc.mod.meknt.client.rv.emi.CompressCategory;
import mc.mod.meknt.client.rv.emi.CompressEMIRecipe;
import mc.mod.meknt.client.rv.emi.ElectrolysisCategory;
import mc.mod.meknt.client.rv.emi.ElectrolysisEMIRecipe;
import mc.mod.meknt.client.rv.emi.MSREMIRecipe;
import mc.mod.meknt.client.rv.emi.NucXformCategory;
import mc.mod.meknt.client.rv.emi.NucXformEMIRecipe;
import mc.mod.meknt.recipe.Compress;
import mc.mod.meknt.recipe.Combustion;
import mc.mod.meknt.recipe.Electrolysis;
import mc.mod.meknt.recipe.NucXform;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.client.recipe_viewer.emi.MekanismEmi;
import net.minecraft.client.Minecraft;

@EmiEntrypoint
public class MekNTEmi implements EmiPlugin {
    public static NucXformCategory NUC_XFORM_CAT = new NucXformCategory();
    public static CompressCategory COMPRESS_CAT = new CompressCategory();
    public static CombustionCategory COMBUSTION_CAT = new CombustionCategory();
    public static ElectrolysisCategory ELECTROLYSIS_CAT = new ElectrolysisCategory();

    @Override
    public void register(EmiRegistry reg) {
        addCategories(reg);
    }

    @SuppressWarnings("null")
    private void addCategories(EmiRegistry reg) {
        MekanismEmi.addCategoryAndRecipes(reg, MekNTRV.MSR, MSREMIRecipe::new,
                MSRRecipe.getMSRRecipes()
        );

        reg.addCategory(NUC_XFORM_CAT);
        reg.addWorkstation(NUC_XFORM_CAT, EmiStack.of(MekNTBlock.NUKE.get()));

        for (var i : Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(NucXform.TYPE)) {
            reg.addRecipe(new NucXformEMIRecipe(i.value(), NUC_XFORM_CAT));
        }

        reg.addCategory(COMPRESS_CAT);
        reg.addWorkstation(COMPRESS_CAT, EmiStack.of(MekNTBlock.COMPRESSOR.get()));

        for (var i : Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(Compress.TYPE)) {
            reg.addRecipe(new CompressEMIRecipe(i.value(), COMPRESS_CAT));
        }

        reg.addCategory(COMBUSTION_CAT);
        reg.addWorkstation(COMBUSTION_CAT, EmiStack.of(MekNTBlock.COMBUSTION_CHAMBER.get()));

        for (var i : Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(Combustion.TYPE)) {
            reg.addRecipe(new CombustionEMIRecipe(i.value(), COMBUSTION_CAT));
        }

        reg.addCategory(ELECTROLYSIS_CAT);
        reg.addWorkstation(ELECTROLYSIS_CAT, EmiStack.of(MekNTBlock.GAS_ELECTROLYZER.get()));

        for (var i : Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(Electrolysis.TYPE)) {
            reg.addRecipe(new ElectrolysisEMIRecipe(i.value(), ELECTROLYSIS_CAT));
        }
    }
}