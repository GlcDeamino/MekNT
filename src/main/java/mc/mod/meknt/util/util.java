package mc.mod.meknt.util;

import mc.mod.meknt.base.MergedStackIngredient;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;


public class util {

    public static ItemStackIngredient copy(ItemStackIngredient i) {
        return ItemStackIngredient.of(i.ingredient());
    }

    public static FluidStackIngredient copy(FluidStackIngredient i) {
        return FluidStackIngredient.of(i.ingredient());
    } 

    public static ChemicalStackIngredient copy(ChemicalStackIngredient i) {
        return new ChemicalStackIngredient(i.ingredient(), i.amount());
    }

    public static MergedStackIngredient copy(MergedStackIngredient i) {
        return MergedStackIngredient.of(i);
    }

    public static ChemicalStack copy(ChemicalStack s) {
        return s.copy();
    }

    public static FluidStack copy(FluidStack s) {
        return s.copy();
    }

    @SuppressWarnings("null")
    public static Ingredient copy(Ingredient i) {
        return Ingredient.of(i.getItems());
    }

    public static ItemStack copy(ItemStack s) {
        return s.copy();
    }

}
