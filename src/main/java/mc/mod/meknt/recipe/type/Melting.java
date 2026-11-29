package mc.mod.meknt.recipe.type;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.MeltingSer;
import mc.mod.meknt.util.util;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class Melting extends MekanismRecipe<SingleRecipeInput> {

    public static final RecipeType<Melting> TYPE = RecipeType.simple(MekNT.res("melting"));

    ItemStackIngredient m_in;
    FluidStack m_out;

    public ItemStackIngredient in() {
        return util.copy(m_in);
    }

    public FluidStack out() {
        return util.copy(m_out);
    }

    public int in_amount() {
        return in().ingredient().count();
    }

    public int out_amount() {
        return out().getAmount();
    }

    public Melting(ItemStackIngredient in, FluidStack out) {
        m_in = in;
        m_out = out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MeltingSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    public boolean test(SingleRecipeInput in) {
        return m_in.testType(in.getItem(0));
    }

    @Override
    public boolean matches(@Nonnull SingleRecipeInput arg0, @Nonnull Level arg1) {
        return test(arg0);
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }
    
}
