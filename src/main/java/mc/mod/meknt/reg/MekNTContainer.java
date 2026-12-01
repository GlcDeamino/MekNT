package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.tile.ArcFurnace;
import mc.mod.meknt.tile.CVDChamber;
import mc.mod.meknt.tile.Centrifuge;
import mc.mod.meknt.tile.CombustionChamber;
import mc.mod.meknt.tile.Compressor;
import mc.mod.meknt.tile.Electrolyzer;
import mc.mod.meknt.tile.Melter;
import mc.mod.meknt.tile.Mixer;
import mc.mod.meknt.tile.RTGTile;
import mc.mod.meknt.tile.RadioactiveTank;
import mc.mod.meknt.tile.icf.ICFCasing;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;

public class MekNTContainer {
        public static final ContainerTypeDeferredRegister REG = new ContainerTypeDeferredRegister(MekNT.MODID);

        public static final ContainerTypeRegistryObject<MekanismTileContainer<RTGTile>> RTG = REG
                        .custom("rtg", RTGTile.class).armorSideBar(-20, 11, 0).build();

        // ICF
        public static final ContainerTypeRegistryObject<MekanismTileContainer<ICFCasing>> ICF = REG
                        .custom("icf", ICFCasing.class).build();

        // MCF
        public static final ContainerTypeRegistryObject<MekanismTileContainer<MCFCasing>> MCF = REG
                        .custom("mcf", MCFCasing.class).offset(10, 91).build();

        // 机器
        public static final ContainerTypeRegistryObject<MekanismTileContainer<ArcFurnace>> ARC_FURNACE = REG
                        .custom("arc_furnace", ArcFurnace.class).offset(0, 76).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<Compressor>> COMPRESSOR = REG
                        .custom("compressor", Compressor.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<CombustionChamber>> COMBUSTION_CHAMBER = REG
                        .custom("combustion_chamber", CombustionChamber.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<CVDChamber>> CVD_CHAMBER = REG
                        .custom("cvd_chamber", CVDChamber.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<Electrolyzer>> ELECTROLYZER = REG
                        .custom("electrolyzer", Electrolyzer.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<Centrifuge>> CENTRIFUGE = REG
                        .custom("centrifuge", Centrifuge.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<Melter>> MELTER = REG
                        .custom("melter", Melter.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<Mixer>> MIXER = REG
                        .custom("mixer", Mixer.class).build();
        public static final ContainerTypeRegistryObject<MekanismTileContainer<RadioactiveTank>> RADIOACTIVE_TANK = REG
                        .custom("radioactive_tank", RadioactiveTank.class).armorSideBar().build();
}
