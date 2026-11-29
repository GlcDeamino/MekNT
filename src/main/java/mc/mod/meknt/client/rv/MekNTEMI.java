package mc.mod.meknt.client.rv;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.client.rv.base.MSRRecipe;
import mc.mod.meknt.client.rv.emi.CentrifugalCategory;
import mc.mod.meknt.client.rv.emi.CentrifugalEMIRecipe;
import mc.mod.meknt.client.rv.emi.CombustionCategory;
import mc.mod.meknt.client.rv.emi.CombustionEMIRecipe;
import mc.mod.meknt.client.rv.emi.CompressCategory;
import mc.mod.meknt.client.rv.emi.CompressEMIRecipe;
import mc.mod.meknt.client.rv.emi.ElectrolysisCategory;
import mc.mod.meknt.client.rv.emi.ElectrolysisEMIRecipe;
import mc.mod.meknt.client.rv.emi.FusionCategory;
import mc.mod.meknt.client.rv.emi.FusionEMIRecipe;
import mc.mod.meknt.client.rv.emi.MSREMIRecipe;
import mc.mod.meknt.client.rv.emi.MeltingCategory;
import mc.mod.meknt.client.rv.emi.MeltingEMIRecipe;
import mc.mod.meknt.client.rv.emi.MixingCategory;
import mc.mod.meknt.client.rv.emi.MixingEMIRecipe;
import mc.mod.meknt.client.rv.emi.NucXformCategory;
import mc.mod.meknt.client.rv.emi.NucXformEMIRecipe;
import mc.mod.meknt.client.rv.emi.VaporDepositionCategory;
import mc.mod.meknt.client.rv.emi.VaporDepositionEMIRecipe;
import mc.mod.meknt.recipe.type.Centrifugal;
import mc.mod.meknt.recipe.type.Combustion;
import mc.mod.meknt.recipe.type.Compress;
import mc.mod.meknt.recipe.type.Electrolysis;
import mc.mod.meknt.recipe.type.Fusion;
import mc.mod.meknt.recipe.type.Melting;
import mc.mod.meknt.recipe.type.Mixing;
import mc.mod.meknt.recipe.type.NucXform;
import mc.mod.meknt.recipe.type.VaporDeposition;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.client.recipe_viewer.emi.MekanismEmi;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EmiEntrypoint
public class MekNTEMI implements EmiPlugin {
    public static final NucXformCategory NUC_XFORM_CAT = new NucXformCategory();
    public static final CompressCategory COMPRESS_CAT = new CompressCategory();
    public static final CombustionCategory COMBUSTION_CAT = new CombustionCategory();
    public static final ElectrolysisCategory ELECTROLYSIS_CAT = new ElectrolysisCategory();
    public static final FusionCategory FUSION_CAT = new FusionCategory();
    public static final CentrifugalCategory CENTRIFUGAL_CAT = new CentrifugalCategory();
    public static final VaporDepositionCategory VAPOR_DEPOSITION_CAT = new VaporDepositionCategory();
    public static final MeltingCategory MELTING_CAT = new MeltingCategory();
    public static final MixingCategory MIXING_CAT = new MixingCategory();

    @Override
    public void register(EmiRegistry reg) {
        addCategories(reg);
    }

    @SuppressWarnings("null")
    private void addCategories(EmiRegistry reg) {
        var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();

        MekanismEmi.addCategoryAndRecipes(reg, MekNTRV.MSR, MSREMIRecipe::new,
                MSRRecipe.getMSRRecipes());

        reg.addCategory(NUC_XFORM_CAT);
        reg.addWorkstation(NUC_XFORM_CAT, EmiStack.of(MekNTBlock.NUKE.get()));

        for (var i : rmgr.getAllRecipesFor(NucXform.TYPE)) {
            reg.addRecipe(new NucXformEMIRecipe(i.value(), NUC_XFORM_CAT, i.id()));
        }

        reg.addCategory(COMPRESS_CAT);
        reg.addWorkstation(COMPRESS_CAT, EmiStack.of(MekNTBlock.COMPRESSOR.get()));

        for (var i : rmgr.getAllRecipesFor(Compress.TYPE)) {
            reg.addRecipe(new CompressEMIRecipe(i.value(), COMPRESS_CAT, i.id()));
        }

        reg.addCategory(COMBUSTION_CAT);
        reg.addWorkstation(COMBUSTION_CAT, EmiStack.of(MekNTBlock.COMBUSTION_CHAMBER.get()));

        for (var i : rmgr.getAllRecipesFor(Combustion.TYPE)) {
            reg.addRecipe(new CombustionEMIRecipe(i.value(), COMBUSTION_CAT, i.id()));
        }

        reg.addCategory(ELECTROLYSIS_CAT);
        reg.addWorkstation(ELECTROLYSIS_CAT, EmiStack.of(MekNTBlock.ELECTROLYZER.get()));

        for (var i : rmgr.getAllRecipesFor(Electrolysis.TYPE)) {
            reg.addRecipe(new ElectrolysisEMIRecipe(i.value(), ELECTROLYSIS_CAT, i.id()));
        }

        reg.addCategory(FUSION_CAT);
        reg.addWorkstation(FUSION_CAT, EmiStack.of(MekNTBlock.ICF_CTRL.get()));
        reg.addWorkstation(FUSION_CAT, EmiStack.of(MekNTBlock.MCF_CORE.get()));

        for (var i : rmgr.getAllRecipesFor(Fusion.TYPE)) {
            reg.addRecipe(new FusionEMIRecipe(i.value(), FUSION_CAT, i.id()));
        }

        reg.addCategory(CENTRIFUGAL_CAT);
        reg.addWorkstation(CENTRIFUGAL_CAT, EmiStack.of(MekNTBlock.CENTRIFUGE.get()));

        for (var i : rmgr.getAllRecipesFor(Centrifugal.TYPE)) {
            reg.addRecipe(new CentrifugalEMIRecipe(i.value(), CENTRIFUGAL_CAT, i.id()));
        }

        reg.addCategory(VAPOR_DEPOSITION_CAT);
        reg.addWorkstation(VAPOR_DEPOSITION_CAT, EmiStack.of(MekNTBlock.CVD_CHAMBER.get()));

        for (var i : rmgr.getAllRecipesFor(VaporDeposition.TYPE)) {
            reg.addRecipe(new VaporDepositionEMIRecipe(i.value(), VAPOR_DEPOSITION_CAT, i.id()));
        }

        reg.addCategory(MELTING_CAT);
        reg.addWorkstation(MELTING_CAT, EmiStack.of(MekNTBlock.MELTER.get()));

        for (var i : rmgr.getAllRecipesFor(Melting.TYPE)) {
            reg.addRecipe(new MeltingEMIRecipe(i.value(), MELTING_CAT, i.id()));
        }

        reg.addCategory(MIXING_CAT);
        reg.addWorkstation(MIXING_CAT, EmiStack.of(MekNTBlock.MIXER.get()));

        for (var i : rmgr.getAllRecipesFor(Mixing.TYPE)) {
            reg.addRecipe(new MixingEMIRecipe(i.value(), MIXING_CAT, i.id()));
        }
    }
}