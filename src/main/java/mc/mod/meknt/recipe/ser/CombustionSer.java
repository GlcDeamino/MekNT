package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Combustion;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;


public class CombustionSer implements RecipeSerializer<Combustion> {
    public static final CombustionSer SER = new CombustionSer();

    public static final MapCodec<Combustion> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ChemicalStackIngredient.CODEC.fieldOf("fuel").forGetter(r -> r.fuel()),
        ChemicalStackIngredient.CODEC.fieldOf("oxidizer").forGetter(r -> r.oxidizer()),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, Combustion::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Combustion> STREAM = 
        StreamCodec.composite(
            ChemicalStackIngredient.STREAM_CODEC, r -> r.fuel(), 
            ChemicalStackIngredient.STREAM_CODEC, r -> r.oxidizer(), 
            ChemicalStack.STREAM_CODEC, r -> r.out(),
            Combustion::new
        );

    @Override
    public MapCodec<Combustion> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Combustion> streamCodec() {
        return STREAM;
    }
    
}
