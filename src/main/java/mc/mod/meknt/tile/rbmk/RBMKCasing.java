package mc.mod.meknt.tile.rbmk;

import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.rbmk.RBMKData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionCasing;

public class RBMKCasing extends FissionCasing<RBMKData> {

   public RBMKCasing(BlockPos pos, BlockState bs) {
      super((Holder<Block>) MekNTBlock.RBMK_CASING, pos, bs);
   }

   public RBMKCasing(Holder<Block> blockProvider, BlockPos pos, BlockState bs) {
      super(blockProvider, pos, bs);
   }

   @Override
   public MultiblockManager<RBMKData> getManager() {
      return MekNT.RBMK_MGR;
   }

   @Override
   public RBMKData createMultiblock() {
      return new RBMKData(this);
   }

}
