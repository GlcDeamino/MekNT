package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.Combustion;
import mc.mod.meknt.recipe.Compress;
import mc.mod.meknt.recipe.NucXform;
import mc.mod.meknt.recipe.Electrolysis;
import mc.mod.meknt.recipe.Fusion;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekNTRecipe {
    @SuppressWarnings("null")
    public static final DeferredRegister<RecipeType<?>> REG =
        DeferredRegister.create(Registries.RECIPE_TYPE, MekNT.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<NucXform>> NUC_XFORM = REG.register("nuc_xform", () -> NucXform.TYPE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<Compress>> COMPRESS = REG.register("compress", () -> Compress.TYPE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<Combustion>> COMBUSTION = REG.register("combustion", () -> Combustion.TYPE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<Electrolysis>> ELECTROLYSIS = REG.register("electrolysis", () -> Electrolysis.TYPE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<Fusion>> FUSION = REG.register("fusion", () -> Fusion.TYPE);
}