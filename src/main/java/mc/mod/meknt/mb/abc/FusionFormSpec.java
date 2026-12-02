package mc.mod.meknt.mb.abc;

import mekanism.generators.common.config.MekanismGeneratorsConfig;


public record FusionFormSpec(
        double maxPlasmaTemp,
        long   fuelCapacity
) {
    public static FusionFormSpec scaled(double maxPlasmaTemp, double sizeFactor) {
        long fuel   = (long) (MekanismGeneratorsConfig.generators.fusionFuelCapacity.get()   * sizeFactor);
        return new FusionFormSpec(maxPlasmaTemp, fuel);
    }

    public static FusionFormSpec forVolume(int volume) {
        return FusionFormSpec.scaled(1e9 * (Math.cbrt(volume - 27) + 1), volume);
    }
}
