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
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.msr.MSRLogicAdapter;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.pwr.PWRLogicAdapter;
import mc.mod.meknt.tile.rbmk.RBMKCasing;
import mc.mod.meknt.tile.rbmk.RBMKLogicAdapter;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;

public class MekNTContainer {
        public static final ContainerTypeDeferredRegister REG = new ContainerTypeDeferredRegister(MekNT.MODID);

        public static final ContainerTypeRegistryObject<MekanismTileContainer<RTGTile>> RTG = REG
                        .custom("rtg", RTGTile.class).armorSideBar(-20, 11, 0).build();

        // MSR
        public static final ContainerTypeRegistryObject<MekanismTileContainer<MSRCasing>> MSR = REG
                        .custom("msr", MSRCasing.class).offset(10, 91).build();
        public static final ContainerTypeRegistryObject<EmptyTileContainer<MSRCasing>> MSR_STATS = REG
                        .registerEmpty("msr_stats", MSRCasing.class);
        public static final ContainerTypeRegistryObject<EmptyTileContainer<MSRLogicAdapter>> MSR_LOGIC_ADAPTER = REG
                        .registerEmpty(MekNTBlock.MSR_LOGIC_ADAPTER, MSRLogicAdapter.class);

        // PWR
        public static final ContainerTypeRegistryObject<MekanismTileContainer<PWRCasing>> PWR = REG
                        .custom("pwr", PWRCasing.class).offset(10, 91).build();
        public static final ContainerTypeRegistryObject<EmptyTileContainer<PWRCasing>> PWR_STATS = REG
                        .registerEmpty("pwr_stats", PWRCasing.class);
        public static final ContainerTypeRegistryObject<EmptyTileContainer<PWRLogicAdapter>> PWR_LOGIC_ADAPTER = REG
                        .registerEmpty(MekNTBlock.PWR_LOGIC_ADAPTER, PWRLogicAdapter.class);

        // RBMK
        public static final ContainerTypeRegistryObject<MekanismTileContainer<RBMKCasing>> RBMK = REG
                        .custom("rbmk", RBMKCasing.class).offset(10, 91).build();
        public static final ContainerTypeRegistryObject<EmptyTileContainer<RBMKCasing>> RBMK_STATS = REG
                        .registerEmpty("rbmk_stats", RBMKCasing.class);
        public static final ContainerTypeRegistryObject<EmptyTileContainer<RBMKLogicAdapter>> RBMK_LOGIC_ADAPTER = REG
                        .registerEmpty(MekNTBlock.RBMK_LOGIC_ADAPTER, RBMKLogicAdapter.class);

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
