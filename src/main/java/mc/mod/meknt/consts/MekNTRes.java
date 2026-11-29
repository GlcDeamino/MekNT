package mc.mod.meknt.consts;

import mekanism.common.resource.IResource;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;


import mc.mod.meknt.consts.MekNTTag.Items;

import java.util.function.Supplier;

public enum MekNTRes implements IResource {
    THORIUM("th", 0xff3d2d00, () -> Items.THORIUM_ORES, MekNTResInfo.THORIUM, MekNTResInfo.RAW_THORIUM),
    SILVER("ag", 0xeeeeeeee, () -> Items.SILVER_ORES, MekNTResInfo.SILVER, MekNTResInfo.RAW_SILVER);

    private final String suffix;
    private final int tint;
    private final Supplier<TagKey<Item>> ore_tag;
    private final MekNTResInfo res_binfo;
    private final MekNTResInfo raw_res_binfo;

    MekNTRes(String suffix, int tint, Supplier<TagKey<Item>> ore_tag, MekNTResInfo res_binfo, MekNTResInfo raw_res_binfo) {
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
    public MekNTResInfo getResourceBlockInfo() { return res_binfo; }
    public MekNTResInfo getRawResourceBlockInfo() { return raw_res_binfo; }
}
