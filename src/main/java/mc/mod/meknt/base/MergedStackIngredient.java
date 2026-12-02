package mc.mod.meknt.base;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.InputIngredient;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.fluids.FluidStack;

public class MergedStackIngredient implements InputIngredient<MergedStack> {

    private final @Nullable FluidStackIngredient fluid;
    private final @Nullable ChemicalStackIngredient chemical;

    private static final String KEY_TYPE = "type";
    private static final String TYPE_FLUID = "fluid";
    private static final String TYPE_CHEMICAL = "chemical";

    public static final MapCodec<MergedStackIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.fieldOf(KEY_TYPE).forGetter(ing -> ing.isFluid() ? TYPE_FLUID : TYPE_CHEMICAL),
            FluidStackIngredient.CODEC.optionalFieldOf(TYPE_FLUID).forGetter(ing -> ing.fluid == null ? null : Optional.of(ing.fluid)),
            ChemicalStackIngredient.CODEC.optionalFieldOf(TYPE_CHEMICAL).forGetter(ing -> ing.chemical == null ? null : Optional.of(ing.chemical))
    ).apply(inst, (type, optFluid, optChem) -> {
        if (TYPE_FLUID.equals(type)) {
            return of(optFluid.orElseThrow());
        } else if (TYPE_CHEMICAL.equals(type)) {
            return of(optChem.orElseThrow());
        }
        throw new IllegalArgumentException("Unknown MergedStackIngredient type: " + type);
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, MergedStackIngredient> STREAM_CODEC = new StreamCodec<>() {
        private static final byte MARKER_FLUID = 0;
        private static final byte MARKER_CHEMICAL = 1;

        @SuppressWarnings("null")
        @Override
        public void encode(@Nonnull RegistryFriendlyByteBuf buf, @Nonnull MergedStackIngredient val) {
            if (val.isFluid()) {
                buf.writeByte(MARKER_FLUID);
                FluidStackIngredient.STREAM_CODEC.encode(buf, val.fluid);
            } else {
                buf.writeByte(MARKER_CHEMICAL);
                ChemicalStackIngredient.STREAM_CODEC.encode(buf, val.chemical);
            }
        }

        @Override
        public @Nonnull MergedStackIngredient decode(@Nonnull RegistryFriendlyByteBuf buf) {
            byte marker = buf.readByte();
            if (marker == MARKER_FLUID) {
                FluidStackIngredient ing = FluidStackIngredient.STREAM_CODEC.decode(buf);
                return of(ing);
            } else if (marker == MARKER_CHEMICAL) {
                ChemicalStackIngredient ing = ChemicalStackIngredient.STREAM_CODEC.decode(buf);
                return of(ing);
            }
            throw new IllegalStateException("Invalid MergedStackIngredient stream marker: " + marker);
        }
    };

    private MergedStackIngredient(
            @Nullable FluidStackIngredient fluid,
            @Nullable ChemicalStackIngredient chemical
    ) {
        if (fluid != null && chemical != null) {
            throw new IllegalArgumentException("MergedStackIngredient 不能同时是流体和化学品 ingredient！");
        }
        if  (fluid == null && chemical == null) {
            throw new IllegalArgumentException("MergedStackIngredient 不能为空！");
        }
        this.fluid = fluid;
        this.chemical = chemical;
    }

    public static MergedStackIngredient of(@Nonnull FluidStackIngredient ingredient) {
        return new MergedStackIngredient(Objects.requireNonNull(ingredient), null);
    }

    public static MergedStackIngredient of(@Nonnull ChemicalStackIngredient ingredient) {
        return new MergedStackIngredient(null, Objects.requireNonNull(ingredient));
    }

    public static MergedStackIngredient of(@Nonnull MergedStackIngredient ingredient) {
        return new MergedStackIngredient(ingredient.fluid, ingredient.chemical);
    }

    public boolean isFluid() {
        return fluid != null;
    }

    public boolean isChemical() {
        return chemical != null;
    }

    @SuppressWarnings("null")
    @Override
    public boolean testType(@Nonnull MergedStack stack) {
        if (stack.isEmpty()) return false;
        if (isFluid()) {
            if (!stack.isFluid()) return false;
            return fluid.testType(stack.fluid());
        } else {
            if (!stack.isChemical()) return false;
            return chemical.testType(stack.chemical());
        }
    }

    @SuppressWarnings("null")
    @Override
    public boolean test(@SuppressWarnings("null") @Nonnull MergedStack stack) {
        if (stack.isEmpty()) return false;
        if (isFluid()) {
            if (!stack.isFluid()) return false;
            return fluid.test(stack.fluid());
        } else {
            if (!stack.isChemical()) return false;
            return chemical.test(stack.chemical());
        }
    }

    @Override
    public @Nonnull MergedStack getMatchingInstance(@SuppressWarnings("null") @Nonnull MergedStack stack) {
        if (stack.isEmpty()) return MergedStack.EMPTY;
        if (isFluid()) {
            if (!stack.isFluid()) return MergedStack.EMPTY;
            @SuppressWarnings("null")
            FluidStack match = fluid.getMatchingInstance(stack.fluid());
            return match.isEmpty() ? MergedStack.EMPTY : MergedStack.of(match);
        } else {
            if (!stack.isChemical()) return MergedStack.EMPTY;
            @SuppressWarnings("null")
            ChemicalStack match = chemical.getMatchingInstance(stack.chemical());
            return match.isEmpty() ? MergedStack.EMPTY : MergedStack.of(match);
        }
    }

    @SuppressWarnings("null")
    @Override
    public long getNeededAmount(@SuppressWarnings("null") @Nonnull MergedStack stack) {
        if (stack.isEmpty()) return 0;
        if (isFluid()) {
            return stack.isFluid() ? fluid.getNeededAmount(stack.fluid()) : 0;
        } else {
            return stack.isChemical() ? chemical.getNeededAmount(stack.chemical()) : 0;
        }
    }

    @SuppressWarnings("null")
    public long amount() {
        if (isFluid()) {
            return fluid.ingredient().amount();
        } else {
            return chemical.amount();
        }
    }

    @SuppressWarnings("null")
    @Override
    public @Nonnull List<MergedStack> getRepresentations() {
        List<MergedStack> result = new ArrayList<>();
        if (isFluid()) {
            for (FluidStack rep : fluid.getRepresentations()) {
                if (!rep.isEmpty()) result.add(MergedStack.of(rep));
            }
        } else {
            for (ChemicalStack rep : chemical.getRepresentations()) {
                if (!rep.isEmpty()) result.add(MergedStack.of(rep));
            }
        }
        return result;
    }

    @SuppressWarnings("null")
    @Override
    public boolean hasNoMatchingInstances() {
        return isFluid() ? fluid.hasNoMatchingInstances() : chemical.hasNoMatchingInstances();
    }

    @SuppressWarnings("null")
    @Override
    public void logMissingTags() {
        if (isFluid()) fluid.logMissingTags();
        else chemical.logMissingTags();
    }

    public ChemicalStackIngredient chemical() {
        return chemical;
    }

    public FluidStackIngredient fluid() {
        return fluid;
    }
}
