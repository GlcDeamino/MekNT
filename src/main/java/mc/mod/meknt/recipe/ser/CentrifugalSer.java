package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Centrifugal;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;


public class CentrifugalSer implements RecipeSerializer<Centrifugal> {
    public static final CentrifugalSer SER = new CentrifugalSer();

    @SuppressWarnings("null")
    public static final MapCodec<Centrifugal> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ChemicalStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ChemicalStack.CODEC.fieldOf("left").forGetter(r -> r.left()),
        ChemicalStack.CODEC.fieldOf("right").forGetter(r -> r.right()),
        Codec.BOOL.fieldOf("overload").forGetter(r -> r.overload)
    ).apply(i, Centrifugal::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Centrifugal> STREAM = 
        StreamCodec.composite(
            ChemicalStackIngredient.STREAM_CODEC, r -> r.in(), 
            ChemicalStack.STREAM_CODEC, r -> r.left(),
            ChemicalStack.STREAM_CODEC, r -> r.right(),
            ByteBufCodecs.BOOL, r -> r.overload,
            Centrifugal::new
        );

    @Override
    public MapCodec<Centrifugal> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Centrifugal> streamCodec() {
        return STREAM;
    }
    
}
