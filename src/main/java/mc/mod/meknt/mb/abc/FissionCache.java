package mc.mod.meknt.mb.abc;

import mekanism.api.SerializationConstants;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.util.NBTUtils;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;


public abstract class FissionCache<Data extends FissionData<?>> extends MultiblockCache<Data> {

    protected double reactorDamage;
    protected double rateLimit = -1;
    protected double burnRemaining;
    protected double partialWaste;
    protected double activationRemaining;
    protected double partialActivationOutput;
    protected boolean active;
    protected boolean forceDisable;

    protected double powerFraction;
    protected double decayHeatFraction;
    protected double lastReactivity;
    protected double shutdownAge = -1;
    protected double shutdownReferenceBurn;
    protected double rodInsertion;
    protected double tipPulseRemaining;
    protected double prevFuelFill;
    protected double[] precursor = new double[FissionData.PRECURSOR_GROUPS];

    protected boolean meltdownCapable() {
        return true;
    }

    protected double resolveRateLimit() {
        if (rateLimit == -1) {
            return MekanismGeneratorsConfig.generators.defaultBurnRate.get();
        }
        return rateLimit;
    }

    @Override
    public void merge(MultiblockCache<Data> mergeCache, RejectContents rejectContents) {
        super.merge(mergeCache, rejectContents);
        FissionCache<?> other = (FissionCache<?>) mergeCache;

        if (meltdownCapable()) {
            reactorDamage = Math.max(reactorDamage, other.reactorDamage);
            burnRemaining += other.burnRemaining;
            partialWaste += other.partialWaste;
        }
        rateLimit = Math.max(rateLimit, other.rateLimit);
        activationRemaining += other.activationRemaining;
        partialActivationOutput += other.partialActivationOutput;
        active |= other.active;
        forceDisable |= other.forceDisable;

        boolean otherLive = other.active && !other.forceDisable;
        boolean thisLive = active && !forceDisable;
        if (otherLive && !thisLive) {
            powerFraction = other.powerFraction;
            decayHeatFraction = other.decayHeatFraction;
            lastReactivity = other.lastReactivity;
            shutdownAge = other.shutdownAge;
            shutdownReferenceBurn = other.shutdownReferenceBurn;
            rodInsertion = other.rodInsertion;
            tipPulseRemaining = other.tipPulseRemaining;
            prevFuelFill = other.prevFuelFill;
            precursor = other.precursor.clone();
        } else if (otherLive == thisLive) {
            powerFraction += other.powerFraction;
            decayHeatFraction += other.decayHeatFraction;
            for (int i = 0; i < precursor.length; i++) {
                precursor[i] += other.precursor[i];
            }
            if (shutdownAge < 0 || (other.shutdownAge >= 0 && other.shutdownAge < shutdownAge)) {
                shutdownAge = other.shutdownAge;
                shutdownReferenceBurn = other.shutdownReferenceBurn;
            }
            tipPulseRemaining += other.tipPulseRemaining;
        }
    }

    @Override
    public void apply(HolderLookup.Provider provider, Data data) {
        super.apply(provider, data);
        if (meltdownCapable()) {
            data.reactorDamage = reactorDamage;
            data.burnRemaining = burnRemaining;
            data.partialWaste = partialWaste;
        }
        data.rateLimit = Mth.clamp(resolveRateLimit(), 0, data.getMaxBurnRate());
        data.activationRemaining = activationRemaining;
        data.partialActivationOutput = partialActivationOutput;
        data.setForceDisable(forceDisable);
        data.setActive(active);

        FissionData.KineticsState st = new FissionData.KineticsState();
        st.powerFraction = Math.max(0, Math.min(powerFraction, 1.0));
        st.decayHeatFraction = decayHeatFraction;
        st.lastReactivity = lastReactivity;
        st.shutdownAge = shutdownAge;
        st.shutdownReferenceBurn = shutdownReferenceBurn;
        st.rodInsertion = rodInsertion;
        st.tipPulseRemaining = tipPulseRemaining;
        st.prevFuelFill = prevFuelFill;
        st.precursor = precursor.clone();
        data.restoreKinetics(st);
    }

