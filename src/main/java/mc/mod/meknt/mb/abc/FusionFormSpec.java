package mc.mod.meknt.mb.abc;

import mekanism.generators.common.config.MekanismGeneratorsConfig;


public record FusionFormSpec(
        double maxPlasmaTemp,   // 该尺寸能维持的等离子温度上限（<=0 视为"尚未设置/不设上限"）
        long   fuelCapacity    // 燃料/产物罐容量
) {
    public static FusionFormSpec scaled(double maxPlasmaTemp, double sizeFactor) {
        long fuel   = (long) (MekanismGeneratorsConfig.generators.fusionFuelCapacity.get()   * sizeFactor);
        return new FusionFormSpec(maxPlasmaTemp, fuel);
    }

    public static FusionFormSpec forVolume(int volume) {
        return FusionFormSpec.scaled(1e9 * Math.cbrt(volume), Math.log(volume + 1));
    }
}
