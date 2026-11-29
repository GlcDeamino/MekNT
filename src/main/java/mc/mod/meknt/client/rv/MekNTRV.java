package mc.mod.meknt.client.rv;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.client.rv.base.MSRRecipe;
import mc.mod.meknt.recipe.type.NucXform;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.client.recipe_viewer.type.FakeRVRecipeType;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.minecraft.world.level.ItemLike;

public class MekNTRV {
   public static final FakeRVRecipeType<MSRRecipe> MSR = new FakeRVRecipeType<>(MekNT.res("msr"), MekanismUtils.getResource(ResourceType.GUI, "radioactive.png"), MekNTLang.MSR, MSRRecipe.class, -6, -13, 182, 60, new ItemLike[]{MekNTBlock.MSR_CASING, MekNTBlock.MSR_PORT, MekNTBlock.MSR_LOGIC_ADAPTER, GeneratorsBlocks.FISSION_FUEL_ASSEMBLY, GeneratorsBlocks.CONTROL_ROD_ASSEMBLY});
   public static final FakeRVRecipeType<NucXform> NUC_XFORM = new FakeRVRecipeType<>(MekNT.res("nuc_xform"), MekanismUtils.getResource(ResourceType.TEXTURE_BLOCKS, "nuke_side.png"), MekNTLang.NUC_XFORM, NucXform.class, -6, -13, 128, 60, new ItemLike[]{MekNTBlock.NUKE});
}
