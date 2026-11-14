package mc.mod.meknt.tile.icf;

import java.util.Collections;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.icf.ICFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCtrl;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ICFCtrl extends FusionCtrl<ICFData> {
    
    public ICFCtrl(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_CTRL, pos, state);
        delaySupplier = NO_DELAY;
    }

    @Override
    public ICFData createMultiblock() {
        return new ICFData(this);
    }

    @Override
    public MultiblockManager<ICFData> getManager() {
        return MekNT.ICF_MGR;
    }

    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        return side -> Collections.emptyList();
    }
}
