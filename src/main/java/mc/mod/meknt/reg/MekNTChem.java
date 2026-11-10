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
    public static final DeferredChemical<Chemical> DEGENERATE = REG.register(NTChemDef.DEGENERATE);
    
    static {
        for (NTResDef res : NTResDef.values()) {
            RES.put(res, REG.registerSlurry(res.getRegistrySuffix(), builder -> builder.tint(res.getTint())));
        }
    }
}