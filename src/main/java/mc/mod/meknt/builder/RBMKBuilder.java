package mc.mod.meknt.builder;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RBMKBuilder extends FissionBuilder {

    @Override
    protected BlockState getCasing() {
        return MekNTBlock.RBMK_CASING.defaultState();
    }
    
}
