package mc.mod.meknt.recipe.type;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.base.MergedStackIngredient;
import mc.mod.meknt.base.SingleMergedRecipeInput;
import mc.mod.meknt.recipe.ser.MSRFuelSer;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class MSRHeatExchange extends MekanismRecipe<SingleMergedRecipeInput> {

    public static final RecipeType<MSRHeatExchange> TYPE = RecipeType.simple(MekNT.res("msr_heat_exchange"));

    private final MergedStackIngredient m_in;
    private final ChemicalStack m_out;

    public MergedStackIngredient in() {
        return util.copy(m_in);
    }

    public ChemicalStack out() {
        return util.copy(m_out);
    }

    public long in_amount() {
        return in().amount();
    }

    public long out_amount() {
        return out().getAmount();
    }

    public MSRHeatExchange(MergedStackIngredient in, ChemicalStack out) {
        m_in = in;
        m_out = out;
    }

    @SuppressWarnings("null")
    @Override
    public boolean matches(SingleMergedRecipeInput in, Level level) {
        return test(in);
    }

    public boolean test(SingleMergedRecipeInput in) {
        return m_in.testType(in.merged());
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
