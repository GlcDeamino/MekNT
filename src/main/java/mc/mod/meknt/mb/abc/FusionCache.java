package mc.mod.meknt.mb.abc;

import mekanism.api.SerializationConstants;
import mekanism.common.lib.multiblock.MultiblockCache;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class FusionCache<Data extends FusionData<?, ?>> extends MultiblockCache<Data> {

    protected double plasmaTemperature = -1;
    protected int injectionRate = -1;
    protected boolean burning;

    protected double formMaxPlasmaTemp  = -1; // <=0 视为"不设上限"
    protected long   formFuelCapacity   = -1; // <=0 时 data.getFuelCapacity() 自行回退 config
    protected long   formEnergyCapacity = -1;

    protected static final String FORM_MAX_PLASMA_TEMP = "formMaxPlasmaTemp";
    protected static final String FORM_FUEL_CAPACITY  = "formFuelCapacity";
    protected static final String FORM_ENERGY_CAPACITY = "formEnergyCapacity";

    protected int getInjectionRate() {
        if (injectionRate == -1) {
            //If it never got set default to 2
            return 2;
        }
        //Otherwise, return the actual so that it can be manually set down to zero
        return injectionRate;
    }

    @Override
    public void merge(MultiblockCache<Data> mergeCache, RejectContents rejectContents) {
        super.merge(mergeCache, rejectContents);
        FusionCache<Data> other = (FusionCache<Data>) mergeCache;
        plasmaTemperature = Math.max(plasmaTemperature, other.plasmaTemperature);
        injectionRate = Math.max(injectionRate, other.injectionRate);
        burning |= other.burning;

        formMaxPlasmaTemp  = Math.max(formMaxPlasmaTemp, other.formMaxPlasmaTemp);
        formFuelCapacity   = Math.max(formFuelCapacity, other.formFuelCapacity);
    }

    @Override
    public void apply(HolderLookup.Provider provider, Data data) {
        super.apply(provider, data);

        if (plasmaTemperature >= 0) {
            // [堆型] 走 setPlasmaTemp 而非裸字段赋值，让"堆型可维持上限"的封顶在重载时也生效。
            data.setPlasmaTemp(plasmaTemperature);
        }
        // injectionRate 在改造版里即 burnRate；NBT key 仍用 INJECTION_RATE 兼容旧存档。
        data.setBurnRate(getInjectionRate());
        data.updateTemperatures();
    }

    @Override
    public void sync(Data data) {
        super.sync(data);
        plasmaTemperature = data.plasmaTemperature;
        injectionRate = data.getBurnRate();

        // [堆型] 抄回当前堆型。容量取 data 的"有效容量"（堆型给定值，或成型前回退的 config 值），
        //        这样重载后 applyForm 写回的仍是同一组容量。
        formMaxPlasmaTemp  = data.getFormMaxPlasmaTemp();
        formFuelCapacity   = data.getFuelCapacity();
    }

    @Override
    public void load(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.load(provider, nbtTags);
        plasmaTemperature = nbtTags.getDouble(SerializationConstants.PLASMA_TEMP);
        injectionRate = nbtTags.getInt(SerializationConstants.INJECTION_RATE);
        burning = nbtTags.getBoolean(SerializationConstants.BURNING);

        formMaxPlasmaTemp  = nbtTags.getDouble(FORM_MAX_PLASMA_TEMP);
        formFuelCapacity   = nbtTags.getLong(FORM_FUEL_CAPACITY);
    }

    @Override
    public void save(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.save(provider, nbtTags);
        nbtTags.putDouble(SerializationConstants.PLASMA_TEMP, plasmaTemperature);
        nbtTags.putInt(SerializationConstants.INJECTION_RATE, getInjectionRate());
        nbtTags.putBoolean(SerializationConstants.BURNING, burning);

        nbtTags.putDouble(FORM_MAX_PLASMA_TEMP, formMaxPlasmaTemp);
        nbtTags.putLong(FORM_FUEL_CAPACITY, formFuelCapacity);
        nbtTags.putLong(FORM_ENERGY_CAPACITY, formEnergyCapacity);
    }
}