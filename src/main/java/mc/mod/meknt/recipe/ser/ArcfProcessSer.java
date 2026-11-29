package mc.mod.meknt.recipe.ser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mc.mod.meknt.recipe.type.ArcfProcess;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;


public class ArcfProcessSer implements RecipeSerializer<ArcfProcess> {
    public static final ArcfProcessSer SER = new ArcfProcessSer();

    public static final MapCodec<ArcfProcess> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ItemStackIngredient.CODEC.fieldOf("in").forGetter(r -> r.in()),
        ItemStack.CODEC.fieldOf("out").forGetter(r -> r.out())
    ).apply(i, ArcfProcess::new));

    @SuppressWarnings("null")
    public static final StreamCodec<RegistryFriendlyByteBuf, ArcfProcess> STREAM = 
        StreamCodec.composite(
            ItemStackIngredient.STREAM_CODEC, r -> r.in(), 
            ItemStack.STREAM_CODEC, r -> r.out(),
            ArcfProcess::new
        );

    @Override
    public MapCodec<ArcfProcess> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ArcfProcess> streamCodec() {
        return STREAM;
    }
    
}
