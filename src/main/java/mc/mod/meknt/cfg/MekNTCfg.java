package mc.mod.meknt.cfg;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import mc.mod.meknt.MekNT;
import mekanism.common.config.IMekanismConfig;
import mekanism.common.config.MekanismConfigHelper;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.event.config.ModConfigEvent;

// TODO: 需修改为不再占用 Mekanism 配置文件夹
public class MekNTCfg {
    private static final Map<IConfigSpec, IMekanismConfig> CFG = new HashMap<>();

    public static final CommonCfg COMMON = new CommonCfg();
    
    public static void regCfg(ModContainer modContainer) {
        MekanismConfigHelper.registerConfig(CFG, modContainer, COMMON);
    }

    public static void onConfigLoad(ModConfigEvent configEvent) {
        MekanismConfigHelper.onConfigLoad(configEvent, MekNT.MODID, CFG);
    }

    public static Collection<IMekanismConfig> getConfigs() {
        return Collections.unmodifiableCollection(CFG.values());
    }
}
