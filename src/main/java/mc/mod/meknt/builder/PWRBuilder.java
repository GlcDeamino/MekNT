package mc.mod.meknt.builder;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PWRBuilder extends FissionBuilder {

    @Override
    protected BlockState getCasing() {
        return MekNTBlock.PWR_CASING.defaultState();
    }
    
}
