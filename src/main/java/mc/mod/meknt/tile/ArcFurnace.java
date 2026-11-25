package mc.mod.meknt.tile;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.base.EChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.ArcfProcess;
import mc.mod.meknt.recipe.ArcfRecipeAutoLoader;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.config.MekanismConfig;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.tile.interfaces.IHasVisualization;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

// TODO: 完善绑定方块的 IO
public class ArcFurnace extends TileEntityMekanism implements IBoundingBlock, IHasVisualization {

    private boolean clientRendering = false;

    @ContainerSync 
    public InputInventorySlot[] ins;
    @ContainerSync 
    public OutputInventorySlot[] outs;
    @ContainerSync 
    public int[] progresses;
    @ContainerSync 
    public boolean[] has_recipes;
    @ContainerSync 
    public EChemTank extra;
    @ContainerSync 
    public MachineEnergyContainer<ArcFurnace> energy;

    private final long usage = MekanismConfig.usage.energizedSmelter.get();
    
    public static final int PROGRESS_MAX = 256;

    public ArcFurnace(BlockPos pos, BlockState state) {
        super(MekNTBlock.ARC_FURNACE, pos, state);
        progresses = new int[27];
        for (int i = 0; i < progresses.length; ++i) {
            progresses[i] = 0;
        }
        has_recipes = new boolean[27];
    }

    @Override 
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSide(Supply.null_s());
        b.addTank(extra = new EChemTank(Supply.const_long(ticker), l));
        return b.build();
    }

    @Override 
    public IInventorySlotHolder getInitialInventory(IContentsListener l) {
        InventorySlotHelper b = InventorySlotHelper.forSide(Supply.null_s());
        ins = new InputInventorySlot[27];
        for (int x = 0; x < 9; ++x)
        for (int y = 0; y < 3; ++y) {
            int idx = x + 9 * y;
            b.addSlot(ins[idx] = InputInventorySlot.at(l, x * 18 + 8, y * 18 + 17))
            .tracksWarnings(slot -> slot.warning(WarningType.INPUT_DOESNT_PRODUCE_OUTPUT, () -> !(has_recipes[idx] || ins[idx].isEmpty())));
        }
        outs = new OutputInventorySlot[27];
        for (int x = 0; x < 9; ++x) 
        for (int y = 0; y < 3; ++y) {
            b.addSlot(outs[x + 9 * y] = OutputInventorySlot.at(l, x * 18 + 8, y * 18 + 97));
        }
        return b.build();
    }

    @Override 
    public IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSide(facingSupplier);
        builder.addContainer(energy = MachineEnergyContainer.input(this, listener),
                new RelativeSide[] {RelativeSide.LEFT, RelativeSide.RIGHT});
        return builder.build();
    }

    @Override
    public boolean isClientRendering() {
        return clientRendering;
    }

    @Override
    public void toggleClientRendering() {
        this.clientRendering = !clientRendering;
    }

    private ArcfProcess getRecipe(int idx) {
        if (level == null) return null;
        for (var r : ArcfRecipeAutoLoader.ARCF_BLAST_RECIPES) {
            if (r.test(ins[idx].getStack())) {
                var ost = outs[idx].getStack();
                if ((r.out_amount() < (ost.getMaxStackSize() - ost.getCount())) && r.out_item().equals(ost.getItem())) {
                    return r;
                } else if (outs[idx].isEmpty()) {
                    return r;
                }
            }
        }
        return null;
    }

    @Override 
    public boolean canFunction() {
        return this.extra.getStored() > 1 && this.energy.getEnergy() > this.usage;
    }

    @Override 
    public boolean onUpdateServer() {
        if (has_recipes == null) has_recipes = new boolean[27];
        if (progresses == null) {
            progresses = new int[27];
            for (int i = 0; i < 27; ++i) progresses[i] = 0;
        }
        if (canFunction()) {
            boolean active = false;
            for (int i = 0; i < 27; ++i) {
                var r = getRecipe(i);
                if (r != null) {
                    MekNT.LOGGER.debug("idx: {}, prog: {}, recipe: {}", i, progresses[i], r);
                    progresses[i] += Math.pow(2, upgradeComponent.getUpgrades(Upgrade.SPEED));
                    if (progresses[i] >= PROGRESS_MAX) {
                        progresses[i] = 0;
                        if (outs[i].isEmpty()) {
                            outs[i].setStack(r.out());
                        } else {
                            outs[i].growStack(r.out_amount(), Action.EXECUTE);
                        }
                        ins[i].shrinkStack(r.in_amount(), Action.EXECUTE);
                    }
                    has_recipes[i] = true;
                    active = true;
                } else {
                    has_recipes[i] = false;
                }
                if (ins[i].isEmpty()) progresses[i] = 0;
            }
            setActive(active);
            if (active) {
                extra.shrinkStack(1, Action.EXECUTE);
                energy.extract(usage * upgradeComponent.getUpgrades(Upgrade.SPEED), Action.EXECUTE, AutomationType.INTERNAL);
            }
        } else {
            setActive(false);
        }
        return super.onUpdateServer();
    }
}
