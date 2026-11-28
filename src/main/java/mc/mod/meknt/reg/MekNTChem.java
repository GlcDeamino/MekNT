package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.consts.NTChemDef;
import mc.mod.meknt.consts.NTResDef;

import mekanism.api.chemical.Chemical;
import mekanism.common.registration.impl.ChemicalDeferredRegister;
import mekanism.common.registration.impl.DeferredChemical;
import mekanism.common.registration.impl.SlurryRegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class MekNTChem {
    private MekNTChem() {}

    public static final ChemicalDeferredRegister REG = new ChemicalDeferredRegister(MekNT.MODID);
    public static final Map<NTResDef, SlurryRegistryObject<Chemical, Chemical>> RES = new LinkedHashMap<>();

    public static final DeferredChemical<Chemical> INVALID = REG.register("invalid", MekNT.res("invalid"), 0xff00ff);

    // Common
    public static final DeferredChemical<Chemical> F2 = REG.register(NTChemDef.F2);
    public static final DeferredChemical<Chemical> THF4 = REG.register(NTChemDef.THF4);
    public static final DeferredChemical<Chemical> NAF = REG.register(NTChemDef.NAF);
    public static final DeferredChemical<Chemical> LIF = REG.register(NTChemDef.LIF);
    public static final DeferredChemical<Chemical> NAF_LIF = REG.register(NTChemDef.NAF_LIF);
    public static final DeferredChemical<Chemical> MSR_FUEL = REG.register(NTChemDef.MSR_FUEL);
    public static final DeferredChemical<Chemical> CO2 = REG.register(NTChemDef.CO2);
    public static final DeferredChemical<Chemical> SC_CO2 = REG.register(NTChemDef.SC_CO2);
    public static final DeferredChemical<Chemical> SH_SC_CO2 = REG.register(NTChemDef.SH_SC_CO2);
    public static final DeferredChemical<Chemical> HE = REG.register(NTChemDef.HE);

    public static final DeferredChemical<Chemical> ENRICHED_UF6 = REG.register(NTChemDef.ENRICHED_UF6);
    public static final DeferredChemical<Chemical> DEPLETED_UF6 = REG.register(NTChemDef.DEPLETED_UF6);

    public static final DeferredChemical<Chemical> NA2BEF4_NA3ALF6_SOLUTION = REG.register(NTChemDef.NA2BEF4_NA3ALF6_SOLUTION);
    public static final DeferredChemical<Chemical> NA2BEF4_SOLUTION = REG.register(NTChemDef.NA2BEF4_SOLUTION);

    // 聚变核素
    public static final DeferredChemical<Chemical> HE3 = REG.register(NTChemDef.HE3);
    public static final DeferredChemical<Chemical> NE20 = REG.register(NTChemDef.NE20);
    public static final DeferredChemical<Chemical> MG24 = REG.register(NTChemDef.MG24);
    public static final DeferredChemical<Chemical> SI28 = REG.register(NTChemDef.SI28);
    public static final DeferredChemical<Chemical> S32 = REG.register(NTChemDef.S32);
    public static final DeferredChemical<Chemical> AR36 = REG.register(NTChemDef.AR36);
    public static final DeferredChemical<Chemical> CA40 = REG.register(NTChemDef.CA40);
    public static final DeferredChemical<Chemical> TI44 = REG.register(NTChemDef.TI44);
    public static final DeferredChemical<Chemical> CR48 = REG.register(NTChemDef.CR48);
    public static final DeferredChemical<Chemical> FE52 = REG.register(NTChemDef.FE52);
    public static final DeferredChemical<Chemical> NI56 = REG.register(NTChemDef.NI56);
    public static final DeferredChemical<Chemical> FE56 = REG.register(NTChemDef.FE56);
    public static final DeferredChemical<Chemical> LI6 = REG.register(NTChemDef.LI6);
    public static final DeferredChemical<Chemical> LI7 = REG.register(NTChemDef.LI7);
    
    // 核素混合物（需分离）
    public static final DeferredChemical<Chemical> MIX_HE4_2P = REG.register(NTChemDef.MIX_HE4_2P);
    public static final DeferredChemical<Chemical> MIX_T_P = REG.register(NTChemDef.MIX_T_P);
    public static final DeferredChemical<Chemical> MIX_NE20_HE4 = REG.register(NTChemDef.MIX_NE20_HE4);
    public static final DeferredChemical<Chemical> MIX_MG24_HE4 = REG.register(NTChemDef.MIX_MG24_HE4);
    public static final DeferredChemical<Chemical> MIX_SI28_HE4 = REG.register(NTChemDef.MIX_SI28_HE4);
    public static final DeferredChemical<Chemical> MIX_T_HE4 = REG.register(NTChemDef.MIX_T_HE4);

    // α预混合燃料（重核 + He4，用于α捕获）
    public static final DeferredChemical<Chemical> C12_HE4_MIX = REG.register(NTChemDef.C12_HE4_MIX);
    public static final DeferredChemical<Chemical> SI28_HE4_MIX = REG.register(NTChemDef.SI28_HE4_MIX);
    public static final DeferredChemical<Chemical> S32_HE4_MIX = REG.register(NTChemDef.S32_HE4_MIX);
    public static final DeferredChemical<Chemical> AR36_HE4_MIX = REG.register(NTChemDef.AR36_HE4_MIX);
    public static final DeferredChemical<Chemical> CA40_HE4_MIX = REG.register(NTChemDef.CA40_HE4_MIX);
    public static final DeferredChemical<Chemical> TI44_HE4_MIX = REG.register(NTChemDef.TI44_HE4_MIX);
    public static final DeferredChemical<Chemical> CR48_HE4_MIX = REG.register(NTChemDef.CR48_HE4_MIX);
    public static final DeferredChemical<Chemical> FE52_HE4_MIX = REG.register(NTChemDef.FE52_HE4_MIX);

    public static final DeferredChemical<Chemical> TRI_HE4 = REG.register(NTChemDef.TRI_HE4);

    // pp链：
    public static final DeferredChemical<Chemical> P_P_MIX = REG.register(NTChemDef.P_P_MIX);
    public static final DeferredChemical<Chemical> D_P_MIX = REG.register(NTChemDef.D_P_MIX);
    public static final DeferredChemical<Chemical> HE3_HE3_MIX = REG.register(NTChemDef.HE3_HE3_MIX);

    public static final DeferredChemical<Chemical> D_LI7_MIX = REG.register(NTChemDef.D_LI7_MIX);

    // 简并物质
    public static final DeferredChemical<Chemical> E_DEGENERATE = REG.register(NTChemDef.E_DEGENERATE);
    public static final DeferredChemical<Chemical> N_DEGENERATE = REG.register(NTChemDef.N_DEGENERATE);

    static {
        for (NTResDef res : NTResDef.values()) {
            RES.put(res, REG.registerSlurry(res.getRegistrySuffix(), builder -> builder.tint(res.getTint())));
        }
    }
}
