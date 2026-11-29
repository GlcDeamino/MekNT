package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Melting;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

public class MeltingSer implements RecipeSerializer<Melting> {

    public static final MeltingSer SER = new MeltingSer();

    private static final MapCodec<Melting> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ItemStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        FluidStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, Melting::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, Melting> STREAM = 
        StreamCodec.composite(
            ItemStackIngredient.STREAM_CODEC, r -> r.in(),
            FluidStack.STREAM_CODEC, r -> r.out(),
            Melting::new
        );

    @Override
    public MapCodec<Melting> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Melting> streamCodec() {
        return STREAM;
    }
    
}
