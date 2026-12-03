package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.base.MergedStackIngredient;
import mc.mod.meknt.recipe.type.HeatExchange;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class HeatExchangeSer implements RecipeSerializer<HeatExchange> {

    public static final HeatExchangeSer SER = new HeatExchangeSer();

    private static final MapCodec<HeatExchange> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        MergedStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, HeatExchange::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, HeatExchange> STREAM = 
        StreamCodec.composite(
            MergedStackIngredient.STREAM_CODEC, r -> r.in(),
            ChemicalStack.STREAM_CODEC, r -> r.out(),
            HeatExchange::new
        );

    @Override
    public MapCodec<HeatExchange> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, HeatExchange> streamCodec() {
        return STREAM;
    }
    
}
