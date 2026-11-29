package mc.mod.meknt.tile;

import java.util.List;
import mc.mod.meknt.base.InFluidTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.input.BiFluidStackInput;
import mc.mod.meknt.recipe.type.Mixing;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.config.MekanismConfig;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.FluidSlotInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public class Mixer extends Processor<Mixer> {

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);

    public BasicFluidTank m_in1;
    public BasicFluidTank m_in2;
    public BasicFluidTank m_out;

    public Mixer(BlockPos pos, BlockState state) {
        super(MekNTBlock.MIXER, pos, state, TRACKED_ERROR_TYPES);

        ConfigInfo fluidCfg = configComponent.getConfig(TransmissionType.FLUID);
        if (fluidCfg != null) {
            fluidCfg.addSlotInfo(DataType.INPUT_1, new FluidSlotInfo(true, false, m_in1));
            fluidCfg.addSlotInfo(DataType.INPUT_2, new FluidSlotInfo(true, false, m_in2));
            fluidCfg.addSlotInfo(DataType.OUTPUT, new FluidSlotInfo(false, true, m_out));
        }
    }

    @SuppressWarnings("null")
    @Override 
    public IFluidTankHolder getInitialFluidTanks(IContentsListener l) {
        FluidTankHelper b = FluidTankHelper.forSide(facingSupplier);
        m_in1 = b.addTank(new InFluidTank<>(Supply.const_int(24000), l, MekNTRecipe.MIXING.type(), r -> r.in1()));
        m_in2 = b.addTank(new InFluidTank<>(Supply.const_int(24000), l, MekNTRecipe.MIXING.type(), r -> r.in2()));
        m_out = b.addTank(VariableCapacityFluidTank.create(24000, l));
        return b.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK, RelativeSide.BOTTOM, RelativeSide.LEFT, RelativeSide.RIGHT,
                RelativeSide.TOP, RelativeSide.FRONT};
    }

    public long usage() {
        return (long) Math.pow(0.5, upgradeComponent.getUpgrades(Upgrade.ENERGY)) * MekanismConfig.usage.chemicalInfuser.getAsLong();
    }

    @SuppressWarnings("null")
    public Mixing recipe() {
        if (level == null) return null;
        if (m_in1.isEmpty()) return null;
        FluidStack stack1 = m_in1.getFluid();
        FluidStack stack2 = m_in2.getFluid();
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.MIXING.type())) {
            Mixing recipe = r.value();
            if (recipe.test(new BiFluidStackInput(stack1, stack2))) return recipe;
        }
        return null;
    }

    public boolean canFunction() {
        var r = recipe();
        if (r == null) return false;
        if (m_in1.isEmpty()) return false;
        int required1 = r.in1_amount();
        if (m_in1.getFluidAmount() < required1) return false;
        if (m_in2.isEmpty()) return false;
        int required2 = r.in2_amount();
        if (m_in2.getFluidAmount() < required2) return false;
        if (!m_out.isEmpty()) {
            if (!m_out.getFluid().getFluid().equals(r.out().getFluid())) return false;
            if (m_out.getNeeded() < r.out_amount()) return false;
        }
        if (energyContainer.getEnergy() < usage()) return false;
        return true;
    }

    protected void function() {
        if (canFunction()) {
            var r = recipe();
            m_in1.shrinkStack(r.in1_amount(), Action.EXECUTE);
            m_in2.shrinkStack(r.in2_amount(), Action.EXECUTE);
            m_out.insert(r.out(), Action.EXECUTE, AutomationType.INTERNAL);
            energyContainer.extract(usage(), Action.EXECUTE, AutomationType.INTERNAL);
        }
    }

    @Override 
    public boolean onUpdateServer() {
        setActive(canFunction());
        if (canFunction()) {
            int process_times = upgradeComponent.getUpgrades(Upgrade.SPEED);
            for (int i = 0; i < Math.pow(2, process_times); ++i) {
                function();
            }
        }
        return super.onUpdateServer();
    }
    
}
