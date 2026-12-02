package mc.mod.meknt.base;

import mekanism.api.chemical.ChemicalStack;
import net.neoforged.neoforge.fluids.FluidStack;

public record SingleMergedRecipeInput(MergedStack merged) implements MergedRecipeInput {

    @Override
    public int size() {
        if (merged.isFluid())
            return merged.fluid().getAmount();
        else
            return (int) merged.chemical().getAmount();
    }

    @Override
    public FluidStack getFluid(int arg0) {
        return merged.fluid();
    }

    @Override
    public ChemicalStack getChemical(int arg0) {
        return merged.chemical();
    }

    @Override
    public boolean isEmpty() {
        return merged.isEmpty();
    }

}
