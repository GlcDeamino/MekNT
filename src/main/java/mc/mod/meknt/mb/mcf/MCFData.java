package mc.mod.meknt.mb.mcf;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.recipe.type.Fusion;
import mc.mod.meknt.reg.MekNTChem;
import mc.mod.meknt.reg.MekNTFluid;
import mc.mod.meknt.reg.MekNTRecipe;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrMCFPortMode.MCFPortMode;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.util.ChemicalUtil;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class MCFData extends FusionData<MCFCasing, MCFPortMode> {

    public static final double SUPERCONDUCT_CRITICAL_TEMP = 10; // 液氦超导临界温度 K
    public static final double ENV_HEAT_TRANSFER_COEFF = 0.08; // 环境换热系数
    public static final double HEAT_PER_MB_HELIUM = 1200.0; // 每1mB液氦带走热量
    public static final double MAX_HEAT_REMOVE_PER_TICK = 200.0; // 单tick最大冷却功率上限

    @ContainerSync
    public int burnRate = 1;

    @ContainerSync
    public IChemicalTank inTank;

    @ContainerSync
    public IExtendedFluidTank inLiquidHe;

    @ContainerSync
    public IChemicalTank outLiquidHe;

    @ContainerSync
    public IEnergyContainer inCoil;

    @ContainerSync
    public double coilTemp = biomeAmbientTemp;

    @Override
    public void onCreated(Level world) {
        super.onCreated(world);
    }

    @SuppressWarnings("null")
    public MCFData(FusionCasing<?> tile) {
        super(tile);
        inTank = new InChemTank<>(Supply.const_long(32000), this, MekNTRecipe.FUSION.type(), fusion -> fusion.in());
        inLiquidHe = VariableCapacityFluidTank.create(this, Supply.const_int(32000), new Predicate<FluidStack>() {

            @Override
            public boolean test(FluidStack stack) {
                return stack.getFluidType().equals(MekNTFluid.HE_L.type().get());
            }

        }, this);

        inCoil = VariableCapacityEnergyContainer.input(Supply.const_long(320000), this);

        outLiquidHe = new OutChemTank(Supply.const_long(32000), this);
        chemicalTanks.add(inTank);
        fluidTanks.add(inLiquidHe);
        chemicalTanks.add(outLiquidHe);
        energyContainers.add(inCoil);
    }

    public List<IChemicalTank> getChemicalTanks(MCFPortMode mode) {
        return switch (mode) {
            case INPUT -> List.of(inTank, inActivation);
            case OUTPUT_PRODUCT -> List.of(outTank);
            case OUTPUT_ENERGY -> Collections.emptyList();
            case OUTPUT_COOLANT -> List.of(outLiquidHe);
            case OUTPUT_ACTIVATION -> List.of(outActivation);
        };
    }

    public List<IEnergyContainer> getEnergyContainer(MCFPortMode mode) {
        return switch (mode) {
            case INPUT -> List.of(inCoil);
            case OUTPUT_PRODUCT -> Collections.emptyList();
            case OUTPUT_ENERGY -> List.of(energy);
            case OUTPUT_COOLANT -> Collections.emptyList();
            case OUTPUT_ACTIVATION -> Collections.emptyList();
        };
    }

    @Override
    @Nullable
    public Fusion recipe() {
        Chemical currentOut = outTank.getStack().getChemical();
        boolean outEmpty = outTank.getStack().isEmpty();

        for (var r : RECIPES) {
            var recipe = r.value();
            if (!recipe.in_chem().equals(inTank.getStack().getChemical())) {
                continue;
            }
            if (!outEmpty && !recipe.out_chem().equals(currentOut)) {
                continue;
            }
            activeRecipe = r;
            return recipe;
        }

        activeRecipe = null;
        return null;
    }

    @Override
    protected void updateEjectors(Level world) {
    }

    @Override
    protected void kill(Level world) {
    }

    @Override
    protected long burnFuel() {
        var recipe = recipe();
        if (recipe == null)
            return 0;
        int op = 0;
        while (op < burnRate) {
            if (inTank.getStored() > recipe.in_amount())
                if (outTank.getNeeded() < recipe.out_amount()) {
                    inTank.extract(recipe.in_amount(), Action.EXECUTE, AutomationType.INTERNAL);
                    outTank.insert(recipe.out(), Action.EXECUTE, AutomationType.INTERNAL);
                    ++op;
                } else
                    break;
        }
        return op;
    }

    @Override
    protected void tickSubsys(Level world) {
        final double heatCapacity = formFuelCapacity;
        if (heatCapacity <= 0) {
            return;
        }

        double deltaTempEnv = biomeAmbientTemp - coilTemp;
        double heatGainFromEnv = deltaTempEnv * ENV_HEAT_TRANSFER_COEFF;

        coilTemp += heatGainFromEnv / heatCapacity;

        for (int i = 0; i < 32; ++i) {
            double needCool = coilTemp - MekNTFluid.HE_L.type().get().getTemperature();
            if (needCool > 1e-4) {
                double heatToRemove = Math.min(needCool * heatCapacity, MAX_HEAT_REMOVE_PER_TICK);
                int requiredHeliumMb = (int) Math.ceil(heatToRemove / HEAT_PER_MB_HELIUM);
                int availableHe = inLiquidHe.getFluidAmount();
                if (availableHe == 0)
                    break;

                int consumeHe = Math.min(requiredHeliumMb, availableHe);
                if (consumeHe > 0) {
                    inLiquidHe.extract(consumeHe, Action.EXECUTE, AutomationType.INTERNAL);
                    double actualHeatRemoved = consumeHe * HEAT_PER_MB_HELIUM;
                    coilTemp -= actualHeatRemoved / heatCapacity;
                    coilTemp = Math.max(coilTemp, MekNTFluid.HE_L.type().value().getTemperature());

                    outLiquidHe.insert(new ChemicalStack(MekNTChem.HE, consumeHe), Action.EXECUTE,
                            AutomationType.INTERNAL);
                }
            } else {
                break;
            }
        }
    }

    @Override
    protected void emitSubproducts(Level world) {
        if (chemicalOutputTargets.isEmpty()) {
            return;
        }
        if (!outTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets, MCFPortMode.OUTPUT_PRODUCT), outTank);
        }
    }
}
