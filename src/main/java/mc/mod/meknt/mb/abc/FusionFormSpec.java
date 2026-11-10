package mc.mod.meknt.mb.abc;

import mekanism.generators.common.config.MekanismGeneratorsConfig;


public record FusionFormSpec(
        int    tier,            // 堆型档位序号（仅用于展示 / 调试）
        double maxPlasmaTemp,   // 该尺寸能维持的等离子温度上限（<=0 视为"尚未设置/不设上限"）
        long   fuelCapacity,    // 燃料/产物罐容量
        long   energyCapacity   // 能量缓存容量
) {
    public static FusionFormSpec scaled(int tier, double maxPlasmaTemp, double sizeFactor) {
        long fuel   = (long) (MekanismGeneratorsConfig.generators.fusionFuelCapacity.get()   * sizeFactor);
        long energy = (long) (MekanismGeneratorsConfig.generators.fusionEnergyCapacity.get() * sizeFactor);
        return new FusionFormSpec(tier, maxPlasmaTemp, fuel, energy);
    }
}
