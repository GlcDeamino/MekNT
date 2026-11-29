package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Compress;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;


public class CompressSer implements RecipeSerializer<Compress> {
    public static final CompressSer SER = new CompressSer();

    @SuppressWarnings("null")
    public static final MapCodec<Compress> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ChemicalStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out()),
        Codec.BOOL.fieldOf("overload").forGetter(r -> r.overload)
    ).apply(i, Compress::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Compress> STREAM = 
        StreamCodec.composite(
            ChemicalStackIngredient.STREAM_CODEC, r -> r.in(), 
            ChemicalStack.STREAM_CODEC, r -> r.out(),
            ByteBufCodecs.BOOL, r -> r.overload,
            Compress::new
        );

    @Override
    public MapCodec<Compress> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Compress> streamCodec() {
        return STREAM;
    }
    
}
