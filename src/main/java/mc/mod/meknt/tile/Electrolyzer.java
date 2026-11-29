package mc.mod.meknt.tile;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.InFluidTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.OutFluidTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.type.Electrolysis;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.ChemicalSlotInfo;
import mekanism.common.tile.component.config.slot.FluidSlotInfo;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.fluids.FluidStack;

public class Electrolyzer extends Processor<Electrolyzer> {
    public BasicChemicalTank inChem;
    public BasicFluidTank inFluid;
    public BasicChemicalTank left;
    public BasicChemicalTank right;
    public BasicFluidTank fluidOut;

    private long recipeBaseEnergy = 32000L;
    private long clientEnergyUsed = 0L;
    private int baselineMaxOperations = 1;

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);

    @SyntheticComputerMethod(getter = "getLeftOutputDumpingMode")
    public TileEntityChemicalTank.GasMode dumpLeft;
    @SyntheticComputerMethod(getter = "getRightOutputDumpingMode")
    public TileEntityChemicalTank.GasMode dumpRight;

    protected List<BlockCapabilityCache<IChemicalHandler, Direction>> push_l = Collections.emptyList();
    protected List<BlockCapabilityCache<IChemicalHandler, Direction>> push_r = Collections.emptyList();

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getInputItem", docPlaceholder = "input item slot")
    ChemicalInventorySlot chemicalSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getLeftOutputItem", docPlaceholder = "left output item")
    ChemicalInventorySlot leftOutputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getRightOutputItem", docPlaceholder = "right output item")
    ChemicalInventorySlot rightOutputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getEnergyItem", docPlaceholder = "energy slot")
    EnergyInventorySlot energySlot;

    public Electrolyzer(BlockPos pos, BlockState state) {
        super(MekNTBlock.ELECTROLYZER, pos, state, TRACKED_ERROR_TYPES);
        this.dumpLeft = TileEntityChemicalTank.GasMode.IDLE;
        this.dumpRight = TileEntityChemicalTank.GasMode.IDLE;

        ConfigInfo itemConfig = configComponent.getConfig(TransmissionType.ITEM);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.INPUT, new InventorySlotInfo(true, true, chemicalSlot));
            itemConfig.addSlotInfo(DataType.OUTPUT_1, new InventorySlotInfo(true, true, leftOutputSlot));
            itemConfig.addSlotInfo(DataType.OUTPUT_2, new InventorySlotInfo(true, true, rightOutputSlot));
            itemConfig.addSlotInfo(DataType.INPUT_OUTPUT,
                    new InventorySlotInfo(true, true, chemicalSlot, leftOutputSlot, rightOutputSlot));
            itemConfig.addSlotInfo(DataType.ENERGY, new InventorySlotInfo(true, true, energySlot));
        }

        ConfigInfo gasConfig = configComponent.getConfig(TransmissionType.CHEMICAL);
        if (gasConfig != null) {
            gasConfig.addSlotInfo(DataType.INPUT, new ChemicalSlotInfo(true, false, inChem));
            gasConfig.addSlotInfo(DataType.OUTPUT_1, new ChemicalSlotInfo(false, true, left));
            gasConfig.addSlotInfo(DataType.OUTPUT_2, new ChemicalSlotInfo(false, true, right));
        }
        configComponent.setupInputConfig(TransmissionType.CHEMICAL, inChem);

        ConfigInfo fluidConfig = configComponent.getConfig(TransmissionType.FLUID);
        if (fluidConfig != null) {
            fluidConfig.addSlotInfo(DataType.INPUT, new FluidSlotInfo(true, false, inFluid));
            fluidConfig.addSlotInfo(DataType.OUTPUT_1, new FluidSlotInfo(false, true, fluidOut));
        }
        configComponent.setupInputConfig(TransmissionType.FLUID, inFluid);

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent,
                TransmissionType.ITEM,
                TransmissionType.CHEMICAL,
                TransmissionType.FLUID)
                .setCanTankEject(tank -> {
                    if (tank == left) {
                        return dumpLeft != TileEntityChemicalTank.GasMode.DUMPING;
                    } else if (tank == right) {
                        return dumpRight != TileEntityChemicalTank.GasMode.DUMPING;
                    }
                    return true;
                });
    }

    @SuppressWarnings("null")
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSideWithConfig(this);
        b.addTank(inChem = new InChemTank<>(Supply.const_long(2400L), l, MekNTRecipe.ELECTROLYSIS.type(),
                r -> r.in_chem()));
        b.addTank(left = new OutChemTank(Supply.const_long(2400L), l));
        b.addTank(right = new OutChemTank(Supply.const_long(2400L), l));
        return b.build();
    }

    @SuppressWarnings("null")
    @Override
    public IFluidTankHolder getInitialFluidTanks(IContentsListener l) {
        FluidTankHelper b = FluidTankHelper.forSideWithConfig(this);
        b.addTank(inFluid = new InFluidTank<>(Supply.const_int(2400), l, MekNTRecipe.ELECTROLYSIS.type(),
                r -> r.in_fluid()));
        b.addTank(fluidOut = new OutFluidTank(Supply.const_int(2400), l));
        return b.build();
    }

    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        builder.addSlot(chemicalSlot = ChemicalInventorySlot.fill(inChem, listener, 26, 35));
        builder.addSlot(leftOutputSlot = ChemicalInventorySlot.drain(left, listener, 59, 52));
        builder.addSlot(rightOutputSlot = ChemicalInventorySlot.drain(right, listener, 101, 52));
        builder.addSlot(
                energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 143, 35));
        chemicalSlot.setSlotType(ContainerSlotType.INPUT);
        leftOutputSlot.setSlotType(ContainerSlotType.OUTPUT);
        rightOutputSlot.setSlotType(ContainerSlotType.OUTPUT);
        return builder.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[] { RelativeSide.BACK, RelativeSide.BOTTOM, RelativeSide.LEFT, RelativeSide.RIGHT,
                RelativeSide.TOP, RelativeSide.FRONT };
    }

    @SuppressWarnings("null")
    @Nullable
    public Electrolysis getRecipe() {
        var chemStack = inChem.getStack();
        var fluidStack = inFluid.getFluid();

        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.ELECTROLYSIS.type())) {
            var recipe = r.value();
            if (!recipe.validInput())
                continue;

            // 化学输入匹配
            if (recipe.in_chem() != null) {
                var req = recipe.in_chem();
                if (req.test(chemStack)) {
                    return recipe;
                }
            }
            // 流体输入匹配
            if (recipe.in_fluid() != null) {
                var req = recipe.in_fluid();
                if (req.test(fluidStack)) {
                    return recipe;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("null")
    @Override
    public boolean canFunction() {
        if (!super.canFunction())
            return false;
        Electrolysis r = getRecipe();
        if (r == null)
            return false;
        if (getEnergyContainer().getEnergy() < r.energy)
            return false;

        if (r.in_chem() != null) {
            if (r.in_chem_amount() > inChem.getStored())
                return false;
        } else if (r.in_fluid() != null) {
            if (r.in_fluid_amount() > inFluid.getFluidAmount())
                return false;
        }

        if (r.left() != null) {
            if (r.left().getAmount() > left.getNeeded())
                return false;
            if (!left.isEmpty() && left.getStack().getChemical() != r.left().getChemical())
                return false;
        }
        if (r.right() != null) {
            if (r.right().getAmount() > right.getNeeded())
                return false;
            if (!right.isEmpty() && right.getStack().getChemical() != r.right().getChemical())
                return false;
        }
        if (r.out_fluid() != null) {
            var need = r.out_fluid();
            int free = fluidOut.getCapacity() - fluidOut.getFluidAmount();
            if (need.getAmount() > free)
                return false;
            if (!fluidOut.isEmpty() && !FluidStack.isSameFluid(fluidOut.getFluid(), need))
                return false;
        }
        return true;
    }

    private boolean function(Electrolysis recipe) {
        if (!canFunction())
            return false;

        if (recipe.in_chem() != null) {
            inChem.extract(recipe.in_chem_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        } else if (recipe.in_fluid() != null) {
            inFluid.extract(recipe.in_fluid_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        }

        if (recipe.left() != null) {
            left.insert(recipe.left(), Action.EXECUTE, AutomationType.INTERNAL);
        }
        if (recipe.right() != null) {
            right.insert(recipe.right(), Action.EXECUTE, AutomationType.INTERNAL);
        }
        if (recipe.out_fluid() != null) {
            fluidOut.insert(recipe.out_fluid(), Action.EXECUTE, AutomationType.INTERNAL);
        }

        getEnergyContainer().extract(recipe.energy, Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean func = false;
        Electrolysis recipe = getRecipe();
        if (recipe != null) {
            recipeBaseEnergy = recipe.energy;
        } else {
            recipeBaseEnergy = 32000L;
        }

        long totalEnergyThisTick = 0;
        for (int i = 0; i < baselineMaxOperations; i++) {
            if (recipe == null)
                break;
            if (function(recipe)) {
                func = true;
                totalEnergyThisTick += recipe.energy;
            } else {
                break;
            }
        }
        clientEnergyUsed = totalEnergyThisTick;
        setActive(func);

        return super.onUpdateServer();
    }

    @Override
    public void recalculateUpgrades(Upgrade upgrade) {
        super.recalculateUpgrades(upgrade);
        if (upgrade == Upgrade.SPEED) {
            baselineMaxOperations = 1 << upgradeComponent.getUpgrades(Upgrade.SPEED);
        }
    }

    public long getEnergyUsed() {
        return clientEnergyUsed;
    }

    public long getRecipeBaseEnergy() {
        return recipeBaseEnergy;
    }
}
