package mc.mod.meknt.item;

import mc.mod.meknt.tile.RTGTile;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.generators.common.content.blocktype.Generator;

public class RTGItem extends ItemBlockTooltip<BlockTileModel<RTGTile, Generator<RTGTile>>> {

    public RTGItem(BlockTileModel<RTGTile, Generator<RTGTile>> block, Properties prop) {
        super(block, prop);
    }
    
}
