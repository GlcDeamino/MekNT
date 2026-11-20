package mc.mod.meknt.client.rv.base;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTChem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributes;
import mekanism.api.datamaps.IMekanismDataMapTypes;
import mekanism.api.datamaps.chemical.attribute.CooledCoolant;
import mekanism.api.math.MathUtils;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.client.recipe_viewer.RecipeViewerUtils;
import mekanism.client.recipe_viewer.emi.INamedRVRecipe;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.util.HeatUtils;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import org.jetbrains.annotations.Nullable;

public record MSRRecipe(ResourceLocation id, @Nullable ChemicalStackIngredient inputCoolant,
      ChemicalStackIngredient fuel, ChemicalStack outputCoolant, ChemicalStack waste) implements INamedRVRecipe {
   @SuppressWarnings("null")
public static final Codec<MSRRecipe> CODEC = RecordCodecBuilder.create((instance) -> instance
         .group(ResourceLocation.CODEC.fieldOf("id").forGetter(MSRRecipe::id),
               ChemicalStackIngredient.CODEC.optionalFieldOf("extra_input")
                     .forGetter((recipe) -> Optional.ofNullable(recipe.inputCoolant())),
               ChemicalStackIngredient.CODEC.fieldOf("input").forGetter(MSRRecipe::fuel),
               ChemicalStack.CODEC.fieldOf("secondary_output").forGetter(MSRRecipe::outputCoolant),
               ChemicalStack.CODEC.fieldOf("output").forGetter(MSRRecipe::waste))
         .apply(instance, (id, inputCoolant, fuel, outputCoolant, waste) -> new MSRRecipe(id,
               (ChemicalStackIngredient) inputCoolant.orElse((ChemicalStackIngredient) null), fuel, outputCoolant, waste)));

   public FluidStackIngredient waterInput() {
      return IngredientCreatorAccess.fluid().from(FluidTags.WATER,
            MathUtils.clampToInt(this.outputCoolant().getAmount()));
   }

   @SuppressWarnings({ "removal", "unchecked", "null" })
   public static List<MSRRecipe> getMSRRecipes() {
      List<MSRRecipe> recipes = new ArrayList<>();
      long energyPerFuel = MekanismGeneratorsConfig.generators.energyPerFissionFuel.get();
      long coolantAmount = Math
            .round((double) energyPerFuel * HeatUtils.getSteamEnergyEfficiency() / HeatUtils.getWaterThermalEnthalpy());
      recipes.add(new MSRRecipe(RecipeViewerUtils.synthetic(MekNT.res("water"), "msr"),
            (ChemicalStackIngredient) null,
            IngredientCreatorAccess.chemicalStack().fromHolder(MekNTChem.MSR_FUEL, 1),
            MekanismChemicals.STEAM.asStack(coolantAmount), MekanismChemicals.NUCLEAR_WASTE.asStack(1L)));

      for (Map.Entry<ResourceKey<Chemical>, CooledCoolant> entry : MekanismAPI.CHEMICAL_REGISTRY
            .getDataMap(IMekanismDataMapTypes.INSTANCE.cooledChemicalCoolant()).entrySet()) {
         @SuppressWarnings("rawtypes")
         ResourceKey<Chemical> key = (ResourceKey) entry.getKey();
         CooledCoolant coolant = (CooledCoolant) entry.getValue();
         long amount = Math.round((double) energyPerFuel / coolant.thermalEnthalpy());
         recipes.add(new MSRRecipe(RecipeViewerUtils.synthetic(key.location(), "msr", "meknt"),
               IngredientCreatorAccess.chemicalStack().fromHolder(MekanismAPI.CHEMICAL_REGISTRY.getHolderOrThrow(key),
                     amount),
               IngredientCreatorAccess.chemicalStack().fromHolder(MekNTChem.MSR_FUEL, 1),
               coolant.heat(amount), MekanismChemicals.NUCLEAR_WASTE.asStack(1L)));
      }

      for (Chemical chemical : MekanismAPI.CHEMICAL_REGISTRY) {
         ChemicalAttributes.CooledCoolant cooledCoolant = (ChemicalAttributes.CooledCoolant) chemical
               .getLegacy(ChemicalAttributes.CooledCoolant.class);
         if (cooledCoolant != null) {
            Chemical heatedCoolant = cooledCoolant.getHeatedChemical();
            long amount = Math.round((double) energyPerFuel / cooledCoolant.getThermalEnthalpy());
            recipes.add(new MSRRecipe(RecipeViewerUtils.synthetic(chemical.toString(), "msr", "meknt"),
                  IngredientCreatorAccess.chemicalStack().from(chemical, amount),
                  IngredientCreatorAccess.chemicalStack().fromHolder(MekNTChem.MSR_FUEL, 1),
                  heatedCoolant.getStack(amount), MekanismChemicals.NUCLEAR_WASTE.asStack(1L)));
         }
      }

      return recipes;
   }
}
