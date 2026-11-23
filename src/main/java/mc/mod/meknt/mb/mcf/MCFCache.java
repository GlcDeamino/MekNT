package mc.mod.meknt.mb.mcf;

import mc.mod.meknt.mb.abc.FusionCache;
import mekanism.common.lib.multiblock.MultiblockCache;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class MCFCache extends FusionCache<MCFData> {

    public static final String COIL_TEMP = "coilTemp";

    private double coilTemp;

    @Override
    public void merge(MultiblockCache<MCFData> mergeCache, RejectContents rejectContents) {
        super.merge(mergeCache, rejectContents);
        MCFCache other = (MCFCache) mergeCache;
        this.coilTemp = (this.coilTemp * this.formFuelCapacity + other.coilTemp * other.formFuelCapacity) / (this.formFuelCapacity + other.formFuelCapacity);
    }
    
    @Override
    public void apply(HolderLookup.Provider provider, MCFData data) {
        super.apply(provider, data);
        data.coilTemp = this.coilTemp;
    }

    @Override
    public void sync(MCFData data) {
        super.sync(data);
        this.coilTemp = data.coilTemp;
    }

    @Override
    public void load(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.load(provider, nbtTags);
        this.coilTemp = nbtTags.getDouble(COIL_TEMP);
    }

    @Override
    public void save(HolderLookup.Provider provider, CompoundTag nbtTags) {
        super.save(provider, nbtTags);
        nbtTags.putDouble(COIL_TEMP, this.coilTemp);
    }
}
