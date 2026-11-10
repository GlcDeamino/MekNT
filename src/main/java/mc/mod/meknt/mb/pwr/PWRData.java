package mc.mod.meknt.mb.pwr;

import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.abc.FissionData;
import mc.mod.meknt.mb.abc.FissionVali.FormedAssembly;
import mc.mod.meknt.tile.abc.FissionCasing;
import mc.mod.meknt.tile.pwr.PWRCasing;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import mekanism.api.SerializationConstants;
import mekanism.api.radiation.IRadiationManager;
import mekanism.common.lib.radiation.RadiationManager;
import mekanism.common.registries.MekanismAttachmentTypes;


public class PWRData extends FissionData<PWRCasing> {

    private static final double PWR_ACTIVATION_FLUX_COEFFICIENT = 1;
    private static final double EXPLOSION_CHANCE = 1d / 512_000;
    private static final double PWR_VOID_COEFFICIENT = -0.005D;


    public PWRData(FissionCasing<?> tile) {
        super(tile);
    }

    @Override
    protected double getActualBurnRate() {
        return rateLimit;
    }

    @Override
    protected double getActivationFluxCoefficient() {
        return PWR_ACTIVATION_FLUX_COEFFICIENT;
    }

    
    @Override
    protected double getVoidReactivityCoefficient() {
        return PWR_VOID_COEFFICIENT;
    }

    @Override
    protected void syncReactorCache() {
        MultiblockCache<PWRData> cache = MekNT.PWR_MGR.getCache(inventoryID);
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

    @SuppressWarnings("null")
    @Override
    protected void createMeltdown(Level world) {
        float radius = MekanismGeneratorsConfig.generators.fissionMeltdownRadius.get();
        world.getData(MekanismAttachmentTypes.MELTDOWN_DATA)
             .createMeltdown(getMinPos(), getMaxPos(), heatCapacitor.getHeat(), EXPLOSION_CHANCE, radius, inventoryID);
    }

    @Override
    public void meltdownHappened(Level world) {
        if (!isFormed()) {
            return;
        }
        if (RadiationManager.isGlobalRadiationEnabled()) {
            double radiation = getTankRadioactivityAndDump(fuelTank) + getWasteTankRadioactivity(true)
                  + getTankRadioactivityAndDump(coolantTank.getChemicalTank()) + getTankRadioactivityAndDump(heatedCoolantTank)
                  + getTankRadioactivityAndDump(activationInputTank) + getTankRadioactivityAndDump(activationOutputTank);
            radiation *= MekanismGeneratorsConfig.generators.fissionMeltdownRadiationMultiplier.get();
            IRadiationManager.INSTANCE.radiate(world, getBounds().getCenter(), radiation);
        }
        heatedCoolantTank.setEmpty();
        setActive(false);
        reactorDamage = MekanismGeneratorsConfig.generators.fissionPostMeltdownDamage.get();
        burnRemaining = 0;
        partialWaste = 0;
        heatCapacitor.setHeat(heatCapacitor.getHeatCapacity() * getAmbientTemp());
        syncReactorCache();
    }
}