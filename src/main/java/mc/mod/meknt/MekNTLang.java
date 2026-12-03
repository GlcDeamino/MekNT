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
    ICF("icf", "icf"),
    ICF_CASING("block", "icf_casing"),
    ICF_PORT("block", "icf_port"),
    DESC_RTG("desc", "rtg"),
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
    DESC_IRRADIATION_ASSEMBLY("desc", "irradiation_assembly"), 
    DESC_COOLANT_ASSEMBLY("desc", "coolant_assembly"), 
    DESC_BERYLIUM_BLOCK("desc", "berylium_block"), 
    DESC_NUKE("desc", "nuke"), 
    DESC_ARC_FURNACE("desc", "arc_furnace"), 
    DESC_COMPRESSOR("desc", "compressor"),
    DESC_PULSE_LASER("desc", "pulse_laser"), 
    DESC_UPGRADE_OVERLOAD("desc", "overload"), 
    DESC_COMBUSTION_CHAMBER("desc", "combustion_chamber"), 
    DESC_CVD_CHAMBER("desc", "cvd_chamber"),
    DESC_ELECTROLYZER("desc", "electrolyzer"),
    DESC_DEPLETED_URANIUM("desc", "depleted_uranium"), 
    DESC_PRESSURE_PIPE_PORT("desc", "pressure_pipe_port"),
    FISSION_PORT_MODE_INPUT("fission", "input"),
    FISSION_PORT_MODE_WASTE("fission", "waste"),
    FISSION_PORT_MODE_COOLANT("fission", "coolant"),
    FISSION_PORT_MODE_ACTIVATION("fission", "activation"),
    CFG_RTG_GEN_PER_TICK("cfg", "rtg_gen_per_tick"), 
    NUC_XFORM("recipe", "nuc_xform"), 
    COMPRESSOR("compressor", "compressor"), 
    UPGRADE_OVERLOAD("item", "overload"),
    COMBUSTION_CHAMBER("block", "combustion_chamber"),
    CVD_CHAMBER("block", "cvd_chamber"),
    ELECTROLYZER("block", "electrolyzer"), 
    CENTRIFUGE("block", "centrifuge"),
    FUSION_PORT_MODE_INPUT("fusion", "input"),
    FUSION_PORT_MODE_PRODUCT("fusion", "product"),
    FUSION_PORT_MODE_COOLANT("fusion", "coolant"), 
    FUSION_PORT_MODE_ENERGY("fusion", "energy"),
    MAX_PLASMA_TEMP("fusion", "max_plasma_temp"),
    FUSION_PORT_MODE_ACTIVATION("fusion", "activation"), 
    MCF("mcf", "mcf"),
    MCF_COIL_TEMP("mcf", "coil_temperature"), 
    FUSION_IGNITION_TEMP("fusion", "ignition_temp"), 
    OVERLOAD("misc", "overload"), 
    HOLIDAY_SIGNATURE("meknt", "holiday_signature"),
    ARC_FURNACE("block", "arc_furnace"), 
    MELTER("block", "melter"),
    MIXER("block", "mixer"),
    SPRING_FESTIVAL_L1("meknt", "spring_festival_l1"),
    SPRING_FESTIVAL_L2("meknt", "spring_festival_l2"),
    SPRING_FESTIVAL_L3("meknt", "spring_festival_l3");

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