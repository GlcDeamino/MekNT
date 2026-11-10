package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.CompressSer;
import mc.mod.meknt.recipe.NucXformSer;
import mc.mod.meknt.recipe.CombustionSer;
import mc.mod.meknt.recipe.ElectrolysisSer;
import mc.mod.meknt.recipe.FusionSer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekNTRecipeSer {
    @SuppressWarnings("null")
    public static final DeferredRegister<RecipeSerializer<?>> REG =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, MekNT.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, NucXformSer> NUC_XFORM = REG.register("nuc_xform", () -> NucXformSer.SER);
    public static final DeferredHolder<RecipeSerializer<?>, CompressSer> COMPRESS = REG.register("compress", () -> CompressSer.SER);
    public static final DeferredHolder<RecipeSerializer<?>, CombustionSer> COMBUSTION = REG.register("combustion", () -> CombustionSer.SER);
    public static final DeferredHolder<RecipeSerializer<?>, ElectrolysisSer> ELECTROLYSIS = REG.register("electrolysis", () -> ElectrolysisSer.SER);
    public static final DeferredHolder<RecipeSerializer<?>, FusionSer> FUSION = REG.register("fusion", () -> FusionSer.SER);
}
