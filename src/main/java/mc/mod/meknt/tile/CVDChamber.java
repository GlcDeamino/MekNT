package mc.mod.meknt.tile;

import java.util.List;
import javax.annotation.Nullable;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.input.VaporDepositionInput;
import mc.mod.meknt.recipe.type.VaporDeposition;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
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
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.ChemicalSlotInfo;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CVDChamber extends Processor<CVDChamber> {

    @ContainerSync
    public BasicChemicalTank chemIn1;
    @ContainerSync
    public BasicChemicalTank chemIn2;
    @ContainerSync
    public InputInventorySlot itemIn3;
    @ContainerSync
    public BasicChemicalTank chemExhaust;

    @ContainerSync
    public int progress = 0;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getSolidOutput", docPlaceholder = "solid deposit output")
    public OutputInventorySlot solidOutputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getEnergyItem", docPlaceholder = "energy slot")
    EnergyInventorySlot energySlot;

    @SyntheticComputerMethod(getter = "getExhaustDumpingMode")
    public TileEntityChemicalTank.GasMode dumpExhaust;

    private long recipeBaseEnergy = 0L;
    private long clientEnergyUsed = 0L;
    private int baselineMaxOperations = 1;

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT
    );
    public static final int PROGRESS_MAX = 256;

    public CVDChamber(BlockPos pos, BlockState state) {
        super(MekNTBlock.CVD_CHAMBER, pos, state, TRACKED_ERROR_TYPES);
        dumpExhaust = TileEntityChemicalTank.GasMode.IDLE;

        ConfigInfo gasConfig = configComponent.getConfig(TransmissionType.CHEMICAL);
        if (gasConfig != null) {
            gasConfig.addSlotInfo(DataType.INPUT_1, new ChemicalSlotInfo(true, false, chemIn1));
            gasConfig.addSlotInfo(DataType.INPUT_2, new ChemicalSlotInfo(true, false, chemIn2));
            gasConfig.addSlotInfo(DataType.OUTPUT, new ChemicalSlotInfo(false, true, chemExhaust));
        }
        configComponent.setupInputConfig(TransmissionType.CHEMICAL, chemIn1);
        configComponent.setupInputConfig(TransmissionType.CHEMICAL, chemIn2);

        ConfigInfo itemConfig = configComponent.getConfig(TransmissionType.ITEM);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.INPUT, new InventorySlotInfo(true, false, itemIn3));
            itemConfig.addSlotInfo(DataType.OUTPUT, new InventorySlotInfo(false, true, solidOutputSlot));
            itemConfig.addSlotInfo(DataType.ENERGY, new InventorySlotInfo(true, true, energySlot));
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM, TransmissionType.CHEMICAL)
                .setCanTankEject(tank -> {
                    if (tank == chemExhaust) {
                        return dumpExhaust != TileEntityChemicalTank.GasMode.DUMPING;
                    }
                    return true;
                });
    }

    @SuppressWarnings("null")
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        ChemicalTankHelper b = ChemicalTankHelper.forSideWithConfig(this);
        b.addTank(chemIn1 = new InChemTank<>(Supply.const_long(32000L), listener, MekNTRecipe.VAPOR_DEPOSITION.type(), r -> r.in1()));
        b.addTank(chemIn2 = new InChemTank<>(Supply.const_long(32000L), listener, MekNTRecipe.VAPOR_DEPOSITION.type(), r -> r.in2()));
        b.addTank(chemExhaust = new OutChemTank(Supply.const_long(32000L), listener));
        return b.build();
    }

    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        builder.addSlot(itemIn3 = InputInventorySlot.at(listener, 52, 35));
        builder.addSlot(solidOutputSlot = OutputInventorySlot.at(listener, 100, 35));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 143, 35));
        itemIn3.setSlotType(ContainerSlotType.INPUT);
        solidOutputSlot.setSlotType(ContainerSlotType.OUTPUT);
        return builder.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK, RelativeSide.BOTTOM, RelativeSide.LEFT, RelativeSide.RIGHT,
                RelativeSide.TOP, RelativeSide.FRONT};
    }

    @SuppressWarnings("null")
    @Nullable
    public VaporDeposition getRecipe() {
        if (level == null) return null;
        var chem1 = chemIn1.getStack();
        var chem2 = chemIn2.getStack();
        var item3 = itemIn3.getStack();
        for (var h : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.VAPOR_DEPOSITION.type())) {
            VaporDeposition r = h.value();
            if (r.test(new VaporDepositionInput(chem1, chem2, item3))) {
                return r;
            }
        }
        return null;
    }

    public boolean canFunction(VaporDeposition r) {
        if (r == null) return false;
        if (energyContainer.getEnergy() < 160) return false;
        if (r.in1_amount() > chemIn1.getStored()) return false;
        if (r.in2_amount() != 0 && r.in2_amount() > chemIn2.getStored()) return false;
        if (r.in3_amount() != 0 && r.in3_amount() > itemIn3.getCount()) return false;

        // 尾气化学输出检查
        if (r.out_chem() != null) {
            if (!chemExhaust.isEmpty() && (chemExhaust.getNeeded() < r.out_chem_amount() || !chemExhaust.getStack().getChemical().equals(r.out_chem().getChemical()))) {
                return false;
            }
        }
        // 固体产物检查
        if (!solidOutputSlot.isEmpty() && ((solidOutputSlot.getStack().getMaxStackSize() - solidOutputSlot.getCount()) < r.out_solid_amount() || !solidOutputSlot.getStack().getItem().equals(r.out_solid().getItem()))) {
            return false;
        }
        return true;
    }

    private boolean function(VaporDeposition recipe) {
        if (!canFunction(recipe)) return false;

        if (++progress >= PROGRESS_MAX) {
            // 消耗两路输入
            chemIn1.extract(recipe.in1_amount(), Action.EXECUTE, AutomationType.INTERNAL);
            chemIn2.extract(recipe.in2_amount(), Action.EXECUTE, AutomationType.INTERNAL);
            itemIn3.extractItem(recipe.in3_amount(), Action.EXECUTE, AutomationType.INTERNAL);

            // 产出固体
            solidOutputSlot.insertItem(recipe.out_solid(), Action.EXECUTE, AutomationType.INTERNAL);
            // 产出尾气
            if (recipe.out_chem() != null) {
                chemExhaust.insert(recipe.out_chem(), Action.EXECUTE, AutomationType.INTERNAL);
            }
            progress = 0;
        }
        // 扣能量
        energyContainer.extract(160, Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean func = false;
        VaporDeposition recipe = getRecipe();
        if (recipe != null) {
            recipeBaseEnergy = 160;
        } else {
            recipeBaseEnergy = 0L;
        }

        long totalEnergyThisTick = 0;
        for (int i = 0; i < baselineMaxOperations; i++) {
            if (recipe == null) break;
            if (function(recipe)) {
                func = true;
                totalEnergyThisTick += 160;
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
