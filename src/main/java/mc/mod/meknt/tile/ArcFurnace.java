package mc.mod.meknt.tile;

import mc.mod.meknt.base.EChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.tile.interfaces.IHasVisualization;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ArcFurnace extends TileEntityMekanism implements IBoundingBlock, IHasVisualization {

    private boolean clientRendering = false;

    @ContainerSync 
    public InputInventorySlot[] ins;
    @ContainerSync 
    public OutputInventorySlot[] outs;
    @ContainerSync 
    public int[] progresses;
    @ContainerSync 
    public EChemTank extra;
    
    public static final int PROGRESS_MAX = 100;

    public ArcFurnace(BlockPos pos, BlockState state) {
        super(MekNTBlock.ARC_FURNACE, pos, state);
        progresses = new int[27];
        for (int i = 0; i < progresses.length; ++i) {
            progresses[i] = 0;
        }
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
            b.addSlot(ins[x + 9 * y] = InputInventorySlot.at(l, x * 18 + 8, y * 18 + 17));
        }
        outs = new OutputInventorySlot[27];
        for (int x = 0; x < 9; ++x) 
        for (int y = 0; y < 3; ++y) {
            b.addSlot(outs[x + 9 * y] = OutputInventorySlot.at(l, x * 18 + 8, y * 18 + 97));
        }
        return b.build();
    }

    @Override
    public boolean isClientRendering() {
        return clientRendering;
    }

    @Override
    public void toggleClientRendering() {
        this.clientRendering = !clientRendering;
    }

    @Override 
    public boolean onUpdateServer() {
        if (progresses == null) progresses = new int[27];
        return super.onUpdateServer();
    }
}
