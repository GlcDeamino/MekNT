package mc.mod.meknt.recipe.type;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.MSRFuelSer;
import mc.mod.meknt.util.util;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.vanilla_input.SingleFluidRecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class MSRFuel extends MekanismRecipe<SingleFluidRecipeInput> {

    public static final RecipeType<MSRFuel> TYPE = RecipeType.simple(MekNT.res("msr_fuel"));

    private final FluidStackIngredient m_in;
    private final FluidStack m_out;

    public FluidStackIngredient in() {
        return util.copy(m_in);
    }

    public FluidStack out() {
        return util.copy(m_out);
    }

    public int in_amount() {
        return in().ingredient().amount();
    }

    public int out_amount() {
        return out().getAmount();
    }

    public MSRFuel(FluidStackIngredient in, FluidStack out) {
        m_in = in;
        m_out = out;
    }

    @SuppressWarnings("null")
    @Override
    public boolean matches(SingleFluidRecipeInput in, Level level) {
        return test(in);
    }

    public boolean test(SingleFluidRecipeInput in) {
        return m_in.testType(in.fluid());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MSRFuelSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }
    
}
