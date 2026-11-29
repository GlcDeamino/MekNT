package mc.mod.meknt.client.render.mb;

import mc.mod.meknt.mb.msr.MSRData;
import mc.mod.meknt.tile.msr.MSRCasing;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;

public class RenderMSR extends RenderFission<MSRData, MSRCasing> {

    public RenderMSR(Context context) {
        super(context);
    }

}
