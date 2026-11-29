package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.Fusion;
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
        ChemicalStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ChemicalStack.CODEC.fieldOf("out").forGetter(r -> r.out()),
        Codec.LONG.fieldOf("energy_per_op").forGetter(r -> r.energy_per_op),
        Codec.LONG.fieldOf("ignition_temp").forGetter(r -> r.ignition_temp),
        Codec.DOUBLE.fieldOf("neutron_flux").forGetter(r -> r.neutron_flux)
    ).apply(i, Fusion::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, Fusion> STREAM = 
        StreamCodec.composite(
            ChemicalStackIngredient.STREAM_CODEC, r -> r.in(), 
            ChemicalStack.STREAM_CODEC, r -> r.out(),
            ByteBufCodecs.VAR_LONG, r -> r.energy_per_op,
            ByteBufCodecs.VAR_LONG, r -> r.ignition_temp,
            ByteBufCodecs.DOUBLE, r -> r.neutron_flux,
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
