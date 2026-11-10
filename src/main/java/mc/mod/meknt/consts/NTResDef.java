package mc.mod.meknt.consts;

import mekanism.common.resource.IResource;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;


import mc.mod.meknt.consts.NTTagsDef.Items;

import java.util.function.Supplier;

public enum NTResDef implements IResource {
    THORIUM("th", 0xff3d2d00, () -> Items.THORIUM_ORES, NTResInfoDef.THORIUM, NTResInfoDef.RAW_THORIUM),
    SILVER("ag", 0xeeeeeeee, () -> Items.SILVER_ORES, NTResInfoDef.SILVER, NTResInfoDef.RAW_SILVER);

    private final String suffix;
    private final int tint;
    private final Supplier<TagKey<Item>> ore_tag;
    private final NTResInfoDef res_binfo;
    private final NTResInfoDef raw_res_binfo;

    NTResDef(String suffix, int tint, Supplier<TagKey<Item>> ore_tag, NTResInfoDef res_binfo, NTResInfoDef raw_res_binfo) {
        this.suffix = suffix;
        this.tint = tint;
        this.ore_tag = ore_tag;
        this.res_binfo = res_binfo;
        this.raw_res_binfo = raw_res_binfo;
    }

    @Override
    public String getRegistrySuffix() {
        return suffix;
    }

    public int getTint() { return tint; }
    public Supplier<TagKey<Item>> getOreTag() { return ore_tag; }
    public NTResInfoDef getResourceBlockInfo() { return res_binfo; }
    public NTResInfoDef getRawResourceBlockInfo() { return raw_res_binfo; }
}
