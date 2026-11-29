package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.item.RadioactiveTankItem;
import mc.mod.meknt.tile.ArcFurnace;
import mc.mod.meknt.tile.CVDChamber;
import mc.mod.meknt.tile.Centrifuge;
import mc.mod.meknt.tile.CombustionChamber;
import mc.mod.meknt.tile.Compressor;
import mc.mod.meknt.tile.Electrolyzer;
import mc.mod.meknt.tile.IrradiationAssembly;
import mc.mod.meknt.tile.Melter;
import mc.mod.meknt.tile.Mixer;
import mc.mod.meknt.tile.PulseLaser;
import mc.mod.meknt.tile.RTGTile;
import mc.mod.meknt.tile.RadioactiveTank;
import mc.mod.meknt.tile.icf.ICFCasing;
import mc.mod.meknt.tile.icf.ICFCtrl;
import mc.mod.meknt.tile.icf.ICFFocusMatrix;
import mc.mod.meknt.tile.icf.ICFPort;
import mc.mod.meknt.tile.mcf.MCFBounding;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mc.mod.meknt.tile.mcf.MCFConnector;
import mc.mod.meknt.tile.mcf.MCFCore;
import mc.mod.meknt.tile.mcf.MCFPort;
import mc.mod.meknt.tile.mcf.MCFTransformerCoil;
import mc.mod.meknt.tile.mcf.MCFStellartorCoil;
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.msr.MSRLogicAdapter;
import mc.mod.meknt.tile.msr.MSRPort;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.pwr.PWRLogicAdapter;
import mc.mod.meknt.tile.pwr.PWRPort;
import mc.mod.meknt.tile.rbmk.RBMKCasing;
import mc.mod.meknt.tile.rbmk.RBMKLogicAdapter;
import mc.mod.meknt.tile.rbmk.RBMKPort;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;
import net.neoforged.neoforge.capabilities.BlockCapability;

public class MekNTTile {
      public static final TileEntityTypeDeferredRegister REG = new TileEntityTypeDeferredRegister(MekNT.MODID);

