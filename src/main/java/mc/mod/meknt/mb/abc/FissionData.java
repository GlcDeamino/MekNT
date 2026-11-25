package mc.mod.meknt.mb.abc;

import com.mojang.datafixers.util.Either;

import mc.mod.meknt.mb.abc.FissionVali.FormedAssembly;
import mc.mod.meknt.tile.abc.FissionCasing;
import mc.mod.meknt.tile.abc.FissionPort;
import mc.mod.meknt.tile.attr.AttrFissionPortMode.FissionPortMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongSupplier;

import javax.annotation.Nullable;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.chemical.attribute.ChemicalAttributes;
import mekanism.api.datamaps.IMekanismDataMapTypes;
import mekanism.api.datamaps.chemical.attribute.CooledCoolant;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.heat.HeatAPI;
import mekanism.api.math.MathUtils;
import mekanism.api.radiation.IRadiationManager;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.capabilities.heat.VariableHeatCapacitor;
import mekanism.common.capabilities.merged.MergedTank;
import mekanism.common.capabilities.merged.MergedTank.CurrentType;
import mekanism.common.content.boiler.BoilerMultiblockData;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerChemicalTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerHeatCapacitorWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.lib.multiblock.IValveHandler;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.lib.radiation.RadiationManager;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.util.ChemicalUtil;
import mekanism.common.util.HeatUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.NBTUtils;
import mekanism.common.util.UnitDisplayUtils;
import mekanism.common.util.WorldUtils;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

// TODO: 简化并将燃料 IO 配方化，并针对不同堆型差异化
public abstract class FissionData<Casing extends FissionCasing<?>> extends MultiblockData implements IValveHandler {

    private static final double INVERSE_INSULATION_COEFFICIENT = 10000;
    private static final double INVERSE_CONDUCTION_COEFFICIENT = 10;
    protected static final double waterConductivity = 0.5;

    public static final double MIN_DAMAGE_TEMPERATURE = 1200;
    public static final double MAX_DAMAGE_TEMPERATURE = 1800;
    public static final double MAX_DAMAGE = 100;

    protected static final double TICK_SECONDS = 0.05D;
    private static final int DYNAMICS_SUBSTEPS = 10;
    public static final int PRECURSOR_GROUPS = 6;
    private static final double[] BETA_I = { 0.000215D, 0.001424D, 0.001274D, 0.002568D, 0.000748D, 0.000273D };
    private static final double[] LAMBDA_I = { 0.0124D, 0.0305D, 0.111D, 0.301D, 1.14D, 3.01D };
    protected static final double BETA_EFF = 0.006502D;
    protected static final double EFFECTIVE_GEN_TIME = 0.05D;
    public static final double MAX_REACTIVITY = BETA_EFF * 0.9D;
    protected static final double OFF_POWER_THRESHOLD = 2.0E-3D;
    
    private static final double FUEL_RELOAD_JUMP = 0.5D;

    private static final long ACTIVATION_CAPACITY_PER_VOLUME = 10l;

    public final Set<FormedAssembly> assemblies = new LinkedHashSet<>();
    public final Set<FormedAssembly> irradiator = new LinkedHashSet<>();

