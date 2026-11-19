package mc.mod.meknt.client.model;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.client.model.baked.ExtensionBakedModel.TransformedBakedModel;
import mekanism.client.render.lib.QuadTransformation;

import net.minecraft.client.resources.model.BakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

@NothingNullByDefault
public class MCFCoreBakedModel extends TransformedBakedModel<Void> {

    public MCFCoreBakedModel(BakedModel original) {
        super(original, QuadTransformation.translate(0, 1, 0));
    }

    @Nullable
    @Override
    protected QuadsKey<Void> createKey(QuadsKey<Void> key, ModelData data) {
        return super.createKey(key, data);
    }

    @Override
    protected MCFCoreBakedModel wrapModel(BakedModel model) {
        return new MCFCoreBakedModel(model);
    }
}
