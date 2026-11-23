package mc.mod.meknt.consts;

import mekanism.common.base.IChemicalConstant;

public enum NTChemDef implements IChemicalConstant {

    F2("f2", 0xffa09000, 0, 300f, 1.686f),
    THF4("thf4", 0xff4d3d00, 0, 300f, 3f),
    NAF("naf", 0xffffff00, 0, 300f, 3f),
    LIF("lif", 0xffffcc00, 0, 300f, 3f),
    NAF_LIF("naf_lif", 0xffffd800, 0, 300f, 3f),
    MSR_FUEL("msr_fuel", 0xff332f20, 0, 300f, 3f),
    CO2("co2", 0x88323232, 0, 300f, 0.468f),
    SC_CO2("sc_co2", 0x883f3f3f, 0, 305f, 0.468f),
    SH_SC_CO2("sh_sc_co2", 0x88483f3f, 0, 2000f, 0.468f),
    HE("he", 0x00ff8080, 0, 300f, 0.1786f),
    E_DEGENERATE("e_degenerate", 0xfff7f7f7, 15, 1e6f, 1e6f),

    // 聚变核素
    HE3("he3", 0xff80ccff, 0, 300f, 0.134f),
    NE20("ne20", 0xffb0e8ff, 0, 300f, 0.900f),
    MG24("mg24", 0xffe8e8b0, 0, 300f, 1.74f),
    SI28("si28", 0xffc8c8c8, 0, 300f, 2.33f),
    S32("s32", 0xffe8d080, 0, 300f, 2.07f),
    AR36("ar36", 0xffa0f0ff, 0, 300f, 1.78f),
    CA40("ca40", 0xfff0f0c0, 0, 300f, 1.55f),
    TI44("ti44", 0xffb8b8b8, 0, 300f, 4.51f),
    CR48("cr48", 0xffaaaaaa, 0, 300f, 7.19f),
    FE52("fe52", 0xff888888, 0, 300f, 7.87f),
    NI56("ni56", 0xff999999, 0, 300f, 8.90f),
    FE56("fe56", 0xff777777, 0, 300f, 7.87f),
    LI6("li6", 0xfff0c0ff, 0, 300f, 0.534f),
    LI7("li7", 0xfff0b0ff, 0, 300f, 0.534f),

    // 核素混合物（需分离）
    MIX_HE4_2P("mix_he4_2p", 0xff80c0c0, 0, 300f, 0.25f),
    MIX_T_P("mix_t_p", 0xffc080c0, 0, 300f, 0.30f),
    MIX_NE20_HE4("mix_ne20_he4", 0xffb0d0e0, 0, 300f, 0.60f),
    MIX_MG24_HE4("mix_mg24_he4", 0xffd0d0b0, 0, 300f, 1.20f),
    MIX_SI28_HE4("mix_si28_he4", 0xffb8b8b8, 0, 300f, 1.50f),
    MIX_T_HE4("mix_t_he4", 0xffc0a0c0, 0, 300f, 0.28f),

    // α预混合燃料（重核 + He4，用于α捕获）
    C12_HE4_MIX("c12_he4_mix", 0xff707070, 0, 300f, 0.80f),
    SI28_HE4_MIX("si28_he4_mix", 0xffb0b0b0, 0, 300f, 1.50f),
    S32_HE4_MIX("s32_he4_mix", 0xffd8c088, 0, 300f, 1.60f),
    AR36_HE4_MIX("ar36_he4_mix", 0xff90e0f0, 0, 300f, 1.20f),
    CA40_HE4_MIX("ca40_he4_mix", 0xffe8e8c0, 0, 300f, 1.10f),
    TI44_HE4_MIX("ti44_he4_mix", 0xffa8a8a8, 0, 300f, 2.40f),
    CR48_HE4_MIX("cr48_he4_mix", 0xff989898, 0, 300f, 3.80f),
    FE52_HE4_MIX("fe52_he4_mix", 0xff787878, 0, 300f, 4.00f),

    TRI_HE4("tri_he4_mix", 0xffffc0c0, 0, 300f, 0.1786f),

    // pp链
    P_P_MIX("p_p_mix", 0xffffb0e0, 0, 300f, 0.10f),
    D_P_MIX("d_p_mix", 0xff80b0e0, 0, 300f, 0.20f),
    HE3_HE3_MIX("he3_he3_mix", 0xff80ddff, 0, 300f, 0.134f),

    D_LI7_MIX("d_li7_mix", 0xffdd7878, 0, 300f, 0.534f);

    private final String name;
    private final int color;
    private final int lightLevel;
    private final float temperature;
    private final float density;

    NTChemDef(String name, int color, int lightLevel, float temperature, float density) {
        this.name = name;
        this.color = color;
        this.lightLevel = lightLevel;
        this.temperature = temperature;
        this.density = density;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getColor() {
        return color;
    }

    @Override
    public int getLightLevel() {
        return lightLevel;
    }

    @Override
    public float getTemperature() {
        return temperature;
    }

    @Override
    public float getDensity() {
        return density;
    }
}
