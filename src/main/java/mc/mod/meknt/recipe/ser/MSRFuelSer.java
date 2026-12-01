package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.MSRFuel;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

public class MSRFuelSer implements RecipeSerializer<MSRFuel> {

    public static final MSRFuelSer SER = new MSRFuelSer();

    private static final MapCodec<MSRFuel> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        FluidStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        FluidStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, MSRFuel::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, MSRFuel> STREAM = 
        StreamCodec.composite(
            FluidStackIngredient.STREAM_CODEC, r -> r.in(),
            FluidStack.STREAM_CODEC, r -> r.out(),
            MSRFuel::new
        );

    @Override
    public MapCodec<MSRFuel> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MSRFuel> streamCodec() {
        return STREAM;
    }
    
}