    @Override
    public void sync(Data data) {
        super.sync(data);
        if (meltdownCapable()) {
            reactorDamage = data.reactorDamage;
            burnRemaining = data.burnRemaining;
            partialWaste = data.partialWaste;
        }
        rateLimit = data.rateLimit;
        activationRemaining = data.activationRemaining;
        partialActivationOutput = data.partialActivationOutput;
        forceDisable = data.isForceDisabled();
        active = data.isActive();

        FissionData.KineticsState st = data.captureKinetics();
        powerFraction = st.powerFraction;
        decayHeatFraction = st.decayHeatFraction;
        lastReactivity = st.lastReactivity;
        shutdownAge = st.shutdownAge;
        shutdownReferenceBurn = st.shutdownReferenceBurn;
        rodInsertion = st.rodInsertion;
        tipPulseRemaining = st.tipPulseRemaining;
        prevFuelFill = st.prevFuelFill;
        precursor = st.precursor.clone();
    }

    public void resetAfterMeltdown() {
        active = false;
    }

    @Override
    public void load(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.load(provider, nbtTags);
        if (meltdownCapable()) {
            reactorDamage = nbtTags.getDouble(SerializationConstants.REACTOR_DAMAGE);
            burnRemaining = nbtTags.getDouble(SerializationConstants.BURN_TIME);
            partialWaste = nbtTags.getDouble(SerializationConstants.PARTIAL_WASTE);
        }
        NBTUtils.setDoubleIfPresent(nbtTags, SerializationConstants.INJECTION_RATE, value -> rateLimit = value);
        activationRemaining = nbtTags.getDouble("ActivationRate");
        NBTUtils.setDoubleIfPresent(nbtTags, "PartialActivationOutput", value -> partialActivationOutput = value);
        forceDisable = nbtTags.getBoolean(SerializationConstants.DISABLED);
        active = nbtTags.getBoolean(SerializationConstants.ACTIVE);

        NBTUtils.setDoubleIfPresent(nbtTags, "PowerFraction", value -> powerFraction = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "DecayHeatFraction", value -> decayHeatFraction = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "PrevReactivity", value -> lastReactivity = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "ShutdownAge", value -> shutdownAge = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "ShutdownReferenceBurn", value -> shutdownReferenceBurn = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "RodInsertion", value -> rodInsertion = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "TipPulseRemaining", value -> tipPulseRemaining = value);
        NBTUtils.setDoubleIfPresent(nbtTags, "PrevFuelFill", value -> prevFuelFill = value);
        if (nbtTags.contains("Precursors", Tag.TAG_LIST)) {
            ListTag list = nbtTags.getList("Precursors", Tag.TAG_DOUBLE);
            double[] arr = new double[FissionData.PRECURSOR_GROUPS];
            for (int i = 0; i < Math.min(list.size(), arr.length); i++) {
                arr[i] = ((DoubleTag) list.get(i)).getAsDouble();
            }
            precursor = arr;
        }
    }

    @Override
    public void save(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.save(provider, nbtTags);
        if (meltdownCapable()) {
            nbtTags.putDouble(SerializationConstants.REACTOR_DAMAGE, reactorDamage);
            nbtTags.putDouble(SerializationConstants.BURN_TIME, burnRemaining);
            nbtTags.putDouble(SerializationConstants.PARTIAL_WASTE, partialWaste);
        }
        nbtTags.putDouble(SerializationConstants.INJECTION_RATE, resolveRateLimit());
        nbtTags.putDouble("ActivationRate", activationRemaining);
        nbtTags.putDouble("PartialActivationOutput", partialActivationOutput);
        nbtTags.putBoolean(SerializationConstants.DISABLED, forceDisable);
        nbtTags.putBoolean(SerializationConstants.ACTIVE, active);

        nbtTags.putDouble("PowerFraction", powerFraction);
        nbtTags.putDouble("DecayHeatFraction", decayHeatFraction);
        nbtTags.putDouble("PrevReactivity", lastReactivity);
        nbtTags.putDouble("ShutdownAge", shutdownAge);
        nbtTags.putDouble("ShutdownReferenceBurn", shutdownReferenceBurn);
        nbtTags.putDouble("RodInsertion", rodInsertion);
        nbtTags.putDouble("TipPulseRemaining", tipPulseRemaining);
        nbtTags.putDouble("PrevFuelFill", prevFuelFill);
        ListTag list = new ListTag(precursor.length);
        for (double v : precursor) {
            list.add(DoubleTag.valueOf(v));
        }
        nbtTags.put("Precursors", list);
    }
}
