package mc.mod.meknt.reg;

import mekanism.api.Upgrade;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.chemical.ChemicalTanksBuilder;
import mekanism.common.item.ItemUpgrade;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ResourceType;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import net.minecraft.world.item.Item;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.base.ChemRecipePred;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.consts.MekNTRes;
import mc.mod.meknt.consts.MekNTUpgrade;
import mc.mod.meknt.item.ICFPellet;
import mc.mod.meknt.item.Jinkela;

@SuppressWarnings("null")
public class MekNTItem {
    private MekNTItem() {}

    public static final ItemDeferredRegister REG = new ItemDeferredRegister(MekNT.MODID);
    public static final Table<ResourceType, MekNTRes, ItemRegistryObject<Item>> RES = HashBasedTable.create();

    public static final ItemRegistryObject<Item> SUBCRITICAL_PU = REG.register("subcritical_pu");
    public static final ItemRegistryObject<Item> LENS_EXPLOSIVE = REG.register("lens_explosive");
    public static final ItemRegistryObject<Item> FISSION_CORE = REG.register("fission_core");
    public static final ItemRegistryObject<ItemUpgrade> OVERLOAD_UPGRADE = regUpgrade(MekNTUpgrade.OVERLOAD);
    
    public static final ItemRegistryObject<ICFPellet> ICF_PELLET = REG.registerItem("icf_pellet", ICFPellet::new)
        .addAttachedContainerCapabilities(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder.builder()
                .addInternalStorage(Supply.const_long(0), Supply.const_long(65535),
                      new ChemRecipePred<>(MekNTRecipe.FUSION.TYPE.get(), r -> r.in())
                    ).build(), MekanismGeneratorsConfig.generators);

    public static final ItemRegistryObject<Item> UO2 = REG.register("uo2");
    public static final ItemRegistryObject<Item> UF4 = REG.register("uf4");
    public static final ItemRegistryObject<Item> THO2 = REG.register("tho2");
    public static final ItemRegistryObject<Item> THF4 = REG.register("thf4");

    public static final ItemRegistryObject<Item> SE_UF4 = REG.register("se_uf4");
    public static final ItemRegistryObject<Item> LE_UF4 = REG.register("le_uf4");
    public static final ItemRegistryObject<Item> ME_UF4 = REG.register("me_uf4");
    public static final ItemRegistryObject<Item> DEPLETED_UF4 = REG.register("depleted_uf4");
    public static final ItemRegistryObject<Item> SE_UO2 = REG.register("se_uo2");
    public static final ItemRegistryObject<Item> LE_UO2 = REG.register("le_uo2");
    public static final ItemRegistryObject<Item> DEPLETED_UO2 = REG.register("depleted_uo2");

    public static final ItemRegistryObject<Item> DEPLETED_URANIUM_INGOT = REG.register("depleted_uranium_ingot");
    public static final ItemRegistryObject<Item> DEPLETED_URANIUM_NUGGET = REG.register("depleted_uranium_nugget");
    public static final ItemRegistryObject<Jinkela> JINKELA = REG.registerItem("jinkela", Jinkela::new);
    public static final ItemRegistryObject<Item> BERYLIUM_DUST = REG.register("berylite_dust");
    public static final ItemRegistryObject<Item> SIO2_DUST = REG.register("sio2");
    public static final ItemRegistryObject<Item> NA3ALF6_DUST = REG.register("na3alf6");
    public static final ItemRegistryObject<Item> BEOH2 = REG.register("beoh2");
    public static final ItemRegistryObject<Item> BEO = REG.register("beo");
    public static final ItemRegistryObject<Item> BEF2 = REG.register("bef2");
    public static final ItemRegistryObject<Item> BERYLLIUM_DUST = REG.register("beryllium_dust");
    public static final ItemRegistryObject<Item> BERYLLIUM_INGOT = REG.register("beryllium_ingot");
    public static final ItemRegistryObject<Item> SUPERCONDUCTIVE_ALLOY = REG.register("superconductive_alloy");

    static {
        for (ResourceType type : ResourceType.values()) {
            for (MekNTRes res : MekNTRes.values()) {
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