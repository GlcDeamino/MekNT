package mc.mod.meknt.tile;

import java.util.List;

import mc.mod.meknt.recipe.type.Melting;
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
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.config.MekanismConfig;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.FluidSlotInfo;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

public class Melter extends Processor<Melter> {

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);

    public static final int PROGRESS_MAX = 256;

    @ContainerSync 
    private InputInventorySlot m_in;
    @ContainerSync 
    private BasicFluidTank m_out;
    @ContainerSync 
    private int m_progress;

    public InputInventorySlot in() { return m_in; }
    public BasicFluidTank out() { return m_out; }

    public Melter(BlockPos pos, BlockState state) {
        super(MekNTBlock.MELTER, pos, state, TRACKED_ERROR_TYPES);

        ConfigInfo itemCfg = configComponent.getConfig(TransmissionType.ITEM);
        if (itemCfg != null) {
            itemCfg.addSlotInfo(DataType.INPUT, new InventorySlotInfo(true, false, m_in));
        }

        ConfigInfo fluidCfg = configComponent.getConfig(TransmissionType.FLUID);
        if (fluidCfg != null) {
            fluidCfg.addSlotInfo(DataType.OUTPUT, new FluidSlotInfo(false, true, m_out));
        }
    }

    @Override 
    public IInventorySlotHolder getInitialInventory(IContentsListener l) {
        InventorySlotHelper b = InventorySlotHelper.forSide(facingSupplier);
        m_in = b.addSlot(InputInventorySlot.at(l, 26, 36));
        return b.build();
    }

    @Override 
    public IFluidTankHolder getInitialFluidTanks(IContentsListener l) {
        FluidTankHelper b = FluidTankHelper.forSide(facingSupplier);
        m_out = b.addTank(VariableCapacityFluidTank.create(24000, l));
        return b.build();
    }

    @SuppressWarnings("null")
    public Melting recipe() {
        if (level == null) return null;
        if (m_in.isEmpty()) return null;
        ItemStack stack = m_in.getStack();
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.MELTING.type())) {
            Melting recipe = r.value();
            if (recipe.test(new SingleRecipeInput(stack))) return recipe;
        }
        return null;
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK, RelativeSide.BOTTOM, RelativeSide.LEFT, RelativeSide.RIGHT,
                RelativeSide.TOP, RelativeSide.FRONT};
    }

    public boolean canFunction() {
        var r = recipe();
        if (r == null) return false;
        if (m_in.isEmpty()) return false;
        int required = r.in_amount();
        if (m_in.getCount() < required) return false;
        if (!m_out.isEmpty()) {
            if (!m_out.getFluid().getFluid().equals(r.out().getFluid())) return false;
            if (m_out.getNeeded() < r.out_amount()) return false;
        }
        if (energyContainer.getEnergy() < usage()) return false;
        return true;
    }

    public int progress() {
        return m_progress;
    }

    public long usage() {
        return (long) Math.pow(0.5, upgradeComponent.getUpgrades(Upgrade.ENERGY)) * MekanismConfig.usage.energizedSmelter.getAsLong();
    }

    protected void function() {
        if (canFunction()) {
            var r = recipe();
            if (++m_progress >= PROGRESS_MAX) {
                m_in.shrinkStack(r.in_amount(), Action.EXECUTE);
                m_out.insert(r.out(), Action.EXECUTE, AutomationType.INTERNAL);
                m_progress = 0;
            }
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
