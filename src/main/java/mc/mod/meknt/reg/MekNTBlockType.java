package mc.mod.meknt.reg;

import java.util.function.LongSupplier;

import com.google.common.base.Supplier;

import mc.mod.meknt.cfg.MekNTCfg;
import mc.mod.meknt.consts.MekNTBounding;
import mc.mod.meknt.consts.MekNTShape;
import mc.mod.meknt.consts.MekNTUpgrade;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.base.RadioactiveTankTier;
import mc.mod.meknt.base.Supply;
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
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.msr.MSRLogicAdapter;
import mc.mod.meknt.tile.msr.MSRPort;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.pwr.PWRLogicAdapter;
import mc.mod.meknt.tile.pwr.PWRPort;
import mc.mod.meknt.tile.attr.AttrFissionPortMode;
import mc.mod.meknt.tile.attr.AttrICFPortMode;
import mc.mod.meknt.tile.attr.AttrMCFPortMode;
import mc.mod.meknt.tile.attr.AttrHasMCFBounding;
import mc.mod.meknt.tile.icf.ICFCasing;
import mc.mod.meknt.tile.icf.ICFCtrl;
import mc.mod.meknt.tile.icf.ICFFocusMatrix;
import mc.mod.meknt.tile.icf.ICFPort;
import mc.mod.meknt.tile.mcf.MCFBounding;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mc.mod.meknt.tile.mcf.MCFConnector;
import mc.mod.meknt.tile.mcf.MCFCore;
import mc.mod.meknt.tile.mcf.MCFPort;
import mc.mod.meknt.tile.mcf.MCFStellartorCoil;
import mc.mod.meknt.tile.mcf.MCFTransformerCoil;
import mc.mod.meknt.tile.rbmk.RBMKCasing;
import mc.mod.meknt.tile.rbmk.RBMKLogicAdapter;
import mc.mod.meknt.tile.rbmk.RBMKPort;
import mekanism.api.Upgrade;
import mekanism.api.math.MathUtils;
import mekanism.api.text.ILangEntry;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeParticleFX;
import mekanism.common.block.attribute.AttributeStateActive;
import mekanism.common.block.attribute.AttributeStateFacing;
import mekanism.common.block.attribute.AttributeStateFacing.FacePlacementType;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.attribute.AttributeUpgradeSupport;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.block.attribute.Attributes;
import mekanism.common.block.attribute.Attributes.AttributeRedstoneEmitter;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.blocktype.BlockShapes;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.BlockTypeTile.BlockTileBuilder;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.content.blocktype.Machine.MachineBuilder;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.registries.MekanismSounds;
import mekanism.common.util.ChemicalUtil;
import mekanism.generators.common.content.blocktype.Generator;
import mekanism.generators.common.content.blocktype.Generator.GeneratorBuilder;
import mekanism.generators.common.registries.GeneratorsSounds;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * MekNTBlock
 */
public class MekNTBlockType {
        public static final Generator<RTGTile> RTG = GeneratorBuilder
                        .createGenerator(() -> MekNTTile.RTG, MekNTLang.DESC_RTG)
                        .withGui(() -> MekNTContainer.RTG, MekNTLang.RTG).withEnergyConfig(new LongSupplier() {
                                public long getAsLong() {
                                        return (long) (MekNTCfg.COMMON.RTG_GEN_FACTOR.get() * 16000l);
                                }
                        }).with(new AttributeStateFacing(BlockStateProperties.FACING, FacePlacementType.SELECTED_FACE))
                        .withCustomShape(MekNTShape.RTG).replace(Attributes.ACTIVE).build();

