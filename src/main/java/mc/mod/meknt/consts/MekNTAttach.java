package mc.mod.meknt.consts;

import java.util.EnumMap;
import java.util.Map;

import mekanism.api.RelativeSide;
import mekanism.common.attachments.component.AttachedSideConfig;
import mekanism.common.attachments.component.AttachedSideConfig.LightConfigInfo;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.Util;

@SuppressWarnings({ "rawtypes", "unchecked" })
public class MekNTAttach {
    private static LightConfigInfo without(LightConfigInfo config, RelativeSide... sides) {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(config.sideConfig());

        for (RelativeSide side : sides) {
            sideConfig.remove(side);
        }

        return new LightConfigInfo(sideConfig, config.isEjecting());
    }

    public static final LightConfigInfo TWO_OUTPUT_AND_IN = (LightConfigInfo) Util.make(() -> {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(RelativeSide.class);
        sideConfig.put(RelativeSide.LEFT, DataType.OUTPUT_1);
        sideConfig.put(RelativeSide.RIGHT, DataType.OUTPUT_2);
        sideConfig.put(RelativeSide.FRONT, DataType.INPUT);
        return new LightConfigInfo(sideConfig, true);
    });

    public static final LightConfigInfo TRI_OUTPUT_AND_IN = (LightConfigInfo) Util.make(() -> {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(RelativeSide.class);
        sideConfig.put(RelativeSide.LEFT, DataType.OUTPUT_1);
        sideConfig.put(RelativeSide.RIGHT, DataType.OUTPUT_2);
        sideConfig.put(RelativeSide.TOP, DataType.EXTRA);
        sideConfig.put(RelativeSide.BOTTOM, DataType.EXTRA);
        sideConfig.put(RelativeSide.FRONT, DataType.INPUT);
        return new LightConfigInfo(sideConfig, true);
    });

    public static final LightConfigInfo SISO = (LightConfigInfo) Util.make(() -> {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(RelativeSide.class);
        sideConfig.put(RelativeSide.LEFT, DataType.INPUT);
        sideConfig.put(RelativeSide.FRONT, DataType.OUTPUT);
        return new LightConfigInfo(sideConfig, true);
    });

    public static final LightConfigInfo SI_AND_OPTI = (LightConfigInfo) Util.make(() -> {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(RelativeSide.class);
        sideConfig.put(RelativeSide.LEFT, DataType.INPUT_1);
        sideConfig.put(RelativeSide.TOP, DataType.INPUT_2);
        sideConfig.put(RelativeSide.BOTTOM, DataType.INPUT_2);
        return new LightConfigInfo(sideConfig, true);
    });

    public static final LightConfigInfo OUT_ONLY = (LightConfigInfo) Util.make(() -> {
        Map<RelativeSide, DataType> sideConfig = new EnumMap(RelativeSide.class);
        sideConfig.put(RelativeSide.LEFT, DataType.OUTPUT);
        sideConfig.put(RelativeSide.RIGHT, DataType.OUTPUT);
        sideConfig.put(RelativeSide.TOP, DataType.OUTPUT);
        sideConfig.put(RelativeSide.BOTTOM, DataType.OUTPUT);
        sideConfig.put(RelativeSide.FRONT, DataType.OUTPUT);
        sideConfig.put(RelativeSide.BACK, DataType.OUTPUT);
        return new LightConfigInfo(sideConfig, true);
    });

    public static final LightConfigInfo TWO_OUTPUT_AND_IN_NO_TOP = without(TWO_OUTPUT_AND_IN,
            RelativeSide.TOP);

    public static final AttachedSideConfig MELTER = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.ITEM, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        configInfo.put(TransmissionType.FLUID, OUT_ONLY);
        return new AttachedSideConfig(configInfo);
    });

    public static final AttachedSideConfig ELECTROLYZER = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.ITEM, AttachedSideConfig.LightConfigInfo.TWO_OUTPUT_ITEM);
        configInfo.put(TransmissionType.CHEMICAL, TRI_OUTPUT_AND_IN);
        configInfo.put(TransmissionType.ENERGY, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        return new AttachedSideConfig(configInfo);
    });

    public static final AttachedSideConfig CVD_CHAMBER = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.ITEM, AttachedSideConfig.LightConfigInfo.MACHINE);
        configInfo.put(TransmissionType.CHEMICAL, SI_AND_OPTI);
        return new AttachedSideConfig(configInfo);
    });

    public static final AttachedSideConfig CENTRIFUGE = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.ITEM, AttachedSideConfig.LightConfigInfo.TWO_OUTPUT_ITEM);
        configInfo.put(TransmissionType.CHEMICAL, TWO_OUTPUT_AND_IN_NO_TOP);
        configInfo.put(TransmissionType.ENERGY, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        return new AttachedSideConfig(configInfo);
    });

    public static final AttachedSideConfig COMPRESSOR = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.CHEMICAL, SISO);
        configInfo.put(TransmissionType.ENERGY, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        return new AttachedSideConfig(configInfo);
    });

    public static final AttachedSideConfig MIXER = (AttachedSideConfig) Util.make(() -> {
        Map<TransmissionType, LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
        configInfo.put(TransmissionType.FLUID, AttachedSideConfig.LightConfigInfo.TWO_INPUT_AND_OUT);
        configInfo.put(TransmissionType.ITEM, OUT_ONLY);
        configInfo.put(TransmissionType.ENERGY, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        return new AttachedSideConfig(configInfo);
    });
}
