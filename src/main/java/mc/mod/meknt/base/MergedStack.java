package mc.mod.meknt.base;

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.fluids.FluidStack;

public class MergedStack {
    public static final MergedStack EMPTY = new MergedStack(null, null);

    private @Nullable FluidStack m_fluid;
    private @Nullable ChemicalStack m_chemical;

    private MergedStack(@Nullable FluidStack fluid, @Nullable ChemicalStack chemical) {
        if (fluid != null && chemical != null) {
            throw new IllegalArgumentException("MergedStack 不能同时包含 FluidStack 和 ChemicalStack！");
        }
        this.m_fluid = fluid;
        this.m_chemical = chemical;
    }

    public static MergedStack of(FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return EMPTY;
        }
        return new MergedStack(fluidStack.copy(), null);
    }

    public static MergedStack of(ChemicalStack chemicalStack) {
        if (chemicalStack == null || chemicalStack.isEmpty()) {
            return EMPTY;
        }
        return new MergedStack(null, chemicalStack.copy());
    }

    public MergedStack copy() {
        return new MergedStack(m_fluid == null ? null : m_fluid.copy(), m_chemical == null ? null : m_chemical.copy().copy());
    }

    public boolean isEmpty() {
        return m_fluid == null && m_chemical == null;
    }

    public boolean isFluid() {
        return m_fluid != null;
    }

    public boolean isChemical() {
        return m_chemical != null;
    }

    @SuppressWarnings("null")
    public FluidStack fluid() {
        if (!isFluid()) {
            return FluidStack.EMPTY;
        }
        return m_fluid.copy();
    }

    @SuppressWarnings("null")
    public ChemicalStack chemical() {
        if (!isChemical()) {
            return ChemicalStack.EMPTY;
        }
        return m_chemical.copy();
    }

    @SuppressWarnings("null")
    public Optional<FluidStack> optFluid() {
        if (!isFluid()) {
            return Optional.empty();
        }
        return Optional.of(m_fluid.copy());
    }

    @SuppressWarnings("null")
    public Optional<ChemicalStack> optChemical() {
        if (!isChemical()) {
            return Optional.empty();
        }
        return Optional.of(m_chemical.copy());
    }

    @SuppressWarnings("null")
    public long getAmount() {
        if (isEmpty())
            return 0;
        if (isFluid()) {
            return m_fluid.getAmount();
        } else {
            return m_chemical.getAmount();
        }
    }

    public MergedStack withAmount(long newAmount) {
        if (isEmpty())
            return EMPTY;
        if (newAmount == 0)
            return EMPTY;
        if (isFluid()) {
            @SuppressWarnings("null")
            FluidStack newFluid = m_fluid.copy();
            newFluid.setAmount((int) newAmount);
            return of(newFluid);
        } else {
            @SuppressWarnings("null")
            ChemicalStack newChem = m_chemical.copy();
            newChem.setAmount(newAmount);
            return of(newChem);
        }
    }

    // 在 MergedStack 类内部添加
    public static final MapCodec<MergedStack> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.fieldOf("type")
                    .forGetter(stack -> stack.isEmpty() ? "empty" : stack.isFluid() ? "fluid" : "chemical"),
            FluidStack.CODEC.optionalFieldOf("fluid").forGetter(
                    stack -> stack.optFluid()),
            ChemicalStack.CODEC.optionalFieldOf("chemical")
                    .forGetter(stack -> stack.optChemical()))
            .apply(inst, (type, optF, optC) -> {
                if ("empty".equals(type))
                    return EMPTY;
                if ("fluid".equals(type))
                    return of(optF.orElseThrow());
                if ("chemical".equals(type))
                    return of(optC.orElseThrow());
                throw new IllegalArgumentException("Unknown MergedStack type " + type);
            }));

    public static final StreamCodec<RegistryFriendlyByteBuf, MergedStack> STREAM_CODEC = new StreamCodec<>() {
        private static final byte MARKER_EMPTY = 0;
        private static final byte MARKER_FLUID = 1;
        private static final byte MARKER_CHEMICAL = 2;

        @Override
        public void encode(@Nonnull RegistryFriendlyByteBuf buf, @Nonnull MergedStack val) {
            if (val.isEmpty()) {
                buf.writeByte(MARKER_EMPTY);
            } else if (val.isFluid()) {
                buf.writeByte(MARKER_FLUID);
                FluidStack.STREAM_CODEC.encode(buf, val.fluid());
            } else {
                buf.writeByte(MARKER_CHEMICAL);
                ChemicalStack.STREAM_CODEC.encode(buf, val.chemical());
            }
        }

        @Override
        public MergedStack decode(@Nonnull RegistryFriendlyByteBuf buf) {
            byte m = buf.readByte();
            if (m == MARKER_EMPTY)
                return EMPTY;
            if (m == MARKER_FLUID)
                return of(FluidStack.STREAM_CODEC.decode(buf));
            if (m == MARKER_CHEMICAL)
                return of(ChemicalStack.STREAM_CODEC.decode(buf));
            throw new IllegalStateException("Bad MergedStack marker " + m);
        }
    };

    @Override
    public String toString() {
        if (isEmpty()) {
            return "MergedStack[EMPTY]";
        }
        if (isFluid()) {
            return "MergedStack[Fluid: " + m_fluid + "]";
        } else {
            return "MergedStack[Chemical: " + m_chemical + "]";
        }
    }
}
