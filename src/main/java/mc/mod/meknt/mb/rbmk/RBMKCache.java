package mc.mod.meknt.mb.rbmk;

import mc.mod.meknt.mb.abc.FissionCache;


public class RBMKCache extends FissionCache<RBMKData> {

    @Override
    protected boolean meltdownCapable() {
        return true;
    }
}
