package mc.mod.meknt.mb.msr;

import mc.mod.meknt.mb.abc.FissionCache;


public class MSRCache extends FissionCache<MSRData> {

    @Override
    protected boolean meltdownCapable() {
        return false;
    }
}
