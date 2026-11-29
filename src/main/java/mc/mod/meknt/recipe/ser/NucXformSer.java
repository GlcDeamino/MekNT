package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.NucXform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class NucXformSer implements RecipeSerializer<NucXform> {

    public static final NucXformSer SER = new NucXformSer();

    @SuppressWarnings("null")
    private static final MapCodec<NucXform> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        Ingredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ItemStack.CODEC.fieldOf("out").forGetter(r -> r.out()),
        Codec.FLOAT.fieldOf("radMin").forGetter(r -> r.radMin),
        Codec.FLOAT.fieldOf("radMax").forGetter(r -> r.radMax),
        Codec.FLOAT.fieldOf("pMin").forGetter(r -> r.pMin),
        Codec.FLOAT.fieldOf("pMax").forGetter(r -> r.pMax)
    ).apply(i, NucXform::new));

    @SuppressWarnings("null")
    private static final StreamCodec<RegistryFriendlyByteBuf, NucXform> STREAM =
        StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.in(),
            ItemStack.STREAM_CODEC, r -> r.out(),
            ByteBufCodecs.FLOAT, r -> r.radMin,
            ByteBufCodecs.FLOAT, r -> r.radMax,
            ByteBufCodecs.FLOAT, r -> r.pMin,
            ByteBufCodecs.FLOAT, r -> r.pMax,
            NucXform::new
        );

    @Override
    public MapCodec<NucXform> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, NucXform> streamCodec() {
        return STREAM;
    }
}