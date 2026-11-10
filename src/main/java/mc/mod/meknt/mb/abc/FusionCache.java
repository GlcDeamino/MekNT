package mc.mod.meknt.mb.abc;

import mekanism.api.SerializationConstants;
import mekanism.common.lib.multiblock.MultiblockCache;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class FusionCache<Data extends FusionData<?>> extends MultiblockCache<Data> {

    private double plasmaTemperature = -1;
    private int injectionRate = -1;
    private boolean burning;

    // ===== [堆型] 缓存的堆型结果；-1 为"尚未同步"哨兵，apply 时据此决定是否复原 =====
    private int    formTier           = -1;
    private double formMaxPlasmaTemp  = -1; // <=0 视为"不设上限"
    private long   formFuelCapacity   = -1; // <=0 时 data.getFuelCapacity() 自行回退 config
    private long   formEnergyCapacity = -1;

    // [堆型] 这些 key 在 SerializationConstants 里没有现成常量。建议在你的 fork 里补常量替换掉字面量；
    //        旧存档读不到这些 key 时 NBT 返回 0，对 4 个量都是安全值（tier=0、上限/容量=0 -> 回退 config、不设上限）。
    private static final String FORM_TIER           = "formTier";
    private static final String FORM_MAX_PLASMA_TEMP = "formMaxPlasmaTemp";
    private static final String FORM_FUEL_CAPACITY  = "formFuelCapacity";
    private static final String FORM_ENERGY_CAPACITY = "formEnergyCapacity";

    private int getInjectionRate() {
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

        // [堆型] 两堆并一：取较大的堆（容量/可维持上限取大，不会丢内容、也不会把已能维持的温度压下去）。
        //        哨兵 -1 天然被任何真实值（tier>=0、容量>0）覆盖，全 -1 时仍保持"未设"。
        formTier           = Math.max(formTier, other.formTier);
        formMaxPlasmaTemp  = Math.max(formMaxPlasmaTemp, other.formMaxPlasmaTemp);
        formFuelCapacity   = Math.max(formFuelCapacity, other.formFuelCapacity);
        formEnergyCapacity = Math.max(formEnergyCapacity, other.formEnergyCapacity);
    }

    @Override
    public void apply(HolderLookup.Provider provider, Data data) {
        // [堆型] 复原堆型必须在灌燃料/能量之前：容量要先生效，随后 super.apply 复制内容才不会按旧容量溢出。
        if (formTier >= 0) {
            data.applyForm(new FusionFormSpec(
                  formTier,
                  formMaxPlasmaTemp,
                  Math.max(formFuelCapacity, 0),    // <0 -> 交给 getFuelCapacity 回退 config
                  Math.max(formEnergyCapacity, 0)));
        }

        super.apply(provider, data);

        if (plasmaTemperature >= 0) {
            // [堆型] 走 setPlasmaTemp 而非裸字段赋值，让"堆型可维持上限"的封顶在重载时也生效。
            data.setPlasmaTemp(plasmaTemperature);
        }
        // injectionRate 在改造版里即 burnRate；NBT key 仍用 INJECTION_RATE 兼容旧存档。
        data.setBurnRate(getInjectionRate());
        data.setBurning(burning);
        data.updateTemperatures();
    }

    @Override
    public void sync(Data data) {
        super.sync(data);
        plasmaTemperature = data.plasmaTemperature;
        injectionRate = data.getBurnRate(); // [改] 改造版 FusionData 用 burnRate 承载注入速率
        burning = data.isBurning();

        // [堆型] 抄回当前堆型。容量取 data 的"有效容量"（堆型给定值，或成型前回退的 config 值），
        //        这样重载后 applyForm 写回的仍是同一组容量。
        formTier           = data.getFormTier();
        formMaxPlasmaTemp  = data.getFormMaxPlasmaTemp();
        formFuelCapacity   = data.getFuelCapacity();
        formEnergyCapacity = data.getEnergyCapacity();
    }

    @Override
    public void load(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.load(provider, nbtTags);
        plasmaTemperature = nbtTags.getDouble(SerializationConstants.PLASMA_TEMP);
        injectionRate = nbtTags.getInt(SerializationConstants.INJECTION_RATE);
        burning = nbtTags.getBoolean(SerializationConstants.BURNING);

        // [堆型] 旧存档没有这些 key：getInt/getLong/getDouble 返回 0，tier=0 会触发 applyForm 但
        //        容量/上限=0 让 getFuelCapacity/getEnergyCapacity 回退 config、setPlasmaTemp 不封顶 —— 即旧行为。
        formTier           = nbtTags.getInt(FORM_TIER);
        formMaxPlasmaTemp  = nbtTags.getDouble(FORM_MAX_PLASMA_TEMP);
        formFuelCapacity   = nbtTags.getLong(FORM_FUEL_CAPACITY);
        formEnergyCapacity = nbtTags.getLong(FORM_ENERGY_CAPACITY);
    }

    @Override
    public void save(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.save(provider, nbtTags);
        nbtTags.putDouble(SerializationConstants.PLASMA_TEMP, plasmaTemperature);
        nbtTags.putInt(SerializationConstants.INJECTION_RATE, getInjectionRate());
        nbtTags.putBoolean(SerializationConstants.BURNING, burning);

        // [堆型] 堆型随多方块缓存一起落盘，重载后由 apply 复原。
        nbtTags.putInt(FORM_TIER, formTier);
        nbtTags.putDouble(FORM_MAX_PLASMA_TEMP, formMaxPlasmaTemp);
        nbtTags.putLong(FORM_FUEL_CAPACITY, formFuelCapacity);
        nbtTags.putLong(FORM_ENERGY_CAPACITY, formEnergyCapacity);
    }
}