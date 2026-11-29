package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Mixing;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

public class MixingSer implements RecipeSerializer<Mixing> {

    public static final MixingSer SER = new MixingSer();

    private static final MapCodec<Mixing> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        FluidStackIngredient.CODEC.fieldOf("in1").forGetter(r -> r.in1()),
        FluidStackIngredient.CODEC.fieldOf("in2").forGetter(r -> r.in2()),
        FluidStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, Mixing::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, Mixing> STREAM = 
        StreamCodec.composite(
            FluidStackIngredient.STREAM_CODEC, r -> r.in1(),
            FluidStackIngredient.STREAM_CODEC, r -> r.in2(),
            FluidStack.STREAM_CODEC, r -> r.out(),
            Mixing::new
        );

    @Override
    public MapCodec<Mixing> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Mixing> streamCodec() {
        return STREAM;
    }
    
}
