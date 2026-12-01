package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.consts.MekNTRes;

import mekanism.api.chemical.Chemical;
import mekanism.common.registration.impl.ChemicalDeferredRegister;
import mekanism.common.registration.impl.DeferredChemical;
import mekanism.common.registration.impl.SlurryRegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class MekNTChem {
    private MekNTChem() {}

    public static final ChemicalDeferredRegister REG = new ChemicalDeferredRegister(MekNT.MODID);
    public static final Map<MekNTRes, SlurryRegistryObject<Chemical, Chemical>> RES = new LinkedHashMap<>();

    // Common
    public static final DeferredChemical<Chemical> F2 = REG.register(MekNTChemType.F2);
    public static final DeferredChemical<Chemical> NAF = REG.register(MekNTChemType.NAF);
    public static final DeferredChemical<Chemical> LIF = REG.register(MekNTChemType.LIF);
    public static final DeferredChemical<Chemical> CO2 = REG.register(MekNTChemType.CO2);
    public static final DeferredChemical<Chemical> SC_CO2 = REG.register(MekNTChemType.SC_CO2);
    public static final DeferredChemical<Chemical> SH_SC_CO2 = REG.register(MekNTChemType.SH_SC_CO2);
    public static final DeferredChemical<Chemical> HE = REG.register(MekNTChemType.HE);
    public static final DeferredChemical<Chemical> DEPLETED_URANIUM = REG.register(MekNTChemType.DEPLETED_URANIUM);

    public static final DeferredChemical<Chemical> SE_UF6 = REG.register(MekNTChemType.SE_UF6);
    public static final DeferredChemical<Chemical> LE_UF6 = REG.register(MekNTChemType.LE_UF6);
    public static final DeferredChemical<Chemical> ME_UF6 = REG.register(MekNTChemType.ME_UF6);
    public static final DeferredChemical<Chemical> HE_UF6 = REG.register(MekNTChemType.HE_UF6);
    public static final DeferredChemical<Chemical> DEPLETED_UF6 = REG.register(MekNTChemType.DEPLETED_UF6);

    public static final DeferredChemical<Chemical> NA2BEF4_NA3ALF6_SOLUTION = REG.register(MekNTChemType.NA2BEF4_NA3ALF6_SOLUTION);
    public static final DeferredChemical<Chemical> NA2BEF4_SOLUTION = REG.register(MekNTChemType.NA2BEF4_SOLUTION);
    public static final DeferredChemical<Chemical> NAOH = REG.register(MekNTChemType.NAOH);
    public static final DeferredChemical<Chemical> N2 = REG.register(MekNTChemType.N2);
    public static final DeferredChemical<Chemical> NH3 = REG.register(MekNTChemType.NH3);

    // 聚变核素
    public static final DeferredChemical<Chemical> HE3 = REG.register(MekNTChemType.HE3);
    public static final DeferredChemical<Chemical> NE20 = REG.register(MekNTChemType.NE20);
    public static final DeferredChemical<Chemical> MG24 = REG.register(MekNTChemType.MG24);
    public static final DeferredChemical<Chemical> SI28 = REG.register(MekNTChemType.SI28);
    public static final DeferredChemical<Chemical> S32 = REG.register(MekNTChemType.S32);
    public static final DeferredChemical<Chemical> AR36 = REG.register(MekNTChemType.AR36);
    public static final DeferredChemical<Chemical> CA40 = REG.register(MekNTChemType.CA40);
    public static final DeferredChemical<Chemical> TI44 = REG.register(MekNTChemType.TI44);
    public static final DeferredChemical<Chemical> CR48 = REG.register(MekNTChemType.CR48);
    public static final DeferredChemical<Chemical> FE52 = REG.register(MekNTChemType.FE52);
    public static final DeferredChemical<Chemical> NI56 = REG.register(MekNTChemType.NI56);
    public static final DeferredChemical<Chemical> FE56 = REG.register(MekNTChemType.FE56);
    public static final DeferredChemical<Chemical> LI6 = REG.register(MekNTChemType.LI6);
    public static final DeferredChemical<Chemical> LI7 = REG.register(MekNTChemType.LI7);
    
    // 核素混合物（需分离）
    public static final DeferredChemical<Chemical> MIX_HE4_2P = REG.register(MekNTChemType.MIX_HE4_2P);
    public static final DeferredChemical<Chemical> MIX_T_P = REG.register(MekNTChemType.MIX_T_P);
    public static final DeferredChemical<Chemical> MIX_NE20_HE4 = REG.register(MekNTChemType.MIX_NE20_HE4);
    public static final DeferredChemical<Chemical> MIX_MG24_HE4 = REG.register(MekNTChemType.MIX_MG24_HE4);
    public static final DeferredChemical<Chemical> MIX_SI28_HE4 = REG.register(MekNTChemType.MIX_SI28_HE4);
    public static final DeferredChemical<Chemical> MIX_T_HE4 = REG.register(MekNTChemType.MIX_T_HE4);

    // α预混合燃料（重核 + He4，用于α捕获）
    public static final DeferredChemical<Chemical> C12_HE4_MIX = REG.register(MekNTChemType.C12_HE4_MIX);
    public static final DeferredChemical<Chemical> SI28_HE4_MIX = REG.register(MekNTChemType.SI28_HE4_MIX);
    public static final DeferredChemical<Chemical> S32_HE4_MIX = REG.register(MekNTChemType.S32_HE4_MIX);
    public static final DeferredChemical<Chemical> AR36_HE4_MIX = REG.register(MekNTChemType.AR36_HE4_MIX);
    public static final DeferredChemical<Chemical> CA40_HE4_MIX = REG.register(MekNTChemType.CA40_HE4_MIX);
    public static final DeferredChemical<Chemical> TI44_HE4_MIX = REG.register(MekNTChemType.TI44_HE4_MIX);
    public static final DeferredChemical<Chemical> CR48_HE4_MIX = REG.register(MekNTChemType.CR48_HE4_MIX);
    public static final DeferredChemical<Chemical> FE52_HE4_MIX = REG.register(MekNTChemType.FE52_HE4_MIX);

    public static final DeferredChemical<Chemical> TRI_HE4 = REG.register(MekNTChemType.TRI_HE4);

    // pp链：
    public static final DeferredChemical<Chemical> P_P_MIX = REG.register(MekNTChemType.P_P_MIX);
    public static final DeferredChemical<Chemical> D_P_MIX = REG.register(MekNTChemType.D_P_MIX);
    public static final DeferredChemical<Chemical> HE3_HE3_MIX = REG.register(MekNTChemType.HE3_HE3_MIX);

    public static final DeferredChemical<Chemical> D_LI7_MIX = REG.register(MekNTChemType.D_LI7_MIX);

    // 简并物质
    public static final DeferredChemical<Chemical> E_DEGENERATE = REG.register(MekNTChemType.E_DEGENERATE);
    public static final DeferredChemical<Chemical> N_DEGENERATE = REG.register(MekNTChemType.N_DEGENERATE);

    static {
        for (MekNTRes res : MekNTRes.values()) {
            RES.put(res, REG.registerSlurry(res.getRegistrySuffix(), builder -> builder.tint(res.getTint())));
        }
    }
}
