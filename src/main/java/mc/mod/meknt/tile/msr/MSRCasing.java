package mc.mod.meknt.tile.msr;

import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.msr.MSRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionCasing;

public class MSRCasing extends FissionCasing<MSRData> {

   public MSRCasing(BlockPos pos, BlockState bs) {
      super((Holder<Block>) MekNTBlock.MSR_CASING, pos, bs);
   }

   public MSRCasing(Holder<Block> blockProvider, BlockPos pos, BlockState bs) {
      super(blockProvider, pos, bs);
   }

   @Override
   public MultiblockManager<MSRData> getManager() {
      return MekNT.MSR_MGR;
   }

   @Override
   public MSRData createMultiblock() {
      return new MSRData(this);
   }

}
