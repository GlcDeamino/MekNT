package mc.mod.meknt.util;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;


public class util {

    public static ChemicalStackIngredient copy(ChemicalStackIngredient i) {
        return new ChemicalStackIngredient(i.ingredient(), i.amount());
    }

    public static ChemicalStack copy(ChemicalStack s) {
        return s.copy();
    }

    public static Ingredient copy(Ingredient i) {
        return new Ingredient(i.getCustomIngredient());
    }

    public static ItemStack copy(ItemStack s) {
        return s.copy();
    }

}