      public static final TileEntityTypeRegistryObject<RTGTile> RTG = REG
                  .mekBuilder(MekNTBlock.RTG, RTGTile::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MSRCasing> MSR_CASING = REG
                  .mekBuilder(MekNTBlock.MSR_CASING, MSRCasing::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MSRPort> MSR_PORT = REG
                  .mekBuilder(MekNTBlock.MSR_PORT, MSRPort::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MSRLogicAdapter> MSR_LOGIC_ADAPTER = REG
                  .mekBuilder(MekNTBlock.MSR_LOGIC_ADAPTER, MSRLogicAdapter::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<PWRCasing> PWR_CASING = REG
                  .mekBuilder(MekNTBlock.PWR_CASING, PWRCasing::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<PWRPort> PWR_PORT = REG
                  .mekBuilder(MekNTBlock.PWR_PORT, PWRPort::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<PWRLogicAdapter> PWR_LOGIC_ADAPTER = REG
                  .mekBuilder(MekNTBlock.PWR_LOGIC_ADAPTER, PWRLogicAdapter::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<RBMKCasing> RBMK_CASING = REG
                  .mekBuilder(MekNTBlock.RBMK_CASING, RBMKCasing::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<RBMKPort> RBMK_PORT = REG
                  .mekBuilder(MekNTBlock.RBMK_PORT, RBMKPort::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<RBMKLogicAdapter> RBMK_LOGIC_ADAPTER = REG
                  .mekBuilder(MekNTBlock.RBMK_LOGIC_ADAPTER, RBMKLogicAdapter::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<ICFCasing> ICF_CASING = REG
                  .mekBuilder(MekNTBlock.ICF_CASING, ICFCasing::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<ICFPort> ICF_PORT = REG
                  .mekBuilder(MekNTBlock.ICF_PORT, ICFPort::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<ICFCtrl> ICF_CTRL = REG
                  .mekBuilder(MekNTBlock.ICF_CTRL, ICFCtrl::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<ICFFocusMatrix> ICF_FOCUS_MATRIX = REG
                  .mekBuilder(MekNTBlock.ICF_FOCUS_MATRIX, ICFFocusMatrix::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.LASER_RECEPTOR)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFCasing> MCF_CASING = REG
                  .mekBuilder(MekNTBlock.MCF_CASING, MCFCasing::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFCore> MCF_CORE = REG
                  .mekBuilder(MekNTBlock.MCF_CORE, MCFCore::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFConnector> MCF_CONNECTOR = REG
                  .mekBuilder(MekNTBlock.MCF_CONNECTOR, MCFConnector::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFStellartorCoil> MCF_STELLARTOR_COIL = REG
                  .mekBuilder(MekNTBlock.MCF_STELLARTOR_COIL, MCFStellartorCoil::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFTransformerCoil> MCF_TRANSFORMER_COIL = REG
                  .mekBuilder(MekNTBlock.MCF_TRANSFORMER_COIL, MCFTransformerCoil::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFPort> MCF_PORT = REG
                  .mekBuilder(MekNTBlock.MCF_PORT, MCFPort::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<MCFBounding> MCF_BOUNDING = REG
                  .mekBuilder(MekNTBlock.MCF_BOUNDING, MCFBounding::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIGURABLE)
                  .build();

      public static final TileEntityTypeRegistryObject<ArcFurnace> ARC_FURNACE = REG
                  .mekBuilder(MekNTBlock.ARC_FURNACE, ArcFurnace::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<Compressor> COMPRESSOR = REG
                  .mekBuilder(MekNTBlock.COMPRESSOR, Compressor::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<CombustionChamber> COMBUSTION_CHAMBER = REG
                  .mekBuilder(MekNTBlock.COMBUSTION_CHAMBER, CombustionChamber::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<CVDChamber> CVD_CHAMBER = REG
                  .mekBuilder(MekNTBlock.CVD_CHAMBER, CVDChamber::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<Electrolyzer> ELECTROLYZER = REG
                  .mekBuilder(MekNTBlock.ELECTROLYZER, Electrolyzer::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<Centrifuge> CENTRIFUGE = REG
                  .mekBuilder(MekNTBlock.CENTRIFUGE, Centrifuge::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<Melter> MELTER = REG
                  .mekBuilder(MekNTBlock.MELTER, Melter::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<Mixer> MIXER = REG
                  .mekBuilder(MekNTBlock.MIXER, Mixer::new)
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .without(new BlockCapability[] { Capabilities.ITEM.block() }).build();

      public static final TileEntityTypeRegistryObject<IrradiationAssembly> IRRADIATION_ASSEMBLY = REG
                  .mekBuilder(MekNTBlock.IRRADIATION_ASSEMBLY, IrradiationAssembly::new)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .build();

      public static final TileEntityTypeRegistryObject<PulseLaser> PULSE_LASER = REG
                  .mekBuilder(MekNTBlock.PULSE_LASER, PulseLaser::new)
                  .clientTicker(TileEntityMekanism::tickClient).serverTicker(TileEntityMekanism::tickServer)
                  .build();

      public static final TileEntityTypeRegistryObject<RadioactiveTank> BASIC_RADIOACTIVE_TANK = regRadioactiveTank(MekNTBlock.BASIC_RADIOACTIVE_TANK);
      public static final TileEntityTypeRegistryObject<RadioactiveTank> ADVANCED_RADIOACTIVE_TANK = regRadioactiveTank(MekNTBlock.ADVANCED_RADIOACTIVE_TANK);
      public static final TileEntityTypeRegistryObject<RadioactiveTank> ELITE_RADIOACTIVE_TANK = regRadioactiveTank(MekNTBlock.ELITE_RADIOACTIVE_TANK);
      public static final TileEntityTypeRegistryObject<RadioactiveTank> ULTIMATE_RADIOACTIVE_TANK = regRadioactiveTank(MekNTBlock.ULTIMATE_RADIOACTIVE_TANK);
      public static final TileEntityTypeRegistryObject<RadioactiveTank> CREATIVE_RADIOACTIVE_TANK = regRadioactiveTank(MekNTBlock.CREATIVE_RADIOACTIVE_TANK);

      private static TileEntityTypeRegistryObject<RadioactiveTank> regRadioactiveTank(BlockRegistryObject<?, RadioactiveTankItem> block) {
      return REG.mekBuilder(block, (pos, state) -> new RadioactiveTank(block, pos, state)).serverTicker(TileEntityMekanism::tickServer).withSimple(Capabilities.CONFIG_CARD).build();
   }
}
