package mc.mod.meknt.mb.msr;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.abc.FissionData;
import mc.mod.meknt.mb.abc.FissionVali.FormedAssembly;
import mc.mod.meknt.reg.MekNTChem;
import mc.mod.meknt.tile.abc.FissionCasing;
import mc.mod.meknt.tile.msr.MSRCasing;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.lib.multiblock.MultiblockCache;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;


public class MSRData extends FissionData<MSRCasing> {

    public static final double ELOSS_TEMP_MIN = 900;
    public static final double ELOSS_TEMP_MAX = 1200;

    private static final double MSR_ACTIVATION_FLUX_COEFFICIENT = 0.5;

    public MSRData(FissionCasing<?> tile) {
        super(tile);
    }

    @Override
    protected double getActualBurnRate() {
        return rateLimit;
    }

    @Override
    protected double getActivationFluxCoefficient() {
        return MSR_ACTIVATION_FLUX_COEFFICIENT;
    }

    @ComputerMethod
    @Override
    protected boolean isMeltdownCapable() {
        return false;
    }

    @Override
    protected double burnEfficiency() {
        double temp = heatCapacitor.getTemperature();
        if (temp < ELOSS_TEMP_MIN) {
            return 1.0;
        } else if (temp >= ELOSS_TEMP_MAX) {
            return 0.0;
        }
        double ratio = (temp - ELOSS_TEMP_MIN) / (ELOSS_TEMP_MAX - ELOSS_TEMP_MIN);
        return Math.pow(1.0 - ratio, Math.E);
    }

    @Override
    protected boolean isFuelChemical(ChemicalStack chemical) {
        return chemical.is(MekNTChem.MSR_FUEL);
    }

    @Override
    protected void syncReactorCache() {
        MultiblockCache<MSRData> cache = MekNT.MSR_MGR.getCache(inventoryID);
        if (cache != null) {
            cache.sync(this);
        }
    }

    @Override
    protected void readReactorSpecificTag(CompoundTag tag, Provider provider) {
        assemblies.clear();
        if (tag.contains(SerializationConstants.ASSEMBLIES, Tag.TAG_LIST)) {
            ListTag list = tag.getList(SerializationConstants.ASSEMBLIES, Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                FormedAssembly assembly = FormedAssembly.read(list.getCompound(i));
                if (assembly != null) {
                    assemblies.add(assembly);
                }
            }
        }
    }

    @Override
    protected void writeReactorSpecificTag(CompoundTag tag, Provider provider) {
        ListTag list = new ListTag(assemblies.size());
        for (FormedAssembly assembly : assemblies) {
            list.add(assembly.write());
        }
        tag.put(SerializationConstants.ASSEMBLIES, list);
    }
}