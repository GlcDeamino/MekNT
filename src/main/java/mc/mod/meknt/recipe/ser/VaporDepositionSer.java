package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.VaporDeposition;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.Optional;

public class VaporDepositionSer implements RecipeSerializer<VaporDeposition> {
    public static final VaporDepositionSer SER = new VaporDepositionSer();

    private static final MapCodec<VaporDeposition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ChemicalStackIngredient.CODEC.fieldOf("in1").forGetter(r -> r.in1()),
        ChemicalStackIngredient.CODEC.optionalFieldOf("in2").forGetter(r -> Optional.ofNullable(r.in2())),
        ItemStackIngredient.CODEC.optionalFieldOf("in3").forGetter(r -> Optional.ofNullable(r.in3())),
        ItemStack.CODEC.fieldOf("out_solid").forGetter(r -> r.out_solid()),
        ChemicalStack.CODEC.optionalFieldOf("out_chem").forGetter(r -> Optional.ofNullable(r.out_chem()))
    ).apply(i, VaporDeposition::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, VaporDeposition> STREAM = StreamCodec.composite(
        ChemicalStackIngredient.STREAM_CODEC, r -> r.in1(),
        ByteBufCodecs.optional(ChemicalStackIngredient.STREAM_CODEC), r -> Optional.ofNullable(r.in2()),
        ByteBufCodecs.optional(ItemStackIngredient.STREAM_CODEC), r -> Optional.ofNullable(r.in3()),
        ItemStack.STREAM_CODEC, r -> r.out_solid(),
        ByteBufCodecs.optional(ChemicalStack.STREAM_CODEC), r -> Optional.ofNullable(r.out_chem()),
        VaporDeposition::new
    );

    @Override
    public MapCodec<VaporDeposition> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, VaporDeposition> streamCodec() {
        return STREAM;
    }

}
