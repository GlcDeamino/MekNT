package mc.mod.meknt.consts;

import mekanism.common.resource.IResource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public enum MekNTResInfo implements IResource {
    THORIUM("th", 5f, 7f, MapColor.TERRACOTTA_BROWN),
    RAW_THORIUM("raw_th", 5f, 7f, MapColor.TERRACOTTA_BROWN),
    SILVER("ag", 5f, 7f, MapColor.METAL),
    RAW_SILVER("raw_ag", 5f, 7f, MapColor.METAL);

    private final String suffix;
    private final MapColor color;
    private final float hardness;
    private final float resistance;

    MekNTResInfo(String suffix, float hardness, float resistance, MapColor color) {
        this.suffix = suffix;
        this.hardness = hardness;
        this.resistance = resistance;
        this.color = color;
    }

    @Override
    public String getRegistrySuffix() {
        return suffix;
    }
    
    public MapColor getMapColor() { return color; }
    public float getHardness() { return hardness; }
    public float getResistance() { return resistance; }

    public boolean burnsInFire() {
        return false;
    }

    @SuppressWarnings("null")
    public BlockBehaviour.Properties modifyProperties(BlockBehaviour.Properties prop) {
        return prop.mapColor(color).strength(hardness, resistance);
    }
}
