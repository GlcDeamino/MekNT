package mc.mod.meknt.tile;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import mc.mod.meknt.base.IChemTank;
import mc.mod.meknt.base.OChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.Electrolysis;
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
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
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
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.ChemicalSlotInfo;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

public class GasElectrolyzer extends Processor<GasElectrolyzer> {
    public BasicChemicalTank in;
    public BasicChemicalTank left;
    public BasicChemicalTank right;

    private long recipeBaseEnergy = 32000L;
    private long clientEnergyUsed = 0L;
    private int baselineMaxOperations = 1;

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT
    );

    @SyntheticComputerMethod(getter = "getLeftOutputDumpingMode")
    public TileEntityChemicalTank.GasMode dumpLeft;
    @SyntheticComputerMethod(getter = "getRightOutputDumpingMode")
    public TileEntityChemicalTank.GasMode dumpRight;

    protected List<BlockCapabilityCache<IChemicalHandler, Direction>> push_l = Collections.emptyList();
    protected List<BlockCapabilityCache<IChemicalHandler, Direction>> push_r = Collections.emptyList();

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getInputItem", docPlaceholder = "input item slot")
    ChemicalInventorySlot chemicalSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getLeftOutputItem", docPlaceholder = "left output item slot")
    ChemicalInventorySlot leftOutputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getRightOutputItem", docPlaceholder = "right output item slot")
    ChemicalInventorySlot rightOutputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getEnergyItem", docPlaceholder = "energy slot")
    EnergyInventorySlot energySlot;

    public GasElectrolyzer(BlockPos pos, BlockState state) {
        super(MekNTBlock.GAS_ELECTROLYZER, pos, state, TRACKED_ERROR_TYPES);
        this.dumpLeft = GasMode.IDLE;
        this.dumpRight = GasMode.IDLE;

        ConfigInfo itemConfig = configComponent.getConfig(TransmissionType.ITEM);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.INPUT, new InventorySlotInfo(true, true, chemicalSlot));
            itemConfig.addSlotInfo(DataType.OUTPUT_1, new InventorySlotInfo(true, true, leftOutputSlot));
            itemConfig.addSlotInfo(DataType.OUTPUT_2, new InventorySlotInfo(true, true, rightOutputSlot));
            itemConfig.addSlotInfo(DataType.INPUT_OUTPUT, new InventorySlotInfo(true, true, chemicalSlot, leftOutputSlot, rightOutputSlot));
            itemConfig.addSlotInfo(DataType.ENERGY, new InventorySlotInfo(true, true, energySlot));
        }

        // 化学侧配置：交给config管理，支持侧面UI切换
        ConfigInfo gasConfig = configComponent.getConfig(TransmissionType.CHEMICAL);
        if (gasConfig != null) {
            gasConfig.addSlotInfo(DataType.INPUT, new ChemicalSlotInfo(true, false, in));
            gasConfig.addSlotInfo(DataType.OUTPUT_1, new ChemicalSlotInfo(false, true, left));
            gasConfig.addSlotInfo(DataType.OUTPUT_2, new ChemicalSlotInfo(false, true, right));
        }
        // 新机放置默认正面为INPUT，对标原版电解分离器
        configComponent.setupInputConfig(TransmissionType.CHEMICAL, in);
        configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM, TransmissionType.CHEMICAL)
                .setCanTankEject(tank -> {
                    if (tank == left) {
                        return dumpLeft != GasMode.DUMPING;
                    } else if (tank == right) {
                        return dumpRight != GasMode.DUMPING;
                    }
                    return true;
                });
    }

    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSideWithConfig(this);
        b.addTank(in = new IChemTank<>(Supply.const_long(2400L), l, MekNTRecipe.ELECTROLYSIS.type(), r -> r.in()));
        b.addTank(left = new OChemTank(Supply.const_long(2400L), l));
        b.addTank(right = new OChemTank(Supply.const_long(2400L), l));
        return b.build();
    }

    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        builder.addSlot(chemicalSlot = ChemicalInventorySlot.fill(in, listener, 26, 35));
        builder.addSlot(leftOutputSlot = ChemicalInventorySlot.drain(left, listener, 59, 52));
        builder.addSlot(rightOutputSlot = ChemicalInventorySlot.drain(right, listener, 101, 52));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 143, 35));
        chemicalSlot.setSlotType(ContainerSlotType.INPUT);
        leftOutputSlot.setSlotType(ContainerSlotType.OUTPUT);
        rightOutputSlot.setSlotType(ContainerSlotType.OUTPUT);
        return builder.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK};
    }

    @SuppressWarnings("null")
    @Nullable
    public Electrolysis getRecipe() {
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.ELECTROLYSIS.type())) {
            var recipe = r.value();
            if (recipe.in_chem().equals(in.getStack().getChemical())) {
                return recipe;
            }
        }
        return null;
    }

    @Override
    public boolean canFunction() {
        if (!super.canFunction())
            return false;
        Electrolysis r = getRecipe();
        if (r == null)
            return false;
        if (getEnergyContainer().getEnergy() < r.energy)
            return false;

        if (r.in_amount() > in.getStored())
            return false;
        if (r.left_amount() > left.getNeeded())
            return false;
        if (!(left.isEmpty() || r.left().getChemical() == left.getStack().getChemical()))
            return false;
        if (r.right_amount() > right.getNeeded())
            return false;
        return right.isEmpty() || r.right().getChemical() == right.getStack().getChemical();
    }

    private boolean function(Electrolysis recipe) {
        if (!canFunction())
            return false;
        in.extract(recipe.in_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        left.insert(recipe.left(), Action.EXECUTE, AutomationType.INTERNAL);
        right.insert(recipe.right(), Action.EXECUTE, AutomationType.INTERNAL);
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

        // 【重要】Mek原版是ejectorComponent自动推送，推荐直接用ejector，而不是自己写ChemicalUtil.emit
        // 如果你想保留自己emit，这里给你修正方向版本：
        /*
        if (!left.isEmpty()) {
            push_l = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level,
                    worldPosition.relative(getLeftSide()), getLeftSide().getOpposite()));
        }
        ChemicalUtil.emit(push_l, left);
        if (!right.isEmpty()) {
            push_r = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level,
                    worldPosition.relative(getRightSide()), getRightSide().getOpposite()));
        }
        ChemicalUtil.emit(push_r, right);
        */
        return super.onUpdateServer();
    }

    @Override
    public void recalculateUpgrades(Upgrade upgrade) {
        super.recalculateUpgrades(upgrade);
        if (upgrade == Upgrade.SPEED) {
            // 替换Math.pow，避免浮点精度bug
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
