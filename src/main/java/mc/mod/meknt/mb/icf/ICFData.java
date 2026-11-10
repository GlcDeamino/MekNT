package mc.mod.meknt.mb.icf;

import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.icf.ICFCasing;
import net.minecraft.world.level.Level;

public class ICFData extends FusionData<ICFCasing> {

    public ICFData(FusionCasing<?> tile) {
        super(tile);
    }

    @Override
    protected void kill(Level world) {
    }
    
}
