package mc.mod.meknt.tile;

import java.util.function.LongSupplier;
import java.util.function.Predicate;

import mc.mod.meknt.cfg.MekNTCfg;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.MekanismAPITags;
import mekanism.api.RelativeSide;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.datamaps.IMekanismDataMapTypes;
import mekanism.api.datamaps.chemical.attribute.ChemicalRadioactivity;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.config.MekanismConfig;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.NBTUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class RTGTile extends Generator {

    @SuppressWarnings("removal")
    public static final Predicate<ChemicalStack> HAS_RAD = chemical -> {
        if (chemical.isEmpty()) {
            return false;
        }
        try {
            ChemicalRadioactivity radio = chemical.getData(IMekanismDataMapTypes.INSTANCE.chemicalRadioactivity());
            if (radio != null && radio.radioactivity() > 0) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return chemical.hasLegacy(mekanism.api.chemical.attribute.ChemicalAttributes.Radiation.class);
    };

    private static final RelativeSide[] ENERGY_SIDES = { RelativeSide.BACK };

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getEnergyItem", docPlaceholder = "energy item slot")
    EnergyInventorySlot energySlot;
    ChemicalInventorySlot radSlot;
    BasicChemicalTank radTank;

    private long lastProcessTick;
    private int processTicks;

    public RTGTile(BlockPos pos, BlockState state) {
        super(MekNTBlock.RTG, pos, state, () -> (long)(MekNTCfg.COMMON.RTG_GEN_FACTOR.get() * 16000));
        delaySupplier = NO_DELAY;
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSide(facingSupplier);
        builder.addTank(radTank = new RadTank(listener), RelativeSide.FRONT);
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSide(facingSupplier);
        builder.addSlot(energySlot = EnergyInventorySlot.drain(getEnergyContainer(), listener, 143, 35));
        builder.addSlot(radSlot = ChemicalInventorySlot.drain(getRadTank(), listener, 17, 35));
        return builder.build();
    }

    public IChemicalTank getRadTank() {
        return radTank;
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return ENERGY_SIDES;
    }

    @SuppressWarnings("null")
    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.drainContainer();

        setActive(canFunction());
        if (canFunction() && getEnergyContainer().getNeeded() > 0L) {
            getEnergyContainer().insert(getCurrentGeneration(), Action.EXECUTE, AutomationType.INTERNAL);
        }

        if (level.getGameTime() > lastProcessTick) {
            lastProcessTick = level.getGameTime();
            if (MekanismConfig.general.radioactiveWasteBarrelDecayAmount.get() > 0 && !radTank.isEmpty()
                    && !radTank.getStack().is(MekanismAPITags.Chemicals.WASTE_BARREL_DECAY_BLACKLIST)
                    && ++processTicks >= MekanismConfig.general.radioactiveWasteBarrelProcessTicks.get()) {
                processTicks = 0;
                radTank.shrinkStack(MekanismConfig.general.radioactiveWasteBarrelDecayAmount.get(), Action.EXECUTE);
            }
        }
        return sendUpdatePacket;
    }

    @SuppressWarnings("null")
    @NotNull
    @Override
    public CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.put(SerializationConstants.CHEMICAL, radTank.serializeNBT(provider));
        updateTag.putInt(SerializationConstants.PROGRESS, processTicks);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        NBTUtils.setCompoundIfPresent(tag, SerializationConstants.CHEMICAL,
                nbt -> radTank.deserializeNBT(provider, nbt));
        NBTUtils.setIntIfPresent(tag, SerializationConstants.PROGRESS, val -> processTicks = val);
    }

    @Override
    public int getRedstoneLevel() {
        return MekanismUtils.redstoneLevelFromContents(radTank.getStored(), radTank.getCapacity());
    }

    public long getCurrentGeneration() {
        return (long) (MekNTCfg.COMMON.RTG_GEN_FACTOR.get() * getGenerationRate());
    }

    @ComputerMethod
    public long getProductionRate() {
        return getActive() ? getCurrentGeneration() : 0L;
    }

    public double getGenerationRate() {
        try {
            return Math.max(0, radTank.getChemicalInTank(0).getRadioactivity()) / 10;
        } catch (Exception e) {
            return 0;
        }
    }

    public class RadTank extends VariableCapacityChemicalTank {
        protected RadTank(IContentsListener listener) {
            super(new LongSupplier() {
                public long getAsLong() {
                    return 32000;
                }
            }, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrue(),
                    ChemicalAttributeValidator.ALWAYS_ALLOW, listener);
        }
    }

    @Override
    public boolean shouldDumpRadiation() {
        return false;
    }
}