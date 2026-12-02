package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.base.MergedStackIngredient;
import mc.mod.meknt.recipe.type.MSRHeatExchange;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class MSRHeatExchangeSer implements RecipeSerializer<MSRHeatExchange> {

    public static final MSRHeatExchangeSer SER = new MSRHeatExchangeSer();

    private static final MapCodec<MSRHeatExchange> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        MergedStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, MSRHeatExchange::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, MSRHeatExchange> STREAM = 
        StreamCodec.composite(
            MergedStackIngredient.STREAM_CODEC, r -> r.in(),
            ChemicalStack.STREAM_CODEC, r -> r.out(),
            MSRHeatExchange::new
        );

    @Override
    public MapCodec<MSRHeatExchange> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MSRHeatExchange> streamCodec() {
        return STREAM;
    }
    
}
