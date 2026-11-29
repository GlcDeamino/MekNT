package mc.mod.meknt.recipe.input;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import net.minecraft.world.item.ItemStack;

public record VaporDepositionInput(
    ChemicalStack in1,
    ChemicalStack in2,
    ItemStack in3
) implements ChemicalRecipeInput {



    @Override
    public int size() {
        return 0;
    }

    @Override
    public ChemicalStack getChemical(int arg0) {
        if (arg0 == 0) return in1;
        if (arg0 == 1) return in2;
        return null;
    }

    @Override 
    public ItemStack getItem(int arg0) {
        return in3;
    }
    
}
