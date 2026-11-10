package mc.mod.meknt.tile.pwr;

import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.pwr.PWRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionCasing;

public class PWRCasing extends FissionCasing<PWRData> {

   public PWRCasing(BlockPos pos, BlockState bs) {
      super((Holder<Block>) MekNTBlock.PWR_CASING, pos, bs);
   }

   public PWRCasing(Holder<Block> blockProvider, BlockPos pos, BlockState bs) {
      super(blockProvider, pos, bs);
   }

   @Override
   public MultiblockManager<PWRData> getManager() {
      return MekNT.PWR_MGR;
   }

   @Override
   public PWRData createMultiblock() {
      return new PWRData(this);
   }

}
