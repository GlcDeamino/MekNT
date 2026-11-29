package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Electrolysis;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Optional;

public class ElectrolysisSer implements RecipeSerializer<Electrolysis> {
    public static final ElectrolysisSer SER = new ElectrolysisSer();

    public static final MapCodec<Electrolysis> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ChemicalStackIngredient.CODEC.optionalFieldOf("input_chemical").forGetter(r -> Optional.ofNullable(r.in_chem())),
            FluidStackIngredient.CODEC.optionalFieldOf("input_fluid").forGetter(r -> Optional.ofNullable(r.in_fluid())),
            ChemicalStack.CODEC.optionalFieldOf("left").forGetter(r -> Optional.ofNullable(r.left())),
            ChemicalStack.CODEC.optionalFieldOf("right").forGetter(r -> Optional.ofNullable(r.right())),
            FluidStack.CODEC.optionalFieldOf("output_fluid").forGetter(r -> Optional.ofNullable(r.out_fluid())),
            Codec.LONG.fieldOf("energy").forGetter(r -> r.energy)
    ).apply(i, (optChem, optFluid, optLeft, optRight, optOutFluid, energy) -> {
        ChemicalStackIngredient inChem = optChem.orElse(null);
        FluidStackIngredient inFluid = optFluid.orElse(null);
        ChemicalStack left = optLeft.orElse(null);
        ChemicalStack right = optRight.orElse(null);
        FluidStack outFluid = optOutFluid.orElse(null);
        return new Electrolysis(inChem, inFluid, left, right, outFluid, energy);
    }));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Electrolysis> STREAM =
            StreamCodec.composite(
                    ByteBufCodecs.optional(ChemicalStackIngredient.STREAM_CODEC), r -> Optional.ofNullable(r.in_chem()),
                    ByteBufCodecs.optional(FluidStackIngredient.STREAM_CODEC), r -> Optional.ofNullable(r.in_fluid()),
                    ByteBufCodecs.optional(ChemicalStack.STREAM_CODEC), r -> Optional.ofNullable(r.left()),
                    ByteBufCodecs.optional(ChemicalStack.STREAM_CODEC), r -> Optional.ofNullable(r.right()),
                    ByteBufCodecs.optional(FluidStack.STREAM_CODEC), r -> Optional.ofNullable(r.out_fluid()),
                    ByteBufCodecs.VAR_LONG, r -> r.energy,
                    (optChem, optFluid, optLeft, optRight, optOutFluid, energy) ->
                            new Electrolysis(optChem.orElse(null), optFluid.orElse(null),
                                    optLeft.orElse(null), optRight.orElse(null), optOutFluid.orElse(null), energy)
            );

    @Override
    public MapCodec<Electrolysis> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Electrolysis> streamCodec() {
        return STREAM;
    }
}
