package mc.mod.meknt.mb.pwr;

import mc.mod.meknt.mb.abc.FissionCache;


public class PWRCache extends FissionCache<PWRData> {

    @Override
    protected boolean meltdownCapable() {
        return true;
    }
}
