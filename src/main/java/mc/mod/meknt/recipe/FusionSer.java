package mc.mod.meknt.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;


public class FusionSer implements RecipeSerializer<Fusion> {
    public static final FusionSer SER = new FusionSer();

    @SuppressWarnings("null")
    public static final MapCodec<Fusion> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ChemicalStackIngredient.CODEC.fieldOf("lhs").forGetter(r -> r.lhs),
        ChemicalStackIngredient.CODEC.fieldOf("rhs").forGetter(r -> r.rhs),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out),
        Codec.LONG.fieldOf("energy_per_op").forGetter(r -> r.energy_per_op),
        Codec.LONG.fieldOf("ignition_temp").forGetter(r -> r.ignition_temp)
    ).apply(i, Fusion::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Fusion> STREAM = 
        StreamCodec.composite(
            ChemicalStackIngredient.STREAM_CODEC, r -> r.lhs, 
            ChemicalStackIngredient.STREAM_CODEC, r -> r.rhs, 
            ChemicalStack.STREAM_CODEC, r -> r.out,
            ByteBufCodecs.VAR_LONG, r -> r.energy_per_op,
            ByteBufCodecs.VAR_LONG, r -> r.ignition_temp,
            Fusion::new
        );

    @Override
    public MapCodec<Fusion> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Fusion> streamCodec() {
        return STREAM;
    }
    
}