        public static final BlockTypeTile<MSRCasing> MSR_CASING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MSR_CASING, MekNTLang.DESC_MSR_CASING)
                        .withGui(() -> MekNTContainer.MSR, MekNTLang.MSR)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .build();

        public static final BlockTypeTile<MSRPort> MSR_PORT = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MSR_PORT, MekNTLang.DESC_MSR_PORT)
                        .withGui(() -> MekNTContainer.MSR, MekNTLang.MSR)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("msrPort")
                        .with(new Attribute[] { new AttrFissionPortMode() })
                        .build();

        @SuppressWarnings("null")
        public static final BlockTypeTile<MSRLogicAdapter> MSR_LOGIC_ADAPTER = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MSR_LOGIC_ADAPTER, MekNTLang.DESC_MSR_LOGIC_ADAPTER)
                        .withGui(() -> MekNTContainer.MSR_LOGIC_ADAPTER, MekNTLang.MSR_LOGIC_ADAPTER)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("msrLogicAdapter")
                        .with(new Attribute[] { Attributes.REDSTONE })
                        .with(new AttributeRedstoneEmitter<>(MSRLogicAdapter::getRedstoneLevel))
                        .build();

        public static final BlockTypeTile<PWRCasing> PWR_CASING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.PWR_CASING, MekNTLang.DESC_PWR_CASING)
                        .withGui(() -> MekNTContainer.PWR, MekNTLang.PWR)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .build();

        public static final BlockTypeTile<PWRPort> PWR_PORT = BlockTileBuilder
                        .createBlock(() -> MekNTTile.PWR_PORT, MekNTLang.DESC_PWR_PORT)
                        .withGui(() -> MekNTContainer.PWR, MekNTLang.PWR)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("pwrPort")
                        .with(new Attribute[] { new AttrFissionPortMode() })
                        .build();

        @SuppressWarnings("null")
        public static final BlockTypeTile<PWRLogicAdapter> PWR_LOGIC_ADAPTER = BlockTileBuilder
                        .createBlock(() -> MekNTTile.PWR_LOGIC_ADAPTER, MekNTLang.DESC_PWR_LOGIC_ADAPTER)
                        .withGui(() -> MekNTContainer.PWR_LOGIC_ADAPTER, MekNTLang.PWR_LOGIC_ADAPTER)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("pwrLogicAdapter")
                        .with(new Attribute[] { Attributes.REDSTONE })
                        .with(new AttributeRedstoneEmitter<>(PWRLogicAdapter::getRedstoneLevel))
                        .build();

        public static final BlockTypeTile<RBMKCasing> RBMK_CASING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.RBMK_CASING, MekNTLang.DESC_RBMK_CASING)
                        .withGui(() -> MekNTContainer.RBMK, MekNTLang.RBMK)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .build();

        public static final BlockTypeTile<RBMKPort> RBMK_PORT = BlockTileBuilder
                        .createBlock(() -> MekNTTile.RBMK_PORT, MekNTLang.DESC_RBMK_PORT)
                        .withGui(() -> MekNTContainer.RBMK, MekNTLang.RBMK)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("rbmkPort")
                        .with(new Attribute[] { new AttrFissionPortMode() })
                        .build();

        @SuppressWarnings("null")
        public static final BlockTypeTile<RBMKLogicAdapter> RBMK_LOGIC_ADAPTER = BlockTileBuilder
                        .createBlock(() -> MekNTTile.RBMK_LOGIC_ADAPTER, MekNTLang.DESC_RBMK_LOGIC_ADAPTER)
                        .withGui(() -> MekNTContainer.RBMK_LOGIC_ADAPTER, MekNTLang.RBMK_LOGIC_ADAPTER)
                        .withSound(GeneratorsSounds.FISSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("rbmkLogicAdapter")
                        .with(new Attribute[] { Attributes.REDSTONE })
                        .with(new AttributeRedstoneEmitter<>(RBMKLogicAdapter::getRedstoneLevel))
                        .build();

        public static final BlockTypeTile<ICFCasing> ICF_CASING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.ICF_CASING, MekNTLang.DESC_ICF_CASING)
                        .withGui(() -> MekNTContainer.ICF, MekNTLang.ICF_CASING)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("icfCasing")
                        .build();

        public static final BlockTypeTile<ICFPort> ICF_PORT = BlockTileBuilder
                        .createBlock(() -> MekNTTile.ICF_PORT, MekNTLang.DESC_ICF_PORT)
                        .withGui(() -> MekNTContainer.ICF, MekNTLang.ICF_PORT)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("icfPort")
                        .with(new Attribute[] { new AttrICFPortMode() })
                        .build();

        public static final BlockTypeTile<ICFCtrl> ICF_CTRL = BlockTileBuilder
                        .createBlock(() -> MekNTTile.ICF_CTRL, MekNTLang.DESC_ICF_CTRL)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("icfCtrl")
                        .with(Attributes.ACTIVE)
                        .build();

        public static final BlockTypeTile<ICFFocusMatrix> ICF_FOCUS_MATRIX = BlockTileBuilder
                        .createBlock(() -> MekNTTile.ICF_FOCUS_MATRIX, MekNTLang.DESC_ICF_FOCUS_MATRIX)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("icfFocusMatrix")
                        .build();

        public static final BlockTypeTile<MCFCasing> MCF_CASING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_CASING, MekNTLang.DESC_MCF_CASING)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("mcfCasing")
                        .build();

        public static final BlockTypeTile<MCFCore> MCF_CORE = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_CORE, MekNTLang.DESC_MCF_CORE)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .with(new Attribute[] { Attributes.ACTIVE,
                                        new AttributeStateFacing(BlockStateProperties.HORIZONTAL_FACING,
                                                        FacePlacementType.PLAYER_LOCATION) })
                        .with(new AttrHasMCFBounding())
                        .withCustomShape(MekNTShape.MCF_CORE)
                        .withComputerSupport("mcfCore")
                        .build();

        public static final BlockTypeTile<MCFBounding> MCF_BOUNDING = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_BOUNDING, MekNTLang.DESC_TECHNICAL_BLOCK)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .build();

        public static final BlockTypeTile<MCFConnector> MCF_CONNECTOR = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_CONNECTOR, MekNTLang.DESC_MCF_CONNECTOR)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .with(new Attribute[] { new AttributeStateFacing(BlockStateProperties.HORIZONTAL_FACING,
                                        FacePlacementType.SELECTED_FACE) })
                        .withComputerSupport("mcfConnector")
                        .withCustomShape(MekNTShape.MCF_CONNECTOR)
                        .build();

        public static final BlockTypeTile<MCFStellartorCoil> MCF_STELLARTOR_COIL = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_STELLARTOR_COIL, MekNTLang.DESC_MCF_STELLARTOR_COIL)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .with(new Attribute[] { new AttributeStateFacing(BlockStateProperties.HORIZONTAL_FACING,
                                        FacePlacementType.PLAYER_LOCATION) })
                        .withComputerSupport("mcfStellartorCoil")
                        .build();

        public static final BlockTypeTile<MCFTransformerCoil> MCF_TRANSFORMER_COIL = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_TRANSFORMER_COIL, MekNTLang.DESC_MCF_TRANSFORMER_COIL)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("mcfTransformerCoil")
                        .build();

        public static final BlockTypeTile<MCFPort> MCF_PORT = BlockTileBuilder
                        .createBlock(() -> MekNTTile.MCF_PORT, MekNTLang.DESC_MCF_PORT)
                        .withGui(() -> MekNTContainer.MCF, MekNTLang.MCF)
                        .withSound(GeneratorsSounds.FUSION_REACTOR)
                        .externalMultiblock()
                        .withComputerSupport("mcfPort")
                        .with(new Attribute[] { new AttrMCFPortMode() })
                        .build();

        public static final BlockTypeTile<PulseLaser> PULSE_LASER = BlockTileBuilder
                        .createBlock(() -> MekNTTile.PULSE_LASER, MekNTLang.DESCRIPTION_PULSE_LASER)
                        .withEnergyConfig(Supply.const_long(640000l))
                        .withSound(MekanismSounds.LASER)
                        .with(new Attribute[] { Attributes.ACTIVE,
                                        new AttributeStateFacing(BlockStateProperties.FACING,
                                                        FacePlacementType.SELECTED_FACE),
                                        Attributes.SECURITY })
                        .withCustomShape(MekNTShape.PULSE_LASER)
                        .withComputerSupport("laser").build();

        public static final Machine<ArcFurnace> ARC_FURNACE = MachineBuilder
                        .createMachine(() -> MekNTTile.ARC_FURNACE, MekNTLang.DESC_ARC_FURNACE)
                        .withGui(() -> MekNTContainer.ARC_FURNACE, MekNTLang.ARC_FURNACE)
                        .withEnergyConfig(Supply.const_long(640000l))
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY })
                        .withCustomShape(MekNTShape.ARC_FURNACE)
                        .with(new Attribute[] { MekNTBounding.B323 })
                        .withComputerSupport("arcFurnace")
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<Compressor> COMPRESSOR = MachineBuilder
                        .createMachine(() -> MekNTTile.COMPRESSOR, MekNTLang.DESC_COMPRESSOR)
                        .withGui(() -> MekNTContainer.COMPRESSOR, MekNTLang.COMPRESSOR)
                        .withEnergyConfig(Supply.const_long(640000l))
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY, MekNTUpgrade.OVERLOAD })
                        .withSideConfig(TransmissionType.CHEMICAL)
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("compressor")
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<CombustionChamber> COMBUSTION_CHAMBER = MachineBuilder
                        .createMachine(() -> MekNTTile.COMBUSTION_CHAMBER, MekNTLang.DESC_COMBUSTION_CHAMBER)
                        .withGui(() -> MekNTContainer.COMBUSTION_CHAMBER, MekNTLang.COMBUSTION_CHAMBER)
                        .withEnergyConfig(Supply.const_long(640000l))
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED })
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("combustionChamber")
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<CVDChamber> CVD_CHAMBER = MachineBuilder
                        .createMachine(() -> MekNTTile.CVD_CHAMBER, MekNTLang.DESC_CVD_CHAMBER)
                        .withGui(() -> MekNTContainer.CVD_CHAMBER, MekNTLang.CVD_CHAMBER)
                        .withEnergyConfig(Supply.const_long(640000l))
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED })
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("combustionChamber")
                        .withSideConfig(TransmissionType.CHEMICAL, TransmissionType.ITEM)
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<Electrolyzer> ELECTROLYZER = MachineBuilder
                        .createMachine(() -> MekNTTile.ELECTROLYZER, MekNTLang.DESC_ELECTROLYZER)
                        .withGui(() -> MekNTContainer.ELECTROLYZER, MekNTLang.ELECTROLYZER)
                        .withEnergyConfig(() -> MathUtils.multiplyClamped(2, ChemicalUtil.hydrogenEnergyDensity()),
                                        MekanismConfig.storage.electrolyticSeparator)
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY })
                        .withSideConfig(TransmissionType.CHEMICAL, TransmissionType.ITEM, TransmissionType.FLUID)
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("gasElectrolyzer")
                        .withSound(MekanismSounds.ELECTROLYTIC_SEPARATOR)
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<Centrifuge> CENTRIFUGE = MachineBuilder
                        .createMachine(() -> MekNTTile.CENTRIFUGE, MekNTLang.CENTRIFUGE)
                        .withGui(() -> MekNTContainer.CENTRIFUGE, MekNTLang.CENTRIFUGE)
                        .withEnergyConfig(() -> MekanismConfig.storage.isotopicCentrifuge.getAsLong())
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY, MekNTUpgrade.OVERLOAD })
                        .withSideConfig(TransmissionType.CHEMICAL, TransmissionType.ITEM, TransmissionType.ENERGY)
                        .withCustomShape(MekNTShape.CENTRIFUGE)
                        .withComputerSupport("centrifuge")
                        .with(new Attribute[] { MekNTBounding.B121 })
                        .withSound(MekanismSounds.ISOTOPIC_CENTRIFUGE)
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<Melter> MELTER = MachineBuilder
                        .createMachine(() -> MekNTTile.MELTER, MekNTLang.MELTER)
                        .withGui(() -> MekNTContainer.MELTER, MekNTLang.MELTER)
                        .withEnergyConfig(() -> MekanismConfig.storage.energizedSmelter.getAsLong())
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY })
                        .withSideConfig(TransmissionType.FLUID, TransmissionType.ITEM)
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("melter")
                        .withSound(MekanismSounds.ENERGIZED_SMELTER)
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final Machine<Mixer> MIXER = MachineBuilder
                        .createMachine(() -> MekNTTile.MIXER, MekNTLang.MIXER)
                        .withGui(() -> MekNTContainer.MIXER, MekNTLang.MIXER)
                        .withEnergyConfig(() -> MekanismConfig.storage.energizedSmelter.getAsLong())
                        .withSupportedUpgrades(new Upgrade[] { Upgrade.SPEED, Upgrade.ENERGY })
                        .withSideConfig(TransmissionType.FLUID, TransmissionType.ITEM)
                        .withCustomShape(MekNTShape.BLOCK)
                        .withComputerSupport("melter")
                        .withSound(MekanismSounds.CHEMICAL_INFUSER)
                        .replace(new Attribute[] { Attributes.ACTIVE })
                        .build();

        public static final BlockTypeTile<IrradiationAssembly> IRRADIATION_ASSEMBLY = BlockTileBuilder
                        .createBlock(() -> MekNTTile.IRRADIATION_ASSEMBLY, MekNTLang.DESC_IRRADIATION_ASSEMBLY)
                        .internalMultiblock()
                        .withCustomShape(MekNTShape.BLOCK)
                        .build();

        public static final Machine<RadioactiveTank> BASIC_RADIOACTIVE_TANK = createRadioactiveTank(
                        RadioactiveTankTier.BASIC,
                        () -> MekNTTile.BASIC_RADIOACTIVE_TANK,
                        () -> MekNTBlock.ADVANCED_RADIOACTIVE_TANK);
        public static final Machine<RadioactiveTank> ADVANCED_RADIOACTIVE_TANK = createRadioactiveTank(
                        RadioactiveTankTier.ADVANCED, () -> MekNTTile.ADVANCED_RADIOACTIVE_TANK,
                        () -> MekNTBlock.ELITE_RADIOACTIVE_TANK);
        public static final Machine<RadioactiveTank> ELITE_RADIOACTIVE_TANK = createRadioactiveTank(
                        RadioactiveTankTier.ELITE,
                        () -> MekNTTile.ELITE_RADIOACTIVE_TANK, () -> MekNTBlock.ULTIMATE_RADIOACTIVE_TANK);
        public static final Machine<RadioactiveTank> ULTIMATE_RADIOACTIVE_TANK = createRadioactiveTank(
                        RadioactiveTankTier.ULTIMATE, () -> MekNTTile.ULTIMATE_RADIOACTIVE_TANK,
                        null);
        public static final Machine<RadioactiveTank> CREATIVE_RADIOACTIVE_TANK = createRadioactiveTank(
                        RadioactiveTankTier.CREATIVE, () -> MekNTTile.CREATIVE_RADIOACTIVE_TANK,
                        null);

        @SuppressWarnings({ "rawtypes", "unchecked" })
        private static <TILE extends RadioactiveTank> Machine<TILE> createRadioactiveTank(RadioactiveTankTier tier,
                        Supplier<TileEntityTypeRegistryObject<TILE>> tile,
                        Supplier<BlockRegistryObject<?, ?>> upgradeBlock) {
                return  (Machine<TILE>) MachineBuilder
                                .createMachine(tile, MekNTLang.DESC_RADIOACTIVE_TANK)
                                .withGui(() -> MekNTContainer.RADIOACTIVE_TANK, new ILangEntry() {

                                        @Override
                                        public String getTranslationKey() {
                                                return "block.meknt." + tier.name().toLowerCase() + "_radioactive_tank";
                                        }
                                        
                                })
                                .withCustomShape(BlockShapes.CHEMICAL_TANK)
                                .with(new Attribute[] { new AttributeTier(tier),
                                                new AttributeUpgradeable(upgradeBlock) })
                                .withSideConfig(new TransmissionType[] { TransmissionType.CHEMICAL,
                                                TransmissionType.ITEM })
                                .without(new Class[] { AttributeParticleFX.class, AttributeStateActive.class,
                                                AttributeUpgradeSupport.class })
                                .withComputerSupport(tier, "ChemicalTank").build();
        }
}
