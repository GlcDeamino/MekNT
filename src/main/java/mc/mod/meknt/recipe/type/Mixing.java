package mc.mod.meknt.recipe.type;

import javax.annotation.Nonnull;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.input.BiFluidStackInput;
import mc.mod.meknt.recipe.ser.MixingSer;
import mc.mod.meknt.util.util;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class Mixing extends MekanismRecipe<BiFluidStackInput> {

    public static final RecipeType<Mixing> TYPE = RecipeType.simple(MekNT.res("mixing"));

    FluidStackIngredient m_in1;
    FluidStackIngredient m_in2;
    FluidStack m_out;

    public FluidStackIngredient in1() {
        return util.copy(m_in1);
    }

    public FluidStackIngredient in2() {
        return util.copy(m_in2);
    }

    public FluidStack out() {
        return util.copy(m_out);
    }

    public int in1_amount() {
        return in1().ingredient().amount();
    }

    public int in2_amount() {
        return in2().ingredient().amount();
    }

    public int out_amount() {
        return out().getAmount();
    }

    public Mixing(FluidStackIngredient in1, FluidStackIngredient in2, FluidStack out) {
        m_in1 = in1;
        m_in2 = in2;
        m_out = out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MixingSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    public boolean test(BiFluidStackInput in) {
        return m_in1.testType(in.in1()) && m_in2.testType(in.in2());
    }

    @Override
    public boolean matches(@Nonnull BiFluidStackInput arg0, @Nonnull Level arg1) {
        return test(arg0);
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }
    
}
