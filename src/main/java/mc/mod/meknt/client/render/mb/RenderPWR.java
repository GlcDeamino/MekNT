package mc.mod.meknt.client.render.mb;

import mc.mod.meknt.mb.pwr.PWRData;
import mc.mod.meknt.tile.pwr.PWRCasing;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;

public class RenderPWR extends RenderFission<PWRData, PWRCasing> {

    public RenderPWR(Context context) {
        super(context);
    }

}
