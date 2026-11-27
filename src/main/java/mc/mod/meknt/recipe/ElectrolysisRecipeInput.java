package mc.mod.meknt.recipe;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public record ElectrolysisRecipeInput(
        ChemicalStack chemical,
        FluidStack fluid
) implements ChemicalRecipeInput, FluidRecipeInput {
    @Override
    public int size() {
        return 0;
    }

    @Override 
    public ItemStack getItem(int arg0) {
        return ItemStack.EMPTY;
    }

    @Override
    public FluidStack getFluid(int arg0) {
        return fluid;
    }

    @Override
    public ChemicalStack getChemical(int arg0) {
        return chemical;
    }

    @Override 
    public boolean isEmpty() {
        return fluid.isEmpty() && chemical.isEmpty();
    }
}
