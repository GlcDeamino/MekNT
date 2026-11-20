package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeType;

public class ChemRecipeBiPred<I extends ChemicalRecipeInput, R extends MekanismRecipe<I>> implements BiPredicate<ChemicalStack, @NotNull AutomationType> {
        private @NotNull RecipeType<R> r;
        private Function<R, ChemicalStackIngredient> f;

        public ChemRecipeBiPred(RecipeType<R> r, @NotNull Function<R, ChemicalStackIngredient> f) {
            this.f = f;
            this.r = r;
        }

        @SuppressWarnings("null")
        @Override
        public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
            var level = Minecraft.getInstance().level;
            if (level == null) return false;
            var recipes = level.getRecipeManager().getAllRecipesFor(r);
            boolean a = false;
            for (var i : recipes) {
                var holders = this.f.apply(i.value()).ingredient().getChemicalHolders();
                for (var h : holders)
                    if (h.value().equals(arg0.getChemical())) a = true;
            }
            return a;
        }

    }