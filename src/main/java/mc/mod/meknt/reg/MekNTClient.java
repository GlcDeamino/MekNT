package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.client.gui.GUIArcFurnace;
import mc.mod.meknt.client.gui.GUICVDChamber;
import mc.mod.meknt.client.gui.GUICentrifuge;
import mc.mod.meknt.client.gui.GUICombustionChamber;
import mc.mod.meknt.client.gui.GUICompressor;
import mc.mod.meknt.client.gui.GUIElectrolyzer;
import mc.mod.meknt.client.gui.GUIMelter;
import mc.mod.meknt.client.gui.GUIMixer;
import mc.mod.meknt.client.gui.GUIRTG;
import mc.mod.meknt.client.gui.GUIRadioactiveTank;
import mc.mod.meknt.client.gui.icf.GUIICF;
import mc.mod.meknt.client.gui.mcf.GUIMCF;
import mc.mod.meknt.client.item.ICFPelletColor;
import mc.mod.meknt.client.model.MCFCoreBakedModel;
import mc.mod.meknt.client.render.entity.NukeRenderer;
import mc.mod.meknt.client.render.mb.RenderICF;
import mekanism.client.ClientRegistration;
import mekanism.client.ClientRegistrationUtil;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

@EventBusSubscriber(modid = MekNT.MODID, value = Dist.CLIENT)
public class MekNTClient {
    @SuppressWarnings("null")
    @SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(MekNTFluid.HE_L.src().value(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(MekNTFluid.HE_L.flow().value(), RenderType.translucent());
        });
        ClientRegistration.addCustomModel(MekNTBlock.MCF_CORE, (orig, evt) -> new MCFCoreBakedModel(orig));
    }

    @SubscribeEvent
    public static void regItemColor(RegisterColorHandlersEvent.Item event) {
        event.register(new ICFPelletColor(), MekNTItem.ICF_PELLET.get());
    }

    @SuppressWarnings("Convert2MethodRef")
    @SubscribeEvent
    public static void regScreen(RegisterMenuScreensEvent event) {
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.RTG, GUIRTG::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.ICF, GUIICF::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.MCF, GUIMCF::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.ARC_FURNACE, GUIArcFurnace::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.COMPRESSOR, GUICompressor::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.COMBUSTION_CHAMBER, GUICombustionChamber::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.ELECTROLYZER, GUIElectrolyzer::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.CENTRIFUGE, GUICentrifuge::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.CVD_CHAMBER, GUICVDChamber::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.MELTER, GUIMelter::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.MIXER, GUIMixer::new);
        ClientRegistrationUtil.registerScreen(event, MekNTContainer.RADIOACTIVE_TANK, GUIRadioactiveTank::new);
    }

    @SuppressWarnings("null")
    @SubscribeEvent
    public static void regRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MekNTTile.ICF_CASING.get(), RenderICF::new);
        event.registerEntityRenderer(MekNTEntity.NUKE.get(), NukeRenderer::new);
    }

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onStitch(TextureAtlasStitchedEvent event) {
        if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
            return;
        }
    }

}
