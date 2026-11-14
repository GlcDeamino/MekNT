package mc.mod.meknt.tile.icf;

import java.util.Collections;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.icf.ICFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrFusionPortMode.FusionPortMode;
import mekanism.api.IContentsListener;
import mekanism.api.lasers.ILaserReceptor;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class ICFFocusMatrix extends FusionCasing<ICFData> implements ILaserReceptor {

    public ICFFocusMatrix(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_FOCUS_MATRIX, pos, state);
    }

    @Override
    public void receiveLaserEnergy(long energy) {
        ICFData multiblock = getMultiblock();
        if (multiblock.isFormed()) {
            multiblock.addTemperatureFromEnergyInput(energy);
        }
    }

    @Override
    public InteractionResult onRightClick(Player player) {
        if (!isRemote() && player.isCreative()) {
            ICFData multiblock = getMultiblock();
            if (multiblock.isFormed()) {
                multiblock.setPlasmaTemp(1e9);
                return InteractionResult.sidedSuccess(isRemote());
            }
        }
        return super.onRightClick(player);
    }

    @Override
    public boolean canLasersDig() {
        return false;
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