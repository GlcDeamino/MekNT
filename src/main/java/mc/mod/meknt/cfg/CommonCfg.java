package mc.mod.meknt.cfg;

import mc.mod.meknt.consts.MekNTCfgLang;
import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.value.CachedDoubleValue;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;

public class CommonCfg extends BaseMekanismConfig {
    private final ModConfigSpec spec;
    public final CachedDoubleValue RTG_GEN_FACTOR;

    public CommonCfg() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        this.RTG_GEN_FACTOR = CachedDoubleValue.wrap(this, MekNTCfgLang.RTG_GEN_FACTOR
                .applyToBuilder(builder).defineInRange("generation", 2.0, 0.0, 10.0));
        this.spec = builder.build();
    }

    @Override
    public ModConfigSpec getConfigSpec() {
        return spec;
    }

    @Override
    public Type getConfigType() {
        return Type.SERVER;
    }

    @Override
    public String getFileName() {
        return "meknt_common";
    }

    @Override
    public String getTranslation() {
        return "Common Config";
    }

}
