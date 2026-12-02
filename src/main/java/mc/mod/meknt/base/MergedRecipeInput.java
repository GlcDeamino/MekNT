package mc.mod.meknt.base;

import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import net.minecraft.world.item.ItemStack;

public interface MergedRecipeInput extends ChemicalRecipeInput, FluidRecipeInput {
    @Override
    default ItemStack getItem(int index) {
        return ItemStack.EMPTY;
    }

    @Override
    default boolean isEmpty() {
        return true;
    }
}
