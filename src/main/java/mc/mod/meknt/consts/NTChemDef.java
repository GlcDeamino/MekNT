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
    DEGENERATE("degenerate", 0xfff7f7f7, 15, 10000f, 10000f);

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