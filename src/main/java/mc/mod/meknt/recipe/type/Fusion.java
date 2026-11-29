package mc.mod.meknt.recipe.type;

import java.util.function.Predicate;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.FusionSer;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Fusion extends MekanismRecipe<SingleChemicalRecipeInput> implements Predicate<ChemicalStack> {
    public static final RecipeType<Fusion> TYPE = RecipeType.simple(MekNT.res("fusion"));

    private final ChemicalStackIngredient m_in;
    private final ChemicalStack m_out;
    public final long energy_per_op;
    public final long ignition_temp;
    public final double neutron_flux;

    public ChemicalStackIngredient in() {
        return util.copy(m_in);
    }

    public ChemicalStack out() {
        return util.copy(m_out);
    }

    public Fusion(ChemicalStackIngredient in, ChemicalStack out, long energy_per_op, long ignition_temp, double neutron_flux) {
        this.m_in = in;
        this.m_out = out;
        this.energy_per_op = energy_per_op;
        this.ignition_temp = ignition_temp;
        this.neutron_flux = neutron_flux;
    }

    public Chemical in_chem() {
        return this.in().ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical out_chem() {
        return this.out().getChemical();
    }

    public long in_amount() {
        return this.in().amount();
    }
    
    public long out_amount() {
        return this.out().getAmount();
    }

    @Override
    public RecipeType<Fusion> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return FusionSer.SER;
    }

    @Override
    public boolean matches(@Nonnull SingleChemicalRecipeInput input, @Nonnull Level l) {
        return test(input.getChemical(0));
    }

    public boolean test(ChemicalStack s) {
        return m_in.test(s);
    }
}
