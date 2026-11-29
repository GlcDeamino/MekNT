package mc.mod.meknt.recipe.input;

import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public record BiFluidStackInput(
    FluidStack in1,
    FluidStack in2
) implements FluidRecipeInput {

    @Override
    public ItemStack getItem(int p_346128_) {
        return ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return 0;
    }

    public FluidStack getFluid(int i) {
        return switch (i) {
            case 0 -> in1;
            case 1 -> in2;
            default -> null;
        };
    }

}
