package mc.mod.meknt.recipe;

import java.util.function.Predicate;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Electrolysis extends MekanismRecipe<SingleChemicalRecipeInput> implements Predicate<ChemicalStack> {
    public static final RecipeType<Electrolysis> TYPE = RecipeType.simple(MekNT.res("electrolysis"));

    private final ChemicalStackIngredient m_in;
    private final ChemicalStack m_left;
    private final ChemicalStack m_right;
    public final long energy;

    public ChemicalStackIngredient in() {
        return util.copy(m_in);
    }

    public ChemicalStack left() {
        return util.copy(m_left);
    }

    public ChemicalStack right() {
        return util.copy(m_right);
    }

    public Electrolysis(ChemicalStackIngredient in, ChemicalStack left, ChemicalStack right, long energy) {
        this.m_in = in;
        this.m_left = left;
        this.m_right = right;
        this.energy = energy;
    }

    public Chemical in_chem() {
        return this.in().ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical left_chem() {
        return this.left().getChemical();
    }

    public Chemical right_chem() {
        return this.right().getChemical();
    }

    public long in_amount() {
        return this.in().amount();
    }
    
    public long left_amount() {
        return this.left().getAmount();
    }

    public long right_amount() {
        return this.right().getAmount();
    }

    @Override
    public RecipeType<Electrolysis> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ElectrolysisSer.SER;
    }

    @Override
    public boolean matches(@Nonnull SingleChemicalRecipeInput input, @Nonnull Level l) {
        return test(input.getChemical(0));
    }

    @Override
    public boolean test(ChemicalStack s) {
        return m_in.test(s);
    }
}
