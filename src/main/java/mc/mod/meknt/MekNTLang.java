package mc.mod.meknt;

import javax.annotation.Nonnull;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.text.ILangEntry;
import net.minecraft.Util;

@NothingNullByDefault
public enum MekNTLang implements ILangEntry {
    MEKNT("meknt", "meknt"),
    INDEV_L1("meknt", "indevl1"),
    INDEV_L2("meknt", "indevl2"),
    INDEV_L3("meknt", "indevl3"),
    ACTIVATION_INPUT("mb", "activation_input"),
    ACTIVATION_OUTPUT("mb", "activation_output"),
    NEUTRON_FLUX("mb", "neutron_flux"),
    AZ5("mb", "az5"),
    RTG("rtg", "rtg"),
    MSR("msr", "msr"),
    MSR_STATS("msr", "stats"),
    MSR_CASING("block", "msr_casing"),
    MSR_PORT("block", "msr_port"),
    MSR_LOGIC_ADAPTER("block", "msr_logic_adapter"),
    PWR("pwr", "pwr"),
    PWR_STATS("pwr", "stats"),
    PWR_CASING("block", "pwr_casing"),
    PWR_PORT("block", "pwr_port"),
    PWR_LOGIC_ADAPTER("block", "pwr_logic_adapter"),
    RBMK("rbmk", "rbmk"),
    RBMK_STATS("rbmk", "stats"),
    RBMK_CASING("block", "rbmk_casing"),
    RBMK_PORT("block", "rbmk_port"),
    RBMK_LOGIC_ADAPTER("block", "rbmk_logic_adapter"),
    ICF("icf", "icf"),
    ICF_CASING("block", "icf_casing"),
    ICF_PORT("block", "icf_port"),
    DESC_RTG("desc", "rtg"),
    DESC_MSR_CASING("desc", "msr_casing"),
    DESC_MSR_PORT("desc", "msr_port"), 
    DESC_MSR_LOGIC_ADAPTER("desc", "msr_logic_adapter"),
    DESC_PWR_CASING("desc", "pwr_casing"),
    DESC_PWR_PORT("desc", "pwr_port"), 
    DESC_PWR_LOGIC_ADAPTER("desc", "pwr_logic_adapter"),
    DESC_RBMK_CASING("desc", "rbmk_casing"),
    DESC_RBMK_PORT("desc", "rbmk_port"), 
    DESC_RBMK_LOGIC_ADAPTER("desc", "rbmk_logic_adapter"),
    DESC_ICF_CASING("desc", "icf_casing"),
    DESC_ICF_CTRL("desc", "icf_ctrl"),
    DESC_ICF_PORT("desc", "icf_port"),
    DESC_ICF_FOCUS_MATRIX("desc", "icf_focus_matrix"),
    DESC_MCF_CASING("desc", "mcf_casing"),
    DESC_MCF_CORE("desc", "mcf_core"),
    DESC_MCF_TRANSFORMER_COIL("desc", "mcf_transformer_coil"),
    DESC_MCF_STELLARTOR_COIL("desc", "mcf_stellartor_coil"),
    DESC_MCF_CONNECTOR("desc", "mcf_connector"),
    DESC_MCF_PORT("desc", "mcf_port"),
    DESC_RADIOACTIVE_TANK("desc", "radioactive_tank"),
    FISSION_PORT_MODE_INPUT("fission", "input"),
    FISSION_PORT_MODE_WASTE("fission", "waste"),
    FISSION_PORT_MODE_COOLANT("fission", "coolant"),
    FISSION_PORT_MODE_ACTIVATION("fission", "activation"),
    CFG_RTG_GEN_PER_TICK("cfg", "rtg_gen_per_tick"), 
    DESC_NUKE("desc", "nuke"), 
    NUC_XFORM("recipe.nuc_xform"), 
    DESC_ARC_FURNACE("desc", "arc_furnace"), 
    DESC_COMPRESSOR("desc", "compressor"),
    COMPRESSOR("compressor", "compressor"), 
    UPGRADE_OVERLOAD("item", "overload"),
    DESC_UPGRADE_OVERLOAD("desc", "overload"), 
    DESC_COMBUSTION_CHAMBER("desc", "combustion_chamber"), 
    DESC_CVD_CHAMBER("desc", "cvd_chamber"),
    COMBUSTION_CHAMBER("block", "combustion_chamber"),
    CVD_CHAMBER("block", "cvd_chamber"),
    DESC_ELECTROLYZER("desc", "electrolyzer"),
    ELECTROLYZER("block", "electrolyzer"), 
    CENTRIFUGE("block", "centrifuge"),
    DESC_IRRADIATION_ASSEMBLY("desc", "irradiation_assembly"), 
    FUSION_PORT_MODE_INPUT("fusion", "input"),
    FUSION_PORT_MODE_PRODUCT("fusion", "product"),
    FUSION_PORT_MODE_COOLANT("fusion", "coolant"), 
    DESCRIPTION_PULSE_LASER("desc", "pulse_laser"), 
    FUSION_PORT_MODE_ENERGY("fusion", "energy"),
    MAX_PLASMA_TEMP("fusion", "max_plasma_temp"),
    FUSION_PORT_MODE_ACTIVATION("fusion", "activation"), 
    DESC_TECHNICAL_BLOCK("desc", "technical_block"), 
    MCF("mcf", "mcf"),
    MCF_COIL_TEMP("mcf", "coil_temperature"), 
    FUSION_IGNITION_TEMP("fusion", "ignition_temp"), 
    OVERLOAD("misc", "overload"), 
    DESC_DEPLETED_URANIUM("desc", "depleted_uranium"), 
    HOLIDAY_SIGNATURE("meknt", "holiday_signature"),
    ARC_FURNACE("block", "arc_furnace"), 
    MELTER("block", "melter"),
    MIXER("block", "mixer"),
    DESC_BERYLIUM_BLOCK("desc", "berylium_block");

    private final String key;

    private MekNTLang(@Nonnull String type, @Nonnull String path) {
        this(Util.makeDescriptionId(type, MekNT.res(path)));
    }

    private MekNTLang(String key) {
        this.key = key;
   }

    public String getTranslationKey() {
        return this.key;
    }

}