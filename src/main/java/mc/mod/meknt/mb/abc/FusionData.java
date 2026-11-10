package mc.mod.meknt.mb.abc;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mc.mod.meknt.recipe.Fusion;
import mc.mod.meknt.reg.MekNTRecipe;
import mc.mod.meknt.tile.abc.FusionCasing;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.heat.HeatAPI;
import mekanism.api.heat.HeatAPI.HeatTransfer;
import mekanism.api.heat.IHeatCapacitor;
import mekanism.api.math.MathUtils;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.capabilities.heat.ITileHeatHandler;
import mekanism.common.capabilities.heat.VariableHeatCapacitor;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerChemicalTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerFluidTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.lib.multiblock.IValveHandler;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;
import mekanism.common.util.CableUtils;
import mekanism.common.util.ChemicalUtil;
import mekanism.common.util.HeatUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.NBTUtils;
import mekanism.common.util.WorldUtils;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mekanism.generators.common.item.ItemHohlraum;
import mekanism.generators.common.slot.ReactorInventorySlot;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorPort;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public abstract class FusionData<Casing extends FusionCasing<?>> extends MultiblockData implements IValveHandler  {

    public final List<RecipeHolder<Fusion>> RECIPES = new ArrayList<>();

    private final Set<Chemical> FUEL_LHS = new ObjectOpenHashSet<>();
    private final Set<Chemical> FUEL_RHS = new ObjectOpenHashSet<>();
    private final Set<Chemical> FUEL_OUT = new ObjectOpenHashSet<>();

    @Nullable
    private RecipeHolder<Fusion> activeRecipe;

    public static final String HEAT_TAB = "heat";
    public static final String FUEL_TAB = "fuel";
    public static final String STATS_TAB = "stats";

    public static final int MAX_BURN = 98;

    private static final double burnRatio = 1;

    // ===== [常数层] 机器本体热学常数：保留，非配方驱动、非堆型驱动 =====
    private static final double plasmaHeatCapacity = 100;
    private static final double caseHeatCapacity = 1;
    private static final double inverseInsulation = 100000;
    private static final double plasmaCaseConductivity = 0.2;

    @ContainerSync(tags = STATS_TAB)
    private int    formTier           = 0;
    @ContainerSync(tags = STATS_TAB)
    private double formMaxPlasmaTemp  = 0;            // <=0 表示"尚未设置 / 不设上限"
    private long   formFuelCapacity   = 0;            // 0 表示回退到 config 基础值
    private long   formEnergyCapacity = 0;            // 0 表示回退到 config 基础值


    private final List<EnergyOutputTarget> energyOutputTargets = new ArrayList<>();
    private final List<CapabilityOutputTarget<IChemicalHandler>> chemicalOutputTargets = new ArrayList<>();
    private final Set<ITileHeatHandler> heatHandlers = new ObjectOpenHashSet<>();

    @ContainerSync
    private boolean burning = false;

    @ContainerSync
    public IEnergyContainer energyContainer;
    public IHeatCapacitor heatCapacitor;

    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerFluidTankWrapper.class, methodNames = {"getWater", "getWaterCapacity", "getWaterNeeded",
                                                                                     "getWaterFilledPercentage"}, docPlaceholder = "water tank")
    public IExtendedFluidTank waterTank;
    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getSteam", "getSteamCapacity", "getSteamNeeded",
                                                                                        "getSteamFilledPercentage"}, docPlaceholder = "steam tank")
    public IChemicalTank steamTank;

    private double biomeAmbientTemp;
    @ContainerSync(tags = HEAT_TAB)
    private double lastPlasmaTemperature;
    @ContainerSync
    private double lastCaseTemperature;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getEnvironmentalLoss")
    public double lastEnvironmentLoss;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getTransferLoss")
    public double lastTransferLoss;

    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getLhs", "getLhsCapacity", "getLhsNeeded",
                                                                                        "getLhsFilledPercentage"}, docPlaceholder = "lhs tank")
    public IChemicalTank lhsTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getRhs", "getRhsCapacity", "getRhsNeeded",
                                                                                        "getRhsFilledPercentage"}, docPlaceholder = "rhs tank")
    public IChemicalTank rhsTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getProduct", "getProductCapacity", "getProductNeeded",
                                                                                        "getProductFilledPercentage"}, docPlaceholder = "product tank")
    public IChemicalTank productTank;
    @ContainerSync(tags = {FUEL_TAB, HEAT_TAB, STATS_TAB}, getter = "getBurnRate", setter = "setBurnRate")
    private int burnRate = 2;
    @ContainerSync(tags = {FUEL_TAB, HEAT_TAB, STATS_TAB})
    private long lastBurned;

    public double plasmaTemperature;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getHohlraum", docPlaceholder = "Hohlraum slot")
    final ReactorInventorySlot reactorSlot;

    private boolean clientBurning;
    private double clientTemp;

    private int maxWater;
    private long maxSteam;

    public FusionData(FusionCasing<?> tile) {
        super(tile);
        biomeAmbientTemp = HeatAPI.getAmbientTemp(tile.getLevel(), tile.getBlockPos());
        lastPlasmaTemperature = biomeAmbientTemp;
        lastCaseTemperature = biomeAmbientTemp;
        plasmaTemperature = biomeAmbientTemp;

        // [堆型] 燃料/产物罐容量改为读 formFuelCapacity 的 supplier，容量随堆型走（成型前兜底 config 基础值）。
        chemicalTanks.add(lhsTank = VariableCapacityChemicalTank.input(this, this::getFuelCapacity,
              (Predicate<ChemicalStack>) chem -> FUEL_LHS.contains(chem.getChemical()), this));
        chemicalTanks.add(rhsTank = VariableCapacityChemicalTank.input(this, this::getFuelCapacity,
              (Predicate<ChemicalStack>) chem -> FUEL_RHS.contains(chem.getChemical()), this));
        chemicalTanks.add(productTank = VariableCapacityChemicalTank.output(this, this::getFuelCapacity,
              (Predicate<ChemicalStack>) chem -> FUEL_OUT.contains(chem.getChemical()), createSaveAndComparator()));
        chemicalTanks.add(steamTank = VariableCapacityChemicalTank.output(this, this::getMaxSteam, chemical -> chemical.is(MekanismChemicals.STEAM), this));
        fluidTanks.add(waterTank = VariableCapacityFluidTank.input(this, this::getMaxWater, fluid -> fluid.is(FluidTags.WATER), this));
        // [堆型] 能量缓存同样改为读 formEnergyCapacity 的 supplier。
        //        若你的 Mekanism 版本没有 VariableCapacityEnergyContainer.output(LongSupplier, holder) 这个重载，
        //        就在 applyForm 里按新容量重建容器（见下方 applyForm 注释里的备选写法）。
        energyContainers.add(energyContainer = VariableCapacityEnergyContainer.output(this::getEnergyCapacity, this));
        heatCapacitors.add(heatCapacitor = VariableHeatCapacitor.create(caseHeatCapacity, FusionData::getInverseConductionCoefficient,
              () -> inverseInsulation, () -> biomeAmbientTemp, this));
        inventorySlots.add(reactorSlot = ReactorInventorySlot.at(stack -> stack.getItem() instanceof ItemHohlraum, this, 85, 39));
    }

    public void refreshRecipes(Level level) {
        RECIPES.clear();
        RECIPES.addAll(level.getRecipeManager().getAllRecipesFor(MekNTRecipe.FUSION.get()));
        rebuildChemSets();
        activeRecipe = null;
    }

    private void rebuildChemSets() {
        FUEL_LHS.clear();
        FUEL_RHS.clear();
        FUEL_OUT.clear();
        for (var r : RECIPES) {
            FUEL_LHS.add(r.value().lhs_chem());
            FUEL_RHS.add(r.value().rhs_chem());
            FUEL_OUT.add(r.value().out_chem());
        }
    }

    // ===================================================================
    //  [堆型] 堆型注入入口：成型校验成功后由对应的 XXXVali 调用。
    //  不同堆型的 Vali 各用自己的校验逻辑产出 FusionFormSpec，这里只负责接收。
    // ===================================================================

    /**
     * [堆型] 由对应堆型的 XXXVali 在成型成功后调用，注入该尺寸能维持的温度上限与容量。
     * 注意：注入容量后，已存在的罐/容器会按新容量自动收敛（setStackSize 到容量上限），
     *       因此不必担心成型后超容。
     */
    public void applyForm(@NotNull FusionFormSpec form) {
        this.formTier = form.tier();
        this.formMaxPlasmaTemp = form.maxPlasmaTemp();
        this.formFuelCapacity = form.fuelCapacity();
        this.formEnergyCapacity = form.energyCapacity();

        // 若你的版本 VariableCapacityEnergyContainer 是固定容量，用下面这段重建代替上面构造里的 supplier：
        //   energyContainers.removeIf(c -> c == energyContainer);
        //   energyContainers.add(energyContainer = VariableCapacityEnergyContainer.output(formEnergyCapacity, this));
        // 并把构造里的 energyContainers.add(...) 换成用 config 基础值的占位。

        clampCachesToForm();
        // 堆型上限可能低于当前等离子温度（例如拆小重建），回压一次。
        if (formMaxPlasmaTemp > 0 && plasmaTemperature > formMaxPlasmaTemp) {
            setPlasmaTemp(formMaxPlasmaTemp);
        }
        markDirty();
    }

    /** 成型/改容后把各缓存收敛到新的容量上限。 */
    private void clampCachesToForm() {
        for (IChemicalTank t : chemicalTanks) {
            if (t.getStack().getAmount() > t.getCapacity()) {
                t.setStackSize(t.getCapacity(), Action.EXECUTE);
            }
        }
        if (energyContainer != null && !energyContainer.isEmpty() && energyContainer.getEnergy() > getEnergyCapacity()) {
            energyContainer.setEnergy(getEnergyCapacity());
        }
    }

    /** 当前堆型的等离子温度可维持上限；<=0 表示尚未注入 / 不设上限。 */
    @ComputerMethod(nameOverride = "getMaxPlasmaTemperatureCap")
    public double getFormMaxPlasmaTemp() {
        return formMaxPlasmaTemp;
    }

    @ComputerMethod(nameOverride = "getReactorTier")
    public int getFormTier() {
        return formTier;
    }

    /** 燃料/产物罐容量：堆型给定值优先，未注入时回退 config 基础值。 */
    public long getFuelCapacity() {
        return formFuelCapacity > 0 ? formFuelCapacity : MekanismGeneratorsConfig.generators.fusionFuelCapacity.get();
    }

    /** 能量缓存容量：堆型给定值优先，未注入时回退 config 基础值。 */
    public long getEnergyCapacity() {
        return formEnergyCapacity > 0 ? formEnergyCapacity : MekanismGeneratorsConfig.generators.fusionEnergyCapacity.get();
    }

    public final @Nullable Fusion recipe() {
        if (lhsTank.isEmpty() || rhsTank.isEmpty()) {
            activeRecipe = null;
            return null;
        }
        Chemical lhs = lhsTank.getStack().getChemical();
        Chemical rhs = rhsTank.getStack().getChemical();
        Chemical currentOut = productTank.getStack().getChemical();
        boolean productEmpty = productTank.getStack().isEmpty();
        for (var r : RECIPES) {
            var recipe = r.value();
            if (!recipe.lhs_chem().equals(lhs) || !recipe.rhs_chem().equals(rhs)) {
                continue;
            }
            if (!productEmpty && !recipe.out_chem().equals(currentOut)) {
                continue;
            }
            activeRecipe = r;
            return recipe;
        }
        activeRecipe = null;
        return null;
    }

    @Nullable
    private Fusion referenceRecipe() {
        if (activeRecipe != null) {
            return activeRecipe.value();
        }
        Fusion best = null;
        for (var r : RECIPES) {
            Fusion f = r.value();
            if (best == null || f.energy_per_op > best.energy_per_op) {
                best = f;
            }
        }
        return best;
    }

    @Override
    public void onCreated(Level world) {
        super.onCreated(world);
        for (ValveData data : valves) {
            BlockEntity tile = WorldUtils.getTileEntity(world, data.location);
            if (tile instanceof TileEntityFusionReactorPort port) {
                heatHandlers.add(port);
            }
        }
        biomeAmbientTemp = calculateAverageAmbientTemperature(world);
    }

    @Override
    public boolean allowsStructuralGuiAccess(TileEntityStructuralMultiblock multiblock) {
        return false;
    }

    @Override
    public void readUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        super.readUpdateTag(tag, provider);
        NBTUtils.setDoubleIfPresent(tag, SerializationConstants.PLASMA_TEMP, this::setLastPlasmaTemp);
        NBTUtils.setBooleanIfPresent(tag, SerializationConstants.BURNING, this::setBurning);
    }

    @Override
    public void writeUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        super.writeUpdateTag(tag, provider);
        tag.putDouble(SerializationConstants.PLASMA_TEMP, getLastPlasmaTemp());
        tag.putBoolean(SerializationConstants.BURNING, isBurning());
    }

    // [堆型] 若堆型容量需要持久化（applyForm 只在成型时跑一次，重载后需恢复），
    //        请一并 override write/addAdditional 与 saveAdditional 把 formTier / formMaxPlasmaTemp /
    //        formFuelCapacity / formEnergyCapacity 写进 NBT，并在 setStructure / read 后 applyForm 复原。

    public void addTemperatureFromEnergyInput(long energyAdded) {
        if (isBurning()) {
            setPlasmaTemp(getPlasmaTemp() + ((double) energyAdded / plasmaHeatCapacity));
        } else {
            setPlasmaTemp(getPlasmaTemp() + ((double) energyAdded / plasmaHeatCapacity) * 10);
        }
    }

    @Override
    public boolean tick(Level world) {
        boolean needsPacket = super.tick(world);
        long fuelBurned = 0;

        // [改] 点火阈值取自当前配方。
        // [堆型] 额外要求：配方的点火温度必须不超过本堆型能维持的上限，否则该燃料在这个尺寸的堆上点不着
        //        （高温燃料 -> 需要更大的堆）。
        double ignition = getIgnitionTemp();
        double ceiling = getFormMaxPlasmaTemp();
        boolean ignitable = ignition > 0 && (ceiling <= 0 || ignition <= ceiling);
        if (ignitable && getPlasmaTemp() >= ignition) {
            fuelBurned = burnFuel();
            if (fuelBurned == 0) {
                setBurning(false);
            }
        }

        if (lastBurned != fuelBurned) {
            lastBurned = fuelBurned;
        }

        transferHeat();
        updateHeatCapacitors(null);
        updateTemperatures();

        if (!energyOutputTargets.isEmpty() && !energyContainer.isEmpty()) {
            CableUtils.emit(getActiveOutputs(energyOutputTargets), energyContainer);
        }

        if (!chemicalOutputTargets.isEmpty() && !steamTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets), steamTank);
        }

        if (isBurning()) {
            kill(world);
        }

        if (isBurning() != clientBurning || Math.abs(getLastPlasmaTemp() - clientTemp) > 1_000_000) {
            clientBurning = isBurning();
            clientTemp = getLastPlasmaTemp();
            needsPacket = true;
        }
        return needsPacket;
    }

    @Override
    protected void updateEjectors(Level world) {
        energyOutputTargets.clear();
        chemicalOutputTargets.clear();
        for (ValveData valve : valves) {
            TileEntityFusionReactorPort tile = WorldUtils.getTileEntity(TileEntityFusionReactorPort.class, world, valve.location);
            if (tile != null) {
                tile.addEnergyTargetCapability(energyOutputTargets, valve.side);
                tile.addGasTargetCapability(chemicalOutputTargets, valve.side);
            }
        }
    }

    public void updateTemperatures() {
        lastPlasmaTemperature = getPlasmaTemp();
        lastCaseTemperature = heatCapacitor.getTemperature();
    }

    protected abstract void kill(Level world);

    private long burnFuel() {
        var r = recipe();
        if (r == null) return 0;
        long rate = getBurnRate();
        long lhs_p = r.lhs_amount();
        long rhs_p = r.rhs_amount();
        long out_p = r.out_amount();
        long lhs_remain = lhsTank.getStored();
        long rhs_remain = rhsTank.getStored();
        long out_needed = productTank.getNeeded();
        long op = 0;
        for (op = 0; op < rate; ++op) {
            long lhs_curr = lhs_p * op;
            long rhs_curr = rhs_p * op;
            long out_curr = out_p * op;
            if (lhs_curr >= lhs_remain)
            if (rhs_curr >= rhs_remain)
            if (out_curr <= out_needed)
            continue;
            break;
        }

        if (op == 0) return 0;

        lhsTank.extract(lhs_p * op, Action.EXECUTE, AutomationType.INTERNAL);
        rhsTank.extract(rhs_p * op, Action.EXECUTE, AutomationType.INTERNAL);
        productTank.insert(r.out.copyWithAmount(out_p * op), Action.EXECUTE, AutomationType.INTERNAL);

        heatCapacitor.handleHeat(r.energy_per_op * op);

        return op;
    }

    private void transferHeat() {
        double plasmaCaseHeat = plasmaCaseConductivity * (lastPlasmaTemperature - lastCaseTemperature);
        if (Math.abs(plasmaCaseHeat) > HeatAPI.EPSILON) {
            setPlasmaTemp(getPlasmaTemp() - plasmaCaseHeat / plasmaHeatCapacity);
            heatCapacitor.handleHeat(plasmaCaseHeat);
        }

        double caseWaterHeat = MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() * (lastCaseTemperature - biomeAmbientTemp);
        if (Math.abs(caseWaterHeat) > HeatAPI.EPSILON) {
            int waterToVaporize = (int) (HeatUtils.getSteamEnergyEfficiency() * caseWaterHeat / HeatUtils.getWaterThermalEnthalpy());
            waterToVaporize = Math.min(waterToVaporize, Math.min(waterTank.getFluidAmount(), MathUtils.clampToInt(steamTank.getNeeded())));
            if (waterToVaporize > 0) {
                MekanismUtils.logMismatchedStackSize(waterTank.shrinkStack(waterToVaporize, Action.EXECUTE), waterToVaporize);
                steamTank.insert(MekanismChemicals.STEAM.asStack(waterToVaporize), Action.EXECUTE, AutomationType.INTERNAL);
                caseWaterHeat = waterToVaporize * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();
                heatCapacitor.handleHeat(-caseWaterHeat);
            }
        }

        HeatTransfer heatTransfer = simulate();
        lastEnvironmentLoss = heatTransfer.environmentTransfer();
        lastTransferLoss = heatTransfer.adjacentTransfer();

        double caseAirHeat = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get() * (lastCaseTemperature - biomeAmbientTemp);
        if (Math.abs(caseAirHeat) > HeatAPI.EPSILON) {
            heatCapacitor.handleHeat(-caseAirHeat);
            energyContainer.insert(MathUtils.clampToLong(caseAirHeat * MekanismGeneratorsConfig.generators.fusionThermocoupleEfficiency.get()), Action.EXECUTE, AutomationType.INTERNAL);
        }
    }

    @NotNull
    @Override
    public HeatTransfer simulate() {
        double environmentTransfer = 0;
        double adjacentTransfer = 0;
        for (ITileHeatHandler source : heatHandlers) {
            HeatTransfer heatTransfer = source.simulate();
            adjacentTransfer += heatTransfer.adjacentTransfer();
            environmentTransfer += heatTransfer.environmentTransfer();
        }
        return new HeatTransfer(adjacentTransfer, environmentTransfer);
    }

    public void setLastPlasmaTemp(double temp) {
        lastPlasmaTemperature = temp;
    }

    @ComputerMethod(nameOverride = "getPlasmaTemperature")
    public double getLastPlasmaTemp() {
        return lastPlasmaTemperature;
    }

    @ComputerMethod(nameOverride = "getCaseTemperature")
    public double getLastCaseTemp() {
        return lastCaseTemperature;
    }

    public double getPlasmaTemp() {
        return plasmaTemperature;
    }

    public void setPlasmaTemp(double temp) {
        // [堆型] 堆型物理上限：能"维持"的温度封顶在这里。ceiling<=0 时不封顶（未注入或刻意开放）。
        //        若你希望"超温不封顶而是触发熔毁/泄压"，把这里的夹取改成触发事件即可。
        double ceiling = getFormMaxPlasmaTemp();
        if (ceiling > 0 && temp > ceiling) {
            temp = ceiling;
        }
        if (plasmaTemperature != temp) {
            plasmaTemperature = temp;
            markDirty();
        }
    }

    @ComputerMethod
    public int getBurnRate() {
        return burnRate;
    }

    public void setBurnRate(int rate) {
        if (burnRate != rate) {
            burnRate = rate;
            maxWater = burnRate * MekanismGeneratorsConfig.generators.fusionWaterPerInjection.get();
            maxSteam = burnRate * MekanismGeneratorsConfig.generators.fusionSteamPerInjection.get();
            if (getLevel() != null && !isRemote()) {
                if (!waterTank.isEmpty()) {
                    waterTank.setStackSize(Math.min(waterTank.getFluidAmount(), waterTank.getCapacity()), Action.EXECUTE);
                }
                if (!steamTank.isEmpty()) {
                    steamTank.setStackSize(Math.min(steamTank.getStored(), steamTank.getCapacity()), Action.EXECUTE);
                }
            }
            markDirty();
        }
    }

    public int getMaxWater() {
        return maxWater;
    }

    public long getMaxSteam() {
        return maxSteam;
    }

    @ComputerMethod(nameOverride = "isIgnited", methodDescription = "Checks if a reaction is occurring.")
    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burn) {
        if (burning != burn) {
            burning = burn;
            markDirty();
        }
    }

    public double getCaseTemp() {
        return heatCapacitor.getTemperature();
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        return MekanismUtils.redstoneLevelFromContents(productTank.getStored(), productTank.getCapacity());
    }

    // ===================================================================
    //  理论/GUI 计算：能量/点火相关取参考配方（[改]），可维持温度上限取堆型（[堆型]）。
    // ===================================================================

    public double getIgnitionTemp() {
        Fusion f = referenceRecipe();
        return f == null ? 0 : f.ignition_temp;
    }

    public long getEnergyPerFuel() {
        Fusion f = referenceRecipe();
        return f == null ? 0 : f.energy_per_op;
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public int getMinBurnRate(boolean active) {
        Fusion f = referenceRecipe();
        if (f == null) return 2;
        double energyPerFuel = f.energy_per_op;
        double ign = f.ignition_temp;
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        double aMin = ign * burnRatio * plasmaCaseConductivity * (k + caseAirConductivity) /
                      (energyPerFuel * burnRatio * (plasmaCaseConductivity + k + caseAirConductivity) -
                       plasmaCaseConductivity * (k + caseAirConductivity));
        return 2 * Mth.ceil(aMin / 2D);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxPlasmaTemperature(boolean active) {
        Fusion f = referenceRecipe();
        if (f == null) return 0;
        double energyPerFuel = f.energy_per_op;
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        long burnRate = Math.max(this.burnRate, lastBurned);
        // 热平衡趋近温度（配方+冷却决定的"会升到多高"）
        double equilibrium = burnRate * energyPerFuel / plasmaCaseConductivity *
                             (plasmaCaseConductivity + k + caseAirConductivity) / (k + caseAirConductivity);
        // [堆型] 实际可维持 = 热平衡温度 与 堆型物理上限 取较小者。
        //        小堆上限低 -> 即使堆燃料/拉高燃率也维持不住；大堆上限高 -> 能吃到更高的平衡温度。
        double ceiling = getFormMaxPlasmaTemp();
        return ceiling > 0 ? Math.min(equilibrium, ceiling) : equilibrium;
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxCasingTemperature(boolean active) {
        Fusion f = referenceRecipe();
        if (f == null) return 0;
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        long burnRate = Math.max(this.burnRate, lastBurned);
        return MathUtils.multiplyClamped(f.energy_per_op, burnRate)
               / (k + MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get());
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getIgnitionTemperature(boolean active) {
        Fusion f = referenceRecipe();
        if (f == null) return 0;
        double energyPerFuel = f.energy_per_op;
        double ign = f.ignition_temp;
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        return ign * energyPerFuel * burnRatio * (plasmaCaseConductivity + k + caseAirConductivity) /
               (energyPerFuel * burnRatio * (plasmaCaseConductivity + k + caseAirConductivity) - plasmaCaseConductivity * (k + caseAirConductivity));
    }

    public long getPassiveGeneration(boolean active, boolean current) {
        double temperature = current ? getLastCaseTemp() : getMaxCasingTemperature(active);
        return MathUtils.clampToLong(MekanismGeneratorsConfig.generators.fusionThermocoupleEfficiency.get() *
                                   MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get() * temperature);
    }

    public long getSteamPerTick(boolean current) {
        double temperature = current ? getLastCaseTemp() : getMaxCasingTemperature(true);
        return MathUtils.clampToLong(HeatUtils.getSteamEnergyEfficiency() * MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() * temperature / HeatUtils.getWaterThermalEnthalpy());
    }

    private static double getInverseConductionCoefficient() {
        return 1 / MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
    }

    //Computer related methods
    @ComputerMethod(nameOverride = "setBurnRate")
    void computerSetBurnRate(int rate) throws ComputerException {
        if (rate < 0 || rate > MAX_BURN) {
            throw new ComputerException("Burn Rate '%d' is out of range must be an even number between 0 and %d. (Inclusive)", rate, MAX_BURN);
        } else if (rate % 2 != 0) {
            throw new ComputerException("Burn Rate '%d' must be an even number between 0 and %d. (Inclusive)", rate, MAX_BURN);
        }
        setBurnRate(rate);
    }

    @ComputerMethod
    long getPassiveGeneration(boolean active) {
        return getPassiveGeneration(active, false);
    }

    @ComputerMethod
    long getProductionRate() {
        return getPassiveGeneration(false, true);
    }
    //End computer related methods
}