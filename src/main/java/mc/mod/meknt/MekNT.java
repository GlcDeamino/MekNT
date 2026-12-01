package mc.mod.meknt;

import javax.annotation.Nonnull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import mc.mod.meknt.cfg.MekNTCfg;
import mc.mod.meknt.event.NuclearExplosion;
import mc.mod.meknt.holiday.HolidayManager;
import mc.mod.meknt.mb.icf.ICFCache;
import mc.mod.meknt.mb.icf.ICFData;
import mc.mod.meknt.mb.icf.ICFVali;
import mc.mod.meknt.mb.mcf.MCFCache;
import mc.mod.meknt.mb.mcf.MCFData;
import mc.mod.meknt.mb.mcf.MCFVali;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTChem;
import mc.mod.meknt.reg.MekNTContainer;
import mc.mod.meknt.reg.MekNTEntity;
import mc.mod.meknt.reg.MekNTFluid;
import mc.mod.meknt.reg.MekNTIcon;
import mc.mod.meknt.reg.MekNTItem;
import mc.mod.meknt.reg.MekNTParticle;
import mc.mod.meknt.reg.MekNTRecipe;
import mc.mod.meknt.reg.MekNTSound;
import mc.mod.meknt.reg.MekNTTab;
import mc.mod.meknt.reg.MekNTTile;
import mekanism.common.Mekanism;
import mekanism.common.base.IModModule;
import mekanism.common.lib.Version;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("meknt")
public class MekNT implements IModModule {

    public static final String MODID = "meknt";

    public static final Logger LOGGER = LogManager.getLogger(MekNT.class);

    private final Version ver;

    public static final MultiblockManager<ICFData> ICF_MGR = new MultiblockManager<>("icf", ICFCache::new,
            ICFVali::new);

    public static final MultiblockManager<MCFData> MCF_MGR = new MultiblockManager<>("mcf", MCFCache::new, 
            MCFVali::new);

    public MekNT(@Nonnull IEventBus bus, ModContainer container) {
        ver = new Version(container);
        Mekanism.addModule(this);

        MekNTCfg.regCfg(container);
        bus.addListener(MekNTCfg::onConfigLoad);

        MekNTBlock.REG.register(bus);
        MekNTChem.REG.register(bus);
        MekNTContainer.REG.register(bus);
        MekNTEntity.REG.register(bus);
        MekNTFluid.REG.register(bus);
        MekNTItem.REG.register(bus);
        MekNTSound.REG.register(bus);
        MekNTTile.REG.register(bus);
        MekNTTab.REG.register(bus);
        MekNTParticle.REG.register(bus);
        MekNTRecipe.REG.register(bus);
        MekNTIcon.REG.register(bus);

        bus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(NuclearExplosion.class);
    }

    @Override
    public String getName() {
        return "meknt";
    }

    @Override
    public Version getVersion() {
        return ver;
    }

    public static final boolean INDEV = MekNTCompInfo.INDEV;

    public static final String VERSION = MekNTCompInfo.VERSION;

    @SuppressWarnings("null")
    @Nonnull
    public static ResourceLocation res(@Nonnull String p) {
        var result = ResourceLocation.fromNamespaceAndPath(MODID, p);
        return result;
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        HolidayManager.init();

        Mekanism.logger.info("Loaded 'Mekanism: New Technology' module.");
    }
    
}