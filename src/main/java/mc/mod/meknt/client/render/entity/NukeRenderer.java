package mc.mod.meknt.client.render.entity;

import mc.mod.meknt.entity.PrimedNuke;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.Nonnull;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

public class NukeRenderer extends EntityRenderer<PrimedNuke> {
    private final BlockRenderDispatcher blockRenderer;

    public NukeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.5F;
        this.blockRenderer = ctx.getBlockRenderDispatcher();
    }

    @Override
    @SuppressWarnings("null")
    public void render(@Nonnull PrimedNuke e, float pt, float tick,
                       PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0.0F, 0.5F, 0.0F);

        int fuse = e.getFuse();
        if ((float) fuse - tick + 1.0F < 10.0F) {
            float f = 1.0F - ((float) fuse - tick + 1.0F) / 10.0F;
            f = Mth.clamp(f, 0.0F, 1.0F);
            f *= f;
            f *= f;
            float scale = 1.0F + f * 0.3F;
            ps.scale(scale, scale, scale);
        }

        ps.mulPose(Axis.YP.rotationDegrees(-90.0F));
        ps.translate(-0.5F, -0.5F, 0.5F);
        ps.mulPose(Axis.YP.rotationDegrees(90.0F));

        TntMinecartRenderer.renderWhiteSolidBlock(
                this.blockRenderer,
                e.getBlockState(),
                ps, buf, light,
                fuse / 5 % 2 == 0
        );

        ps.popPose();
        super.render(e, pt, tick, ps, buf, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(@Nonnull PrimedNuke e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}