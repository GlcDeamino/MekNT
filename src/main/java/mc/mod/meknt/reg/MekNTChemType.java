package mc.mod.meknt.reg;

import mekanism.common.base.IChemicalConstant;

public enum MekNTChemType implements IChemicalConstant {

    F2("f2", 0xffa09000, 0, 300f, 1686f),
    NAF("naf", 0xffffff00, 0, 300f, 3000f),
    LIF("lif", 0xffffcc00, 0, 300f, 3000f),
    CO2("co2", 0x88323232, 0, 300f, 468f),
    SC_CO2("sc_co2", 0x883f3f3f, 0, 305f, 468f),
    SH_SC_CO2("sh_sc_co2", 0x88483f3f, 0, 2000f, 468f),
    HE("he", 0x00ff8080, 0, 300f, 178.6f),
    DEPLETED_URANIUM("depleted_uranium", 0xff555544, 0, 300f, 5090f),
    NAOH("naoh", 0xffc0c0c0, 0, 300f, 2130f),
    N2("n2", 0xff88ee88, 0, 300f, 1250.6f),
    NH3("nh3", 0xffeeee88, 0, 300f, 771f),

    SE_UF6("se_uf6", 0xFF88A870, 15, 300f, 5090f),
    LE_UF6("le_uf6", 0xFFB8D890, 15, 300f, 5090f),
    ME_UF6("me_uf6", 0xFFC8E8A0, 15, 300f, 5090f),
    HE_UF6("he_uf6", 0xFFD8F8B0, 15, 300f, 5090f),
    DEPLETED_UF6("depleted_uf6", 0xFF556B44, 15, 300f, 5090f),

    NA2BEF4_NA3ALF6_SOLUTION("na2bef4_na3alf6_solution", 0xff00ff30, 0, 300f, 2000f),
    NA2BEF4_SOLUTION("na2bef4_solution", 0xff00ff60, 0, 300f, 2470f),

    // 聚变核素
    HE3("he3", 0xff80ccff, 0, 300f, 134f),
    NE20("ne20", 0xffb0e8ff, 0, 300f, 900f),
    MG24("mg24", 0xffe8e8b0, 0, 300f, 1740f),
    SI28("si28", 0xffc8c8c8, 0, 300f, 2330f),
    S32("s32", 0xffe8d080, 0, 300f, 2070f),
    AR36("ar36", 0xffa0f0ff, 0, 300f, 1780f),
    CA40("ca40", 0xfff0f0c0, 0, 300f, 1550f),
    TI44("ti44", 0xffb8b8b8, 0, 300f, 4510f),
    CR48("cr48", 0xffaaaaaa, 0, 300f, 7190f),
    FE52("fe52", 0xff888888, 0, 300f, 7870f),
    NI56("ni56", 0xff999999, 0, 300f, 8900f),
    FE56("fe56", 0xff777777, 0, 300f, 7870f),
    LI6("li6", 0xfff0c0ff, 0, 300f, 534f),
    LI7("li7", 0xfff0b0ff, 0, 300f, 534f),

    // 核素混合物（需分离）
    MIX_HE4_2P("mix_he4_2p", 0xff80c0c0, 0, 300f, 250f),
    MIX_T_P("mix_t_p", 0xffc080c0, 0, 300f, 300f),
    MIX_NE20_HE4("mix_ne20_he4", 0xffb0d0e0, 0, 300f, 600f),
    MIX_MG24_HE4("mix_mg24_he4", 0xffd0d0b0, 0, 300f, 1200f),
    MIX_SI28_HE4("mix_si28_he4", 0xffb8b8b8, 0, 300f, 1500f),
    MIX_T_HE4("mix_t_he4", 0xffc0a0c0, 0, 300f, 280f),

    // α预混合燃料（重核 + He4，用于α捕获）
    C12_HE4_MIX("c12_he4_mix", 0xff707070, 0, 300f, 800f),
    SI28_HE4_MIX("si28_he4_mix", 0xffb0b0b0, 0, 300f, 1500f),
    S32_HE4_MIX("s32_he4_mix", 0xffd8c088, 0, 300f, 1600f),
    AR36_HE4_MIX("ar36_he4_mix", 0xff90e0f0, 0, 300f, 1200f),
    CA40_HE4_MIX("ca40_he4_mix", 0xffe8e8c0, 0, 300f, 1100f),
    TI44_HE4_MIX("ti44_he4_mix", 0xffa8a8a8, 0, 300f, 2400f),
    CR48_HE4_MIX("cr48_he4_mix", 0xff989898, 0, 300f, 3800f),
    FE52_HE4_MIX("fe52_he4_mix", 0xff787878, 0, 300f, 4000f),

    TRI_HE4("tri_he4_mix", 0xffffc0c0, 0, 300f, 178.6f),

    // pp链
    P_P_MIX("p_p_mix", 0xffffb0e0, 0, 300f, 100f),
    D_P_MIX("d_p_mix", 0xff80b0e0, 0, 300f, 200f),
    HE3_HE3_MIX("he3_he3_mix", 0xff80ddff, 0, 300f, 134f),

    D_LI7_MIX("d_li7_mix", 0xffdd7878, 0, 300f, 534f),

    // 简并物质
    E_DEGENERATE("e_degenerate", 0xfff7f7f7, 15, 1e6f, 1e9f),
    N_DEGENERATE("n_degenerate", 0xff222222, 15, 1e7f, 1e18f);

    private final String name;
    private final int color;
    private final int lightLevel;
    private final float temperature;
    private final float density;

    MekNTChemType(String name, int color, int lightLevel, float temperature, float density) {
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