    @ContainerSync
    public final MergedTank coolantTank;
    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getFuel", "getFuelCapacity", "getFuelNeeded",
                                                                                        "getFuelFilledPercentage"}, docPlaceholder = "fuel tank")
    public final IChemicalTank fuelTank;
    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getHeatedCoolant", "getHeatedCoolantCapacity", "getHeatedCoolantNeeded",
                                                                                        "getHeatedCoolantFilledPercentage"}, docPlaceholder = "heated coolant")
    public final IChemicalTank heatedCoolantTank;
    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getWaste", "getWasteCapacity", "getWasteNeeded",
                                                                                        "getWasteFilledPercentage"}, docPlaceholder = "waste tank")
    public final IChemicalTank wasteTank;

    protected final List<IChemicalTank> inputTanks = new ArrayList<>();
    protected final List<IChemicalTank> outputWasteTanks = new ArrayList<>();
    protected final List<IChemicalTank> outputCoolantTanks = new ArrayList<>();
    protected final List<IChemicalTank> outputActivationTanks = new ArrayList<>();

    @ContainerSync
    @SyntheticComputerMethod(getter = "getNeutronFlux")
    public int neutronFlux = 0;
    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getActivationInput",
                                                                                        "getActivationInputCapacity", "getActivationInputNeeded",
                                                                                        "getActivationInputFilledPercentage"}, docPlaceholder = "activation input")
    public final IChemicalTank activationInputTank;
    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getActivationOutput",
                                                                                        "getActivationOutputCapacity", "getActivationOutputNeeded",
                                                                                        "getActivationOutputFilledPercentage"}, docPlaceholder = "activation output")
    public final IChemicalTank activationOutputTank;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getActivationRate")
    public double lastActivationRate = 0;
    public double activationRemaining = 0;
    protected double partialActivationOutput = 0;
    private long activationCapacity;

    private final List<AdvancedCapabilityOutputTarget<IChemicalHandler, FissionPortMode>> chemicalOutputTargets = new ArrayList<>();

    @ContainerSync(setter = "setAssemblies")
    @SyntheticComputerMethod(getter = "getFuelAssemblies")
    private int fuelAssemblies = 0;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getFuelSurfaceArea")
    public int surfaceArea;

    @ContainerSync
    @SyntheticComputerMethod(getter = "getHeatingRate")
    public long lastBoilRate = 0;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getActualBurnRate", getterDescription = "Actual burn rate as it may be lower if say there is not enough fuel")
    public double lastBurnRate = 0;

    @ContainerSync
    @WrappingComputerMethod(wrapper = ComputerHeatCapacitorWrapper.class, methodNames = "getTemperature", docPlaceholder = "reactor")
    public final VariableHeatCapacitor heatCapacitor;

    protected double biomeAmbientTemp;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getEnvironmentalLoss")
    public double lastEnvironmentLoss = 0;

    private boolean clientBurning;
    @ContainerSync
    public double reactorDamage = 0;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getBurnRate", getterDescription = "Configured burn rate")
    public double rateLimit = MekanismGeneratorsConfig.generators.defaultBurnRate.get();
    public double burnRemaining = 0, partialWaste = 0;
    @ContainerSync
    protected boolean active;
    @ContainerSync
    private boolean forceDisable;

    @ContainerSync
    public double powerFraction = 0;
    @ContainerSync
    public double lastReactivity = 0;
    @ContainerSync
    public double decayHeatFraction = 0;
    public double rodInsertion = 0;
    public double[] precursor = new double[PRECURSOR_GROUPS];
    public double shutdownAge = -1;
    public double shutdownReferenceBurn = 0;
    public double freshFuelPowerBonus = 0;
    public double tipPulseRemaining = 0;
    public double prevFuelFill = 0;

    private int cooledCoolantCapacity;
    private long heatedCoolantCapacity;
    private long fuelCapacity;

    protected AABB hotZone;

    public float prevCoolantScale;
    private float prevFuelScale;
    public float prevHeatedCoolantScale;
    private float prevWasteScale;

    @SuppressWarnings("null")
    protected FissionData(FissionCasing<?> tile) {
        super(tile);
        biomeAmbientTemp = HeatAPI.getAmbientTemp(tile.getLevel(), tile.getBlockPos());
        LongSupplier fuelCapacitySupplier = () -> fuelCapacity;
        coolantTank = MergedTank.create(
              VariableCapacityFluidTank.input(this, () -> cooledCoolantCapacity, fluid -> fluid.is(FluidTags.WATER), this),
              VariableCapacityChemicalTank.input(this, () -> cooledCoolantCapacity, BoilerMultiblockData.IS_COOLED_COOLANT, this)
        );
        fluidTanks.add(coolantTank.getFluidTank());
        fuelTank = VariableCapacityChemicalTank.input(this, fuelCapacitySupplier, this::isFuelChemical,
              ChemicalAttributeValidator.ALWAYS_ALLOW, createSaveAndComparator());
        heatedCoolantTank = VariableCapacityChemicalTank.output(this, () -> heatedCoolantCapacity,
              chemical -> chemical.is(MekanismChemicals.STEAM) || BoilerMultiblockData.IS_HEATED_COOLANT.test(chemical), this);
        wasteTank = VariableCapacityChemicalTank.output(this, fuelCapacitySupplier, chemical -> chemical.is(MekanismChemicals.NUCLEAR_WASTE),
              ChemicalAttributeValidator.ALWAYS_ALLOW, this);
        inputTanks.add(fuelTank);
        inputTanks.add(coolantTank.getChemicalTank());
        outputWasteTanks.add(wasteTank);
        outputCoolantTanks.add(heatedCoolantTank);
        Collections.addAll(chemicalTanks, fuelTank, heatedCoolantTank, wasteTank, coolantTank.getChemicalTank());
        heatCapacitor = VariableHeatCapacitor.create(MekanismGeneratorsConfig.generators.fissionCasingHeatCapacity.get(),
              () -> INVERSE_CONDUCTION_COEFFICIENT, () -> INVERSE_INSULATION_COEFFICIENT, () -> biomeAmbientTemp, this);
        heatCapacitors.add(heatCapacitor);

        activationInputTank = VariableCapacityChemicalTank.input(this, () -> activationCapacity,
              chemical -> {
                  var recipes = tile.getLevel().getRecipeManager().getAllRecipesFor(MekanismRecipeType.ACTIVATING.get());
                  for (var r : recipes) {
                      if (r.value().getInput().testType(chemical)) {
                          return true;
                      }
                  }
                  return false;
              }, ChemicalAttributeValidator.ALWAYS_ALLOW, this);
        activationOutputTank = VariableCapacityChemicalTank.output(this, () -> activationCapacity,
              chemical -> true, ChemicalAttributeValidator.ALWAYS_ALLOW, this);
        outputActivationTanks.add(activationOutputTank);
        Collections.addAll(chemicalTanks, activationInputTank, activationOutputTank);
    }

    protected abstract double getActualBurnRate();

    protected abstract double getActivationFluxCoefficient();

    protected void emitSubproducts(Level world) {
        if (chemicalOutputTargets.isEmpty()) {
            return;
        }
        if (!heatedCoolantTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets, FissionPortMode.OUTPUT_COOLANT), heatedCoolantTank);
        }
        if (!wasteTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets, FissionPortMode.OUTPUT_WASTE), wasteTank);
        }
        if (!activationOutputTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets, FissionPortMode.OUTPUT_ACTIVATION), activationOutputTank);
        }
    }

    public List<IChemicalTank> getChemicalTanks(FissionPortMode mode) {
        return switch (mode) {
            case INPUT -> inputTanks;
            case OUTPUT_WASTE -> outputWasteTanks;
            case OUTPUT_COOLANT -> outputCoolantTanks;
            case OUTPUT_ACTIVATION -> outputActivationTanks;
        };
    }

    protected void updateEjectors(Level world) {
        chemicalOutputTargets.clear();
        for (ValveData valve : valves) {
            FissionPort<?> tile = WorldUtils.getTileEntity(FissionPort.class, world, valve.location);
            if (tile != null) {
                tile.addChemicalTargetCapability(chemicalOutputTargets, valve.side);
            }
        }
    }

    protected abstract void syncReactorCache();

    protected abstract void readReactorSpecificTag(CompoundTag tag, Provider provider);

    protected abstract void writeReactorSpecificTag(CompoundTag tag, Provider provider);

    protected boolean isMeltdownCapable() {
        return true;
    }

    protected void createMeltdown(Level world) {
    }

    public void meltdownHappened(Level world) {
    }

    protected double burnEfficiency() {
        return 1.0;
    }

    protected boolean isFuelChemical(ChemicalStack chemical) {
        return chemical.is(MekanismChemicals.FISSILE_FUEL);
    }

    protected void tickReactorSubsystem(Level world) {
    }

    protected void updateVolumeDerivedCapacity(int volume) {
    }

    @SuppressWarnings("null")
    @Override
    public void onCreated(Level world) {
        super.onCreated(world);
        biomeAmbientTemp = calculateAverageAmbientTemperature(world);
        heatCapacitor.setHeatCapacity(MekanismGeneratorsConfig.generators.fissionCasingHeatCapacity.get() * locations.size(), true);
        hotZone = AABB.encapsulatingFullBlocks(getMinPos().offset(1, 1, 1), getMaxPos().offset(-1, -1, -1));
    }

    @Override
    public boolean tick(Level world) {
        boolean needsPacket = super.tick(world);
        tickPowerDynamics(world);
        if (isFissioning()) {
            burnFuel(world);
        } else {
            lastBurnRate = 0;
        }
        injectDecayHeat();
        if (isBurning() != clientBurning) {
            needsPacket = true;
            clientBurning = isBurning();
        }
        handleCoolant();
        emitSubproducts(world);
        handleNeutronActivation(world);
        tickReactorSubsystem(world);
        lastEnvironmentLoss = simulateEnvironment();
        updateHeatCapacitors(null);
        if (isMeltdownCapable()) {
            handleDamage(world);
        }
        radiateEntities(world);
        needsPacket |= updateScales();
        return needsPacket;
    }

    protected boolean updateScales() {
        boolean needsPacket = false;
        float coolantScale;
        if (coolantTank.getCurrentType() == CurrentType.CHEMICAL) {
            coolantScale = MekanismUtils.getScale(prevCoolantScale, coolantTank.getChemicalTank());
        } else {
            coolantScale = MekanismUtils.getScale(prevCoolantScale, coolantTank.getFluidTank());
        }
        float fuelScale = MekanismUtils.getScale(prevFuelScale, fuelTank);
        float steamScale = MekanismUtils.getScale(prevHeatedCoolantScale, heatedCoolantTank);
        float wasteScale = MekanismUtils.getScale(prevWasteScale, wasteTank);
        if (MekanismUtils.scaleChanged(coolantScale, prevCoolantScale) || MekanismUtils.scaleChanged(fuelScale, prevFuelScale) ||
            MekanismUtils.scaleChanged(steamScale, prevHeatedCoolantScale) || MekanismUtils.scaleChanged(wasteScale, prevWasteScale)) {
            needsPacket = true;
            prevCoolantScale = coolantScale;
            prevFuelScale = fuelScale;
            prevHeatedCoolantScale = steamScale;
            prevWasteScale = wasteScale;
        }
        return needsPacket;
    }

    @Override
    public double simulateEnvironment() {
        double invConduction = HeatAPI.AIR_INVERSE_COEFFICIENT + (INVERSE_INSULATION_COEFFICIENT + INVERSE_CONDUCTION_COEFFICIENT);
        double tempToTransfer = (heatCapacitor.getTemperature() - biomeAmbientTemp) / invConduction;
        heatCapacitor.handleHeat(-tempToTransfer * heatCapacitor.getHeatCapacity());
        return Math.max(tempToTransfer, 0);
    }

    @Override
    public void readUpdateTag(CompoundTag tag, Provider provider) {
        super.readUpdateTag(tag, provider);
        NBTUtils.setFloatIfPresent(tag, SerializationConstants.SCALE, scale -> prevCoolantScale = scale);
        NBTUtils.setFloatIfPresent(tag, SerializationConstants.SCALE_ALT, scale -> prevFuelScale = scale);
        NBTUtils.setFloatIfPresent(tag, SerializationConstants.SCALE_ALT_2, scale -> prevHeatedCoolantScale = scale);
        NBTUtils.setFloatIfPresent(tag, SerializationConstants.SCALE_ALT_3, scale -> prevWasteScale = scale);
        NBTUtils.setIntIfPresent(tag, SerializationConstants.VOLUME, this::setVolume);
        NBTUtils.setFluidStackIfPresent(provider, tag, SerializationConstants.FLUID, coolantTank.getFluidTank()::setStack);
        NBTUtils.setChemicalStackIfPresent(provider, tag, SerializationConstants.CHEMICAL, fuelTank::setStack);
        NBTUtils.setChemicalStackIfPresent(provider, tag, SerializationConstants.CHEMICAL_STORED_ALT, heatedCoolantTank::setStack);
        NBTUtils.setChemicalStackIfPresent(provider, tag, SerializationConstants.CHEMICAL_STORED_ALT_2, wasteTank::setStack);
        NBTUtils.setIntIfPresent(tag, "NeutronFlux", flux -> this.neutronFlux = flux);
        NBTUtils.setChemicalStackIfPresent(provider, tag, "ActivationInput", activationInputTank::setStack);
        NBTUtils.setChemicalStackIfPresent(provider, tag, "ActivationOutput", activationOutputTank::setStack);
        readValves(tag);
        readReactorSpecificTag(tag, provider);
        readDynamicsTag(tag);
    }

    @SuppressWarnings("null")
    @Override
    public void writeUpdateTag(CompoundTag tag, Provider provider) {
        super.writeUpdateTag(tag, provider);
        tag.putFloat(SerializationConstants.SCALE, prevCoolantScale);
        tag.putFloat(SerializationConstants.SCALE_ALT, prevFuelScale);
        tag.putFloat(SerializationConstants.SCALE_ALT_2, prevHeatedCoolantScale);
        tag.putFloat(SerializationConstants.SCALE_ALT_3, prevWasteScale);
        tag.putInt(SerializationConstants.VOLUME, getVolume());
        tag.putInt("NeutronFlux", neutronFlux);
        tag.put(SerializationConstants.FLUID, coolantTank.getFluidTank().getFluid().saveOptional(provider));
        tag.put(SerializationConstants.CHEMICAL, fuelTank.getStack().saveOptional(provider));
        tag.put(SerializationConstants.CHEMICAL_STORED_ALT, heatedCoolantTank.getStack().saveOptional(provider));
        tag.put(SerializationConstants.CHEMICAL_STORED_ALT_2, wasteTank.getStack().saveOptional(provider));
        tag.put("ActivationInput", activationInputTank.getStack().saveOptional(provider));
        tag.put("ActivationOutput", activationOutputTank.getStack().saveOptional(provider));
        writeValves(tag);
        writeReactorSpecificTag(tag, provider);
        writeDynamicsTag(tag);
    }

    private void handleDamage(Level world) {
        double lastDamage = reactorDamage;
        double temp = heatCapacitor.getTemperature();
        if (temp > MIN_DAMAGE_TEMPERATURE) {
            double damageRate = Math.min(temp, MAX_DAMAGE_TEMPERATURE) / (MIN_DAMAGE_TEMPERATURE * 10);
            reactorDamage += damageRate;
        } else {
            double repairRate = (MIN_DAMAGE_TEMPERATURE - temp) / (MIN_DAMAGE_TEMPERATURE * 100);
            reactorDamage = Math.max(0, reactorDamage - repairRate);
        }
        if (temp > MAX_DAMAGE_TEMPERATURE) 
        if (MekanismGeneratorsConfig.generators.fissionMeltdownsEnabled.get()) {
            createMeltdown(world);
        } else {
            setForceDisable(true);
        }
        if (reactorDamage >= MAX_DAMAGE && temp >= MIN_DAMAGE_TEMPERATURE) {
            if (isForceDisabled() && MekanismGeneratorsConfig.generators.fissionMeltdownsEnabled.get()) {
                setForceDisable(false);
                createMeltdown(world);
            } else if (world.random.nextDouble() < (reactorDamage / MAX_DAMAGE) * MekanismGeneratorsConfig.generators.fissionMeltdownChance.get()) {
                if (MekanismGeneratorsConfig.generators.fissionMeltdownsEnabled.get()) {
                    createMeltdown(world);
                } else {
                    setForceDisable(true);
                }
            }
        } else if (reactorDamage < MAX_DAMAGE && temp < MIN_DAMAGE_TEMPERATURE) {
            setForceDisable(false);
        }
        if (reactorDamage != lastDamage) {
            markDirty();
        }
    }

    protected double getWasteTankRadioactivity(boolean dump) {
        ChemicalStack stored = wasteTank.getStack();
        double wasteRadioactivity;
        if (stored.isEmpty()) {
            wasteRadioactivity = MekanismChemicals.NUCLEAR_WASTE.get().getRadioactivity();
        } else {
            wasteRadioactivity = stored.getChemical().getRadioactivity();
        }
        if (wasteRadioactivity == 0) {
            return 0;
        } else if (dump) {
            wasteTank.setEmpty();
        }
        return wasteRadioactivity * (stored.getAmount() + partialWaste);
    }

    protected double getTankRadioactivityAndDump(IChemicalTank tank) {
        if (!tank.isEmpty()) {
            ChemicalStack stored = tank.getStack();
            double radioactivity = stored.getRadioactivity();
            if (radioactivity > 0) {
                tank.setEmpty();
                return radioactivity;
            }
        }
        return 0;
    }

    protected void handleCoolant() {
        double heat = getBoilEfficiency() * (heatCapacitor.getHeat() - HeatUtils.BASE_BOIL_TEMP * heatCapacitor.getHeatCapacity()) / 5;
        switch (coolantTank.getCurrentType()) {
            case EMPTY -> lastBoilRate = 0;
            case FLUID -> {
                IExtendedFluidTank fluidCoolantTank = coolantTank.getFluidTank();
                double caseCoolantHeat = heat * waterConductivity;
                lastBoilRate = clampCoolantHeated(HeatUtils.getSteamEnergyEfficiency() * caseCoolantHeat / HeatUtils.getWaterThermalEnthalpy(),
                      fluidCoolantTank.getFluidAmount());
                if (lastBoilRate > 0) {
                    MekanismUtils.logMismatchedStackSize(fluidCoolantTank.shrinkStack((int) lastBoilRate, Action.EXECUTE), lastBoilRate);
                    heatedCoolantTank.insert(MekanismChemicals.STEAM.asStack(lastBoilRate), Action.EXECUTE, AutomationType.INTERNAL);
                    caseCoolantHeat = lastBoilRate * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();
                    heatCapacitor.handleHeat(-caseCoolantHeat);
                } else {
                    lastBoilRate = 0;
                }
            }
            case CHEMICAL -> {
                IChemicalTank chemicalCoolantTank = coolantTank.getChemicalTank();
                CooledCoolant coolantType = getCooledCoolant(chemicalCoolantTank.getStack());
                if (coolantType != null) {
                    double caseCoolantHeat = heat * coolantType.conductivity();
                    lastBoilRate = clampCoolantHeated(caseCoolantHeat / coolantType.thermalEnthalpy(), chemicalCoolantTank.getStored());
                    if (lastBoilRate > 0) {
                        MekanismUtils.logMismatchedStackSize(chemicalCoolantTank.shrinkStack(lastBoilRate, Action.EXECUTE), lastBoilRate);
                        heatedCoolantTank.insert(coolantType.heat(lastBoilRate), Action.EXECUTE, AutomationType.INTERNAL);
                        caseCoolantHeat = lastBoilRate * coolantType.thermalEnthalpy();
                        heatCapacitor.handleHeat(-caseCoolantHeat);
                    }
                } else {
                    lastBoilRate = 0;
                }
            }
        }
    }

    @Nullable
    @SuppressWarnings("removal")
    protected CooledCoolant getCooledCoolant(ChemicalStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        CooledCoolant coolant = stack.getData(IMekanismDataMapTypes.INSTANCE.cooledChemicalCoolant());
        if (coolant == null) {
            ChemicalAttributes.CooledCoolant legacyCoolant = stack.getLegacy(ChemicalAttributes.CooledCoolant.class);
            if (legacyCoolant != null) {
                return legacyCoolant.asModern();
            }
        }
        return coolant;
    }

    protected long clampCoolantHeated(double heated, long stored) {
        return net.minecraft.util.Mth.clamp(MathUtils.clampToLong(heated), 0, stored);
    }

    protected void burnFuel(Level world) {
        double lastPartialWaste = partialWaste;
        double lastBurnRemaining = burnRemaining;
        double storedFuel = fuelTank.getStored() + burnRemaining;
        double powerScale = getFissionPowerScale();
        if (powerScale <= OFF_POWER_THRESHOLD) {
            lastBurnRate = 0;
            return;
        }
        double requested = Math.min(getActualBurnRate(),
              getFuelAssemblies() * MekanismGeneratorsConfig.generators.burnPerAssembly.get()) * burnEfficiency();
        double toBurn = requested * powerScale;
        if (toBurn > storedFuel) {
            powerFraction *= Math.max(0, storedFuel / toBurn);
            toBurn = storedFuel;
        }
        if (toBurn <= 0) {
            return;
        }
        storedFuel -= toBurn;
        fuelTank.setStackSize((long) storedFuel, Action.EXECUTE);
        burnRemaining = storedFuel % 1;
        heatCapacitor.handleHeat(toBurn * MekanismGeneratorsConfig.generators.energyPerFissionFuel.get());
        partialWaste += toBurn;
        long newWaste = net.minecraft.util.Mth.lfloor(partialWaste);
        if (newWaste > 0) {
            partialWaste %= 1;
            long leftoverWaste = Math.max(0, newWaste - wasteTank.getNeeded());
            ChemicalStack wasteToAdd = MekanismChemicals.NUCLEAR_WASTE.asStack(newWaste);
            wasteTank.insert(wasteToAdd, Action.EXECUTE, AutomationType.INTERNAL);
            if (leftoverWaste > 0 && RadiationManager.isGlobalRadiationEnabled()) {
                double wasteRadioactivity = wasteToAdd.getChemical().getRadioactivity();
                if (wasteRadioactivity > 0) {
                    IRadiationManager.INSTANCE.radiate(world, getBounds().getCenter(), leftoverWaste * wasteRadioactivity);
                }
            }
        }
        lastBurnRate = toBurn;
        if (lastPartialWaste != partialWaste || lastBurnRemaining != burnRemaining) {
            markDirty();
        }
    }

    @SuppressWarnings("null")
    protected void handleNeutronActivation(Level world) {
        if (neutronFlux <= 0 || world.isClientSide) {
            lastActivationRate = 0;
            return;
        }
        ChemicalStack input = activationInputTank.getStack();
        if (input.isEmpty()) {
            lastActivationRate = 0;
            return;
        }
        if (!isFissioning()) {
            lastActivationRate = 0;
            return;
        }
        var recipeHolder = world.getRecipeManager().getRecipeFor(
                MekanismRecipeType.ACTIVATING.getRecipeType(),
                new SingleChemicalRecipeInput(input), world);
        if (recipeHolder.isEmpty()) {
            lastActivationRate = 0;
            return;
        }
        ChemicalToChemicalRecipe recipe = recipeHolder.get().value();
        long inPerOp = recipe.getInput().amount();
        ChemicalStack output = recipe.getOutputDefinition().get(0);
        if (inPerOp <= 0 || output.isEmpty()) {
            lastActivationRate = 0;
            return;
        }
        double outPerOp = output.getAmount();

        activationRemaining += neutronFlux * getActivationFluxCoefficient() * lastBurnRate;
        activationRemaining = Math.min(activationRemaining, activationCapacity);

        double opsByBudget = activationRemaining / inPerOp;
        double opsByInput = input.getAmount() / inPerOp;
        double needed = activationOutputTank.getNeeded();
        double opsBySpace = outPerOp <= 0 ? Long.MAX_VALUE : needed / outPerOp;
        double ops = Math.min(Math.min(opsByBudget, opsByInput), opsBySpace);
        if (ops <= 0) {
            lastActivationRate = 0;
            return;
        }

        double inUsed = ops * inPerOp;
        double rawOutMade = ops * outPerOp;

        activationRemaining -= inUsed;

        double totalOut = rawOutMade + partialActivationOutput;
        long outMadeLong = Mth.floor(totalOut);
        partialActivationOutput = totalOut - outMadeLong;

        long inUsedLong = Mth.floor(inUsed);
        MekanismUtils.logMismatchedStackSize(
                activationInputTank.shrinkStack(inUsedLong, Action.EXECUTE),
                inUsedLong
        );
        if (outMadeLong > 0) {
            activationOutputTank.insert(
                    output.copyWithAmount(outMadeLong),
                    Action.EXECUTE,
                    AutomationType.INTERNAL
            );
        }

        lastActivationRate = inUsed;
        markDirty();
    }

    protected void radiateEntities(Level world) {
        if (RadiationManager.isGlobalRadiationEnabled() && isBurning() && world.getRandom().nextInt() % SharedConstants.TICKS_PER_SECOND == 0) {
            double wasteRadiation = getWasteTankRadioactivity(false) / 3_600F;
            double magnitude = lastBurnRate + wasteRadiation;
            if (magnitude <= IRadiationManager.INSTANCE.baselineRadiation()) {
                return;
            }
            @SuppressWarnings("null")
            List<LivingEntity> entitiesToRadiate = getLevel().getEntitiesOfClass(LivingEntity.class, hotZone);
            if (!entitiesToRadiate.isEmpty()) {
                IRadiationManager radiationManager = IRadiationManager.INSTANCE;
                for (LivingEntity entity : entitiesToRadiate) {
                    radiationManager.radiate(entity, magnitude);
                }
            }
        }
    }

    public void setForceDisable(boolean forceDisable) {
        if (this.forceDisable != forceDisable) {
            this.forceDisable = forceDisable;
            markDirty();
            if (this.forceDisable) {
                hardTrip();
            }
        }
    }

    @ComputerMethod
    public boolean isForceDisabled() {
        return forceDisable;
    }

    @ComputerMethod(nameOverride = "getStatus", methodDescription = "true -> active, false -> off")
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        if (this.active != active && (!active || !isForceDisabled())) {
            this.active = active;
            if (active) {
                shutdownAge = -1;
                decayHeatFraction = 0;
                rodInsertion = 0;
            } else {
                beginCoastDown();
            }
            markDirty();
        }
    }

    protected void beginCoastDown() {
        shutdownAge = 0;
        shutdownReferenceBurn = lastBurnRate;
        rodInsertion = 0;
        seedPrecursors(powerFraction);
        if (getScramTipReactivity() > 0 && getScramTipDuration() > 0) {
            tipPulseRemaining = getScramTipDuration();
        }
    }

    public void hardTrip() {
        if (isActive()) {
            setActive(false);
        }
        powerFraction = 0;
        lastReactivity = 0;
        rodInsertion = 1;
        tipPulseRemaining = 0;
        freshFuelPowerBonus = 0;
        seedPrecursors(0);
        lastBurnRate = 0;
        markDirty();
    }

    public boolean isBurning() {
        return lastBurnRate > 0;
    }

    @ComputerMethod
    public double getBoilEfficiency() {
        if (fuelAssemblies == 0) {
            return 0;
        }
        double avgSurfaceArea = surfaceArea / (double) fuelAssemblies;
        return Math.min(1, avgSurfaceArea / MekanismGeneratorsConfig.generators.fissionSurfaceAreaTarget.get());
    }

    @ComputerMethod
    public long getMaxBurnRate() {
        return fuelAssemblies * MekanismGeneratorsConfig.generators.burnPerAssembly.get();
    }

    @ComputerMethod
    public long getDamagePercent() {
        return Math.round((reactorDamage / MAX_DAMAGE) * 100);
    }

    public void setAssemblies(int assemblies) {
        if (this.fuelAssemblies != assemblies) {
            this.fuelAssemblies = assemblies;
            this.fuelCapacity = assemblies * MekanismGeneratorsConfig.generators.maxFuelPerAssembly.get();
        }
    }

    protected int getFuelAssemblies() {
        return fuelAssemblies;
    }

    @Override
    public void setVolume(int volume) {
        if (getVolume() != volume) {
            super.setVolume(volume);
            cooledCoolantCapacity = volume * MekanismGeneratorsConfig.generators.fissionCooledCoolantPerTank.get();
            heatedCoolantCapacity = volume * MekanismGeneratorsConfig.generators.fissionHeatedCoolantPerTank.get();
            activationCapacity = volume * ACTIVATION_CAPACITY_PER_VOLUME;
            updateVolumeDerivedCapacity(volume);
        }
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        return MekanismUtils.redstoneLevelFromContents(fuelTank.getStored(), fuelTank.getCapacity());
    }

    public void setRateLimit(double rate) {
        rate = net.minecraft.util.Mth.clamp(rate, 0, getMaxBurnRate());
        if (rateLimit != rate) {
            rateLimit = rate;
            markDirty();
        }
    }

    @ComputerMethod(methodDescription = "Must be disabled, and if meltdowns are disabled must not have been force disabled")
    void activate() throws ComputerException {
        if (isActive()) {
            throw new ComputerException("Reactor is already active.");
        } else if (isForceDisabled()) {
            throw new ComputerException("Reactor must reach safe damage and temperature levels before it can be reactivated.");
        }
        setActive(true);
    }

    @ComputerMethod(methodDescription = "Must be enabled")
    void scram() throws ComputerException {
        if (!isActive()) {
            throw new ComputerException("Scram requires the reactor to be active.");
        }
        setActive(false);
    }

    @ComputerMethod
    void setBurnRate(double rate) throws ComputerException {
        rate = UnitDisplayUtils.roundDecimals(rate);
        long max = getMaxBurnRate();
        if (rate < 0 || rate > max) {
            throw new ComputerException("Burn Rate '%.2f' is out of range must be between 0 and %d. (Inclusive)", rate, max);
        }
        setRateLimit(rate);
    }

    @ComputerMethod
    Either<ChemicalStack, FluidStack> getCoolant() {
        if (coolantTank.getCurrentType() == CurrentType.CHEMICAL) {
            return Either.left(coolantTank.getChemicalTank().getStack());
        }
        return Either.right(coolantTank.getFluidTank().getFluid());
    }

    @ComputerMethod
    long getCoolantCapacity() {
        if (coolantTank.getCurrentType() == CurrentType.CHEMICAL) {
            return coolantTank.getChemicalTank().getCapacity();
        }
        return coolantTank.getFluidTank().getCapacity();
    }

    @ComputerMethod
    long getCoolantNeeded() {
        if (coolantTank.getCurrentType() == CurrentType.CHEMICAL) {
            return coolantTank.getChemicalTank().getNeeded();
        }
        return coolantTank.getFluidTank().getNeeded();
    }

    @ComputerMethod
    double getCoolantFilledPercentage() {
        if (coolantTank.getCurrentType() == CurrentType.CHEMICAL) {
            IChemicalTank chemicalCoolantTank = coolantTank.getChemicalTank();
            return chemicalCoolantTank.getStored() / (double) chemicalCoolantTank.getCapacity();
        }
        IExtendedFluidTank fluidCoolantTank = coolantTank.getFluidTank();
        return fluidCoolantTank.getFluidAmount() / (double) fluidCoolantTank.getCapacity();
    }

    @ComputerMethod
    double getHeatCapacity() {
        return heatCapacitor.getHeatCapacity();
    }
    
    protected double getAmbientTemp() {
        return biomeAmbientTemp;
    }

    protected double getShutdownReactivity() {
        return -0.02D;
    }

    protected double getPowerRampUpSeconds() {
        return 40D;
    }

    protected double getPowerRampDownSeconds() {
        return 15D;
    }

    protected double getShutdownInsertSeconds() {
        return 4D;
    }

    protected double getVoidReactivityCoefficient() {
        return 0;
    }

    protected double getDopplerReactivityCoefficient() {
        return -0.003D;
    }

    protected double getScramTipReactivity() {
        return 0;
    }

    protected double getScramTipDuration() {
        return 3D;
    }

    protected double getFreshFuelPowerBonus() {
        return 0.45D;
    }

    protected double getFreshFuelBurnoffSeconds() {
        return 420D;
    }

    protected double getDecayHeatScale() {
        return 1;
    }

    public boolean isFissioning() {
        return powerFraction > OFF_POWER_THRESHOLD;
    }

    protected double getFissionPowerScale() {
        return powerFraction;
    }

    protected double getPowerDemand() {
        long maxBurn = getMaxBurnRate();
        if (maxBurn <= 0) {
            return 0;
        }
        return net.minecraft.util.Mth.clamp(rateLimit / (double) maxBurn, 0, 1);
    }

    @ComputerMethod
    public double getPowerFraction() {
        return powerFraction;
    }

    @ComputerMethod
    public double getDecayHeatPercent() {
        return Math.round(decayHeatFraction * 10000) / 100D;
    }

    @ComputerMethod
    public double getReactivity() {
        return lastReactivity;
    }

    @ComputerMethod
    public String getPhase() {
        if (isActive()) {
            return "RUN";
        } else if (isFissioning()) {
            return "COAST_DOWN";
        }
        return "OFF";
    }

    public void onFuelReloaded() {
        freshFuelPowerBonus = Math.max(freshFuelPowerBonus, getFreshFuelPowerBonus());
    }

    protected void seedPrecursors(double power) {
        double p = Math.max(power, 1.0E-6);
        for (int i = 0; i < PRECURSOR_GROUPS; i++) {
            precursor[i] = BETA_I[i] * p / (LAMBDA_I[i] * EFFECTIVE_GEN_TIME);
        }
    }

    protected void updateFuelCycle() {
        long cap = fuelTank.getCapacity();
        double fill = cap > 0 ? fuelTank.getStored() / (double) cap : 0;
        if (fill - prevFuelFill > FUEL_RELOAD_JUMP) {
            onFuelReloaded();
        } else if (prevFuelFill - fill > FUEL_RELOAD_JUMP) {
            freshFuelPowerBonus = 0;
        }
        prevFuelFill = fill;
        if (freshFuelPowerBonus > 0) {
            freshFuelPowerBonus *= Math.exp(-TICK_SECONDS / getFreshFuelBurnoffSeconds());
            if (freshFuelPowerBonus < 1.0E-4) {
                freshFuelPowerBonus = 0;
            }
        }
        if (tipPulseRemaining > 0) {
            tipPulseRemaining = Math.max(0, tipPulseRemaining - TICK_SECONDS);
        }
    }

    protected double getVoidFraction() {
        double span = MIN_DAMAGE_TEMPERATURE - HeatUtils.BASE_BOIL_TEMP;
        if (span <= 0) {
            return 0;
        }
        return net.minecraft.util.Mth.clamp((heatCapacitor.getTemperature() - HeatUtils.BASE_BOIL_TEMP) / span, 0, 1);
    }

    protected double getRelativeTempError() {
        double nom = HeatUtils.BASE_BOIL_TEMP * 2;
        return (heatCapacitor.getTemperature() - nom) / nom;
    }

    protected double coastReactivity() {
        double rho = getShutdownReactivity() * rodInsertion + getVoidReactivityCoefficient() * getVoidFraction()
              + getDopplerReactivityCoefficient() * getRelativeTempError();
        if (tipPulseRemaining > 0 && getScramTipDuration() > 0) {
            double phase = net.minecraft.util.Mth.clamp(1 - tipPulseRemaining / getScramTipDuration(), 0, 1);
            rho += getScramTipReactivity() * Math.sin(Math.PI * phase);
        }
        return net.minecraft.util.Mth.clamp(rho, -1, MAX_REACTIVITY);
    }

    protected void tickPowerDynamics(Level world) {
        updateFuelCycle();
        double dt = TICK_SECONDS / DYNAMICS_SUBSTEPS;
        if (isActive()) {
            double demand = Math.min(getPowerDemand() + freshFuelPowerBonus, 1.6D);
            double tau = demand > powerFraction ? getPowerRampUpSeconds() : getPowerRampDownSeconds();
            for (int s = 0; s < DYNAMICS_SUBSTEPS; s++) {
                powerFraction += (demand - powerFraction) / tau * dt;
            }
            if (powerFraction < 0) {
                powerFraction = 0;
            }
            rodInsertion = 0;
            lastReactivity = 0;
            shutdownAge = -1;
            decayHeatFraction = 0;
            shutdownReferenceBurn = Math.max(shutdownReferenceBurn, lastBurnRate);
        } else {
            double insert = getShutdownInsertSeconds() > 0 ? getShutdownInsertSeconds() : 1;
            for (int s = 0; s < DYNAMICS_SUBSTEPS; s++) {
                rodInsertion = Math.min(1, rodInsertion + dt / insert);
                lastReactivity = coastReactivity();
                double delayed = 0;
                for (int i = 0; i < PRECURSOR_GROUPS; i++) {
                    delayed += LAMBDA_I[i] * precursor[i];
                }
                for (int i = 0; i < PRECURSOR_GROUPS; i++) {
                    precursor[i] += (BETA_I[i] / EFFECTIVE_GEN_TIME * powerFraction - LAMBDA_I[i] * precursor[i]) * dt;
                    if (precursor[i] < 0) {
                        precursor[i] = 0;
                    }
                }
                powerFraction += ((lastReactivity - BETA_EFF) / EFFECTIVE_GEN_TIME * powerFraction + delayed) * dt;
                if (powerFraction < 0) {
                    powerFraction = 0;
                }
            }
            if (powerFraction < OFF_POWER_THRESHOLD) {
                powerFraction = 0;
            }
            if (shutdownAge < 0) {
                shutdownAge = 0;
                shutdownReferenceBurn = lastBurnRate;
                seedPrecursors(powerFraction);
            } else {
                shutdownAge += TICK_SECONDS;
            }
            decayHeatFraction = decayHeatAfterSeconds(shutdownAge) * getDecayHeatScale();
        }
        if (powerFraction > 8) {
            powerFraction = 8;
        }
    }

    protected static double decayHeatAfterSeconds(double t) {
        if (t <= 0.5D) {
            return 0;
        }
        double capped = Math.min(t, 3.0E5D);
        return Math.max(0.066D * (Math.pow(capped, -0.2D) - Math.pow(capped, -0.7D)), 1.0E-4D);
    }

    protected void injectDecayHeat() {
        if (decayHeatFraction <= 0 || shutdownReferenceBurn <= 0) {
            return;
        }
        double heat = decayHeatFraction * shutdownReferenceBurn * MekanismGeneratorsConfig.generators.energyPerFissionFuel.get();
        if (heat > 0) {
            heatCapacitor.handleHeat(heat);
        }
    }

    protected void writeDynamicsTag(CompoundTag tag) {
        tag.putDouble("PowerFraction", powerFraction);
        tag.putDouble("LastReactivity", lastReactivity);
        tag.putDouble("DecayHeatFrac", decayHeatFraction);
        tag.putDouble("RodInsertion", rodInsertion);
        tag.putDouble("ShutdownAge", shutdownAge);
        tag.putDouble("ShutdownRefBurn", shutdownReferenceBurn);
        tag.putDouble("FreshFuelBonus", freshFuelPowerBonus);
        tag.putDouble("TipPulse", tipPulseRemaining);
        for (int i = 0; i < PRECURSOR_GROUPS; i++) {
            tag.putDouble("Precursor" + i, precursor[i]);
        }
    }

    protected void readDynamicsTag(CompoundTag tag) {
        if (tag.contains("PowerFraction")) {
            powerFraction = tag.getDouble("PowerFraction");
            lastReactivity = tag.getDouble("LastReactivity");
            decayHeatFraction = tag.getDouble("DecayHeatFrac");
            rodInsertion = tag.getDouble("RodInsertion");
            shutdownAge = tag.getDouble("ShutdownAge");
            shutdownReferenceBurn = tag.getDouble("ShutdownRefBurn");
            freshFuelPowerBonus = tag.getDouble("FreshFuelBonus");
            tipPulseRemaining = tag.getDouble("TipPulse");
            for (int i = 0; i < PRECURSOR_GROUPS; i++) {
                precursor[i] = tag.getDouble("Precursor" + i);
            }
        } else if (isActive()) {
            powerFraction = getPowerDemand();
            shutdownAge = -1;
        }
    }

        public static class KineticsState {
        public double powerFraction;
        public double decayHeatFraction;
        public double lastReactivity;
        public double shutdownAge = -1;
        public double shutdownReferenceBurn;
        public double rodInsertion;
        public double tipPulseRemaining;
        public double prevFuelFill;
        public double[] precursor = new double[PRECURSOR_GROUPS];
    }

    public KineticsState captureKinetics() {
        KineticsState s = new KineticsState();
        s.powerFraction = this.powerFraction;
        s.decayHeatFraction = this.decayHeatFraction;
        s.lastReactivity = this.lastReactivity;
        s.shutdownAge = this.shutdownAge;
        s.shutdownReferenceBurn = this.shutdownReferenceBurn;
        s.rodInsertion = this.rodInsertion;
        s.tipPulseRemaining = this.tipPulseRemaining;
        s.prevFuelFill = this.prevFuelFill;
        s.precursor = this.precursor.clone();
        return s;
    }

    public void restoreKinetics(KineticsState s) {
        this.powerFraction = s.powerFraction;
        this.decayHeatFraction = s.decayHeatFraction;
        this.lastReactivity = s.lastReactivity;
        this.shutdownAge = s.shutdownAge;
        this.shutdownReferenceBurn = s.shutdownReferenceBurn;
        this.rodInsertion = s.rodInsertion;
        this.tipPulseRemaining = s.tipPulseRemaining;
        this.prevFuelFill = s.prevFuelFill;
        if (s.precursor != null) {
            System.arraycopy(s.precursor, 0, this.precursor, 0,
                  Math.min(s.precursor.length, this.precursor.length));
        }
    }

    public void resetKineticsAfterMeltdown() {
        this.powerFraction = 0;
        this.decayHeatFraction = 0;
        this.lastReactivity = 0;
        this.shutdownAge = -1;
        this.rodInsertion = 0;
        this.tipPulseRemaining = 0;
        for (int i = 0; i < this.precursor.length; i++) {
            this.precursor[i] = 0;
        }
    }

    public boolean handlesSound(FissionCasing<?> tile) {
        return getBounds().isOnCorner(tile.getBlockPos());
    }
}
