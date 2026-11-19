package mc.mod.meknt.tile.icf;

import java.util.Collections;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.icf.ICFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCasing;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ICFCasing extends FusionCasing<ICFData> {

    public ICFCasing(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_CASING, pos, state);
    }

    public ICFCasing(Holder<Block> block, BlockPos pos, BlockState state) {
        super(block, pos, state);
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

    @ContainerSync(
        getter = "getPelletStack"
    )
    private ItemStack syncedPellet = ItemStack.EMPTY;

    @ContainerSync(
        getter = "getIgnitionTemp"
    )
    private long ignitionTemp = 0;

    @ContainerSync(
        getter = "getCurrentTemp"
    )
    private long currentTemp = 0;

    @ContainerSync (
        getter = "getOutTank"
    )
    private IChemicalTank outTank;

    public IChemicalTank getOutTank() {
        var mb = getMultiblock();
        if (mb == null) return null;
        return mb.outTank;
    }

    public IChemicalTank syncedOutTank() {
        return outTank;
    }

    public ItemStack getPelletStack() {
        var mb = getMultiblock();
        if (mb == null)
            return ItemStack.EMPTY;
        if (mb.getPelletQueue().size() == 0)
            return ItemStack.EMPTY;
        if (mb.getPelletQueue().get(0) == null)
            return ItemStack.EMPTY;
        ItemStack stack = mb.getPelletQueue().get(0).copy();
        return stack;
    }

    public ItemStack getSyncedPellet() {
        return syncedPellet;
    }

    public long getIgnitionTemp() {
        var mb = getMultiblock();
        if (mb == null) return 0;
        var recipe = mb.recipe();
        if (recipe == null) return 0;
        return recipe.ignition_temp;
    }

    public long syncedIgnitionTemp() {
        return ignitionTemp;
    }

    public long getCurrentTemp() {
        var mb = getMultiblock();
        if (mb == null) return 0;
        return (long) mb.getPlasmaTemp();
    }

    public long syncedCurrentTemp() {
        return currentTemp;
    }

}
