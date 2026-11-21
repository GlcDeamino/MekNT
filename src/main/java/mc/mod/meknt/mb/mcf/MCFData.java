package mc.mod.meknt.mb.mcf;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import mc.mod.meknt.base.IChemTank;
import mc.mod.meknt.base.OChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.recipe.Fusion;
import mc.mod.meknt.reg.MekNTFluid;
import mc.mod.meknt.reg.MekNTRecipe;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrMCFPortMode.MCFPortMode;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.util.ChemicalUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class MCFData extends FusionData<MCFCasing, MCFPortMode> {

    @ContainerSync
    private int burnRate = 1;

    @ContainerSync
    private IChemicalTank inTank;

    @ContainerSync
    private IExtendedFluidTank inLiquidHe;

    @ContainerSync
    private IChemicalTank outLiquidHe;

    private int ringLayer;
    private long hollowVolume;
    private BlockPos coreCenter;

    public void setRingLayer(int v) {
        ringLayer = v;
    }

    public int getRingLayer() {
        return ringLayer;
    }

    public void setHollowVolume(long v) {
        hollowVolume = v;
    }

    public long getHollowVolume() {
        return hollowVolume;
    }

    public void setCoreCenter(BlockPos pos) {
        coreCenter = pos;
    }

    public BlockPos getCoreCenter() {
        return coreCenter;
    }

    public MCFData(FusionCasing<?> tile) {
        super(tile);
        inTank = new IChemTank<>(Supply.const_long(32000), this, MekNTRecipe.FUSION.type(), fusion -> fusion.in);
        inLiquidHe = VariableCapacityFluidTank.create(this, Supply.const_int(32000), new Predicate<FluidStack>() {

            @Override
            public boolean test(FluidStack stack) {
                return stack.getFluidType().equals(MekNTFluid.HE_L.type().get());
            }

        }, this);

        outLiquidHe = new OChemTank(Supply.const_long(32000), this);
        chemicalTanks.add(inTank);
        fluidTanks.add(inLiquidHe);
        chemicalTanks.add(outLiquidHe);
    }

    public List<IChemicalTank> getChemicalTanks(MCFPortMode mode) {
        return switch (mode) {
            case INPUT -> Collections.emptyList();
            case OUTPUT_PRODUCT -> List.of(outTank);
            case OUTPUT_ENERGY -> Collections.emptyList();
            case OUTPUT_COOLANT -> List.of(outLiquidHe);
            case OUTPUT_ACTIVATION -> List.of(outActivation);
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
                    outTank.insert(recipe.out.copy(), Action.EXECUTE, AutomationType.INTERNAL);
                    ++op;
                } else
                    break;
        }
        return op;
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
