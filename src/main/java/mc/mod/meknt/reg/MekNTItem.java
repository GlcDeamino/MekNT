package mc.mod.meknt.reg;

import mekanism.api.Upgrade;
import mekanism.common.item.ItemUpgrade;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ResourceType;

import net.minecraft.world.item.Item;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.consts.NTResDef;
import mc.mod.meknt.consts.NTUpgradeDef;

@SuppressWarnings("null")
public class MekNTItem {
    private MekNTItem() {}

    public static final ItemDeferredRegister REG = new ItemDeferredRegister(MekNT.MODID);
    public static final Table<ResourceType, NTResDef, ItemRegistryObject<Item>> RES = HashBasedTable.create();

    public static final ItemRegistryObject<Item> SUBCRITICAL_PU = REG.register("subcritical_pu");
    public static final ItemRegistryObject<Item> LENS_EXPLOSIVE = REG.register("lens_explosive");
    public static final ItemRegistryObject<Item> FISSION_CORE = REG.register("fission_core");
    public static final ItemRegistryObject<ItemUpgrade> OVERLOAD_UPGRADE = regUpgrade(NTUpgradeDef.OVERLOAD);

    static {
        for (ResourceType type : ResourceType.values()) {
            for (NTResDef res : NTResDef.values()) {
                if (type.getRegistryPrefix() != "enriched") RES.put(type, res, regRes(type, res));
            }
        }
    }

    private static ItemRegistryObject<ItemUpgrade> regUpgrade(Upgrade type) {
        return REG.registerItem("upgrade_" + type.getSerializedName(), properties -> new ItemUpgrade(type, properties));
    }

    private static ItemRegistryObject<Item> regRes(ResourceType type, IResource res) {
        return REG.register(type.getRegistryPrefix() + "_" + res.getRegistrySuffix());
    }
}