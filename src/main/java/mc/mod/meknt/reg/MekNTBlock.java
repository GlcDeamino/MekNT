package mc.mod.meknt.reg;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.attach.CompBakedRadioactiveTank;
import mc.mod.meknt.block.DescBlock;
import mc.mod.meknt.block.DiepiLeadBlock;
import mc.mod.meknt.block.MCFBoundingBlock;
import mc.mod.meknt.block.MCFCoreBlock;
import mc.mod.meknt.block.NukeBlock;
import mc.mod.meknt.consts.MekNTAttach;
import mc.mod.meknt.consts.MekNTRes;
import mc.mod.meknt.consts.MekNTResBlock;
import mc.mod.meknt.consts.MekNTResInfo;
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
import mc.mod.meknt.tile.mcf.MCFCasing;
import mc.mod.meknt.tile.mcf.MCFConnector;
import mc.mod.meknt.tile.mcf.MCFPort;
import mc.mod.meknt.tile.mcf.MCFStellartorCoil;
import mc.mod.meknt.tile.mcf.MCFTransformerCoil;
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.msr.MSRLogicAdapter;
import mc.mod.meknt.tile.msr.MSRPort;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.pwr.PWRLogicAdapter;
import mc.mod.meknt.tile.pwr.PWRPort;
import mc.mod.meknt.tile.rbmk.RBMKCasing;
import mc.mod.meknt.tile.rbmk.RBMKLogicAdapter;
import mc.mod.meknt.tile.rbmk.RBMKPort;
import mekanism.api.tier.ITier;
import mekanism.common.attachments.component.AttachedEjector;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.fluid.FluidTanksBuilder;
import mekanism.common.attachments.containers.chemical.ChemicalTanksBuilder;
import mekanism.common.attachments.containers.item.ItemSlotsBuilder;
import mekanism.common.block.BlockOre;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.interfaces.IHasDescription;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.ItemBlockMekanism;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.resource.BlockResourceInfo;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ore.OreBlockType;
import mekanism.common.resource.ore.OreType;
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import mekanism.common.tile.machine.TileEntityElectrolyticSeparator;
import mekanism.common.tile.machine.TileEntityIsotopicCentrifuge;
import mekanism.generators.common.content.blocktype.Generator;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MekNTBlock {

        private MekNTBlock() {
        }

        public static class RegGroup {

                public final BlockDeferredRegister MEK; // 该注册器对 Mekansim 兼容性更好，但会注册物品形式方块
                public final DeferredRegister.Blocks VANILLA; // 使用该注册器可以避免方块具有物品形式

                @SuppressWarnings("null")
                public RegGroup(String modid) {
                        MEK = new BlockDeferredRegister(modid);
                        VANILLA = DeferredRegister.createBlocks(modid);
                }

                @SuppressWarnings("null")
                public void register(IEventBus bus) {
                        MEK.register(bus);
                        VANILLA.register(bus);
                }

                public <BLOCK extends Block & IHasDescription> BlockRegistryObject<BLOCK, ItemBlockTooltip<BLOCK>> registerDetails(
                                String name, Supplier<? extends BLOCK> supplier) {
                        return MEK.registerDetails(name, supplier);
                }
        }

        public static final RegGroup REG = new RegGroup(MekNT.MODID);

        public static final Map<IResource, BlockRegistryObject<?, ?>> RES_BLOCKS = new LinkedHashMap<>();

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<RTGTile, Generator<RTGTile>>, ItemBlockTooltip<BlockTileModel<RTGTile, Generator<RTGTile>>>> RTG = REG
                        .registerDetails("rtg",
                                        () -> new BlockTileModel<>(MekNTBlockType.RTG,
                                                        properties -> properties.mapColor(MapColor.METAL)))
                        .forItemHolder(holder -> holder.addAttachmentOnlyContainers(ContainerType.ITEM,
                                        () -> ItemSlotsBuilder.builder().addEnergy().build()));

        // MSR
        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MSRCasing>, ItemBlockTooltip<BlockBasicMultiblock<MSRCasing>>> MSR_CASING = REG
                        .registerDetails(
                                        "msr_casing", () -> new BlockBasicMultiblock<>(MekNTBlockType.MSR_CASING,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MSRPort>, ItemBlockTooltip<BlockBasicMultiblock<MSRPort>>> MSR_PORT = REG
                        .registerDetails(
                                        "msr_port", () -> new BlockBasicMultiblock<>(MekNTBlockType.MSR_PORT,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MSRLogicAdapter>, ItemBlockTooltip<BlockBasicMultiblock<MSRLogicAdapter>>> MSR_LOGIC_ADAPTER = REG
                        .registerDetails(
                                        "msr_logic_adapter",
                                        () -> new BlockBasicMultiblock<>(MekNTBlockType.MSR_LOGIC_ADAPTER,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        // PWR
        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<PWRCasing>, ItemBlockTooltip<BlockBasicMultiblock<PWRCasing>>> PWR_CASING = REG
                        .registerDetails(
                                        "pwr_casing", () -> new BlockBasicMultiblock<>(MekNTBlockType.PWR_CASING,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<PWRPort>, ItemBlockTooltip<BlockBasicMultiblock<PWRPort>>> PWR_PORT = REG
                        .registerDetails(
                                        "pwr_port", () -> new BlockBasicMultiblock<>(MekNTBlockType.PWR_PORT,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<PWRLogicAdapter>, ItemBlockTooltip<BlockBasicMultiblock<PWRLogicAdapter>>> PWR_LOGIC_ADAPTER = REG
                        .registerDetails(
                                        "pwr_logic_adapter",
                                        () -> new BlockBasicMultiblock<>(MekNTBlockType.PWR_LOGIC_ADAPTER,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        // RBMK
        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<RBMKCasing>, ItemBlockTooltip<BlockBasicMultiblock<RBMKCasing>>> RBMK_CASING = REG
                        .registerDetails(
                                        "rbmk_casing", () -> new BlockBasicMultiblock<>(MekNTBlockType.RBMK_CASING,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<RBMKPort>, ItemBlockTooltip<BlockBasicMultiblock<RBMKPort>>> RBMK_PORT = REG
                        .registerDetails(
                                        "rbmk_port", () -> new BlockBasicMultiblock<>(MekNTBlockType.RBMK_PORT,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<RBMKLogicAdapter>, ItemBlockTooltip<BlockBasicMultiblock<RBMKLogicAdapter>>> RBMK_LOGIC_ADAPTER = REG
                        .registerDetails(
                                        "rbmk_logic_adapter",
                                        () -> new BlockBasicMultiblock<>(MekNTBlockType.RBMK_LOGIC_ADAPTER,
                                                        properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<ICFCasing>, ItemBlockTooltip<BlockBasicMultiblock<ICFCasing>>> ICF_CASING = REG
                        .registerDetails("icf_casing", () -> new BlockBasicMultiblock<>(MekNTBlockType.ICF_CASING,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<ICFCtrl>, ItemBlockTooltip<BlockBasicMultiblock<ICFCtrl>>> ICF_CTRL = REG
                        .registerDetails("icf_ctrl", () -> new BlockBasicMultiblock<>(MekNTBlockType.ICF_CTRL,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<ICFPort>, ItemBlockTooltip<BlockBasicMultiblock<ICFPort>>> ICF_PORT = REG
                        .registerDetails("icf_port", () -> new BlockBasicMultiblock<>(MekNTBlockType.ICF_PORT,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<ICFFocusMatrix>, ItemBlockTooltip<BlockBasicMultiblock<ICFFocusMatrix>>> ICF_FOCUS_MATRIX = REG
                        .registerDetails("icf_focus_matrix", () -> new BlockBasicMultiblock<>(
                                        MekNTBlockType.ICF_FOCUS_MATRIX,
                                        (prop) -> prop.mapColor(MapColor.NONE).noOcclusion()
                                                        .isSuffocating(BlockStateHelper.NEVER_PREDICATE)
                                                        .isViewBlocking(BlockStateHelper.NEVER_PREDICATE)
                                                        .sound(SoundType.GLASS)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MCFCasing>, ItemBlockTooltip<BlockBasicMultiblock<MCFCasing>>> MCF_CASING = REG
                        .registerDetails("mcf_casing", () -> new BlockBasicMultiblock<>(MekNTBlockType.MCF_CASING,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<MCFCoreBlock, ItemBlockTooltip<MCFCoreBlock>> MCF_CORE = REG
                        .registerDetails("mcf_core", () -> new MCFCoreBlock(MekNTBlockType.MCF_CORE,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MCFConnector>, ItemBlockTooltip<BlockBasicMultiblock<MCFConnector>>> MCF_CONNECTOR = REG
                        .registerDetails("mcf_connector", () -> new BlockBasicMultiblock<>(MekNTBlockType.MCF_CONNECTOR,
                                        (prop) -> prop.mapColor(MapColor.METAL).noOcclusion()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MCFStellartorCoil>, ItemBlockTooltip<BlockBasicMultiblock<MCFStellartorCoil>>> MCF_STELLARTOR_COIL = REG
                        .registerDetails("mcf_stellartor_coil",
                                        () -> new BlockBasicMultiblock<>(MekNTBlockType.MCF_STELLARTOR_COIL,
                                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MCFTransformerCoil>, ItemBlockTooltip<BlockBasicMultiblock<MCFTransformerCoil>>> MCF_TRANSFORMER_COIL = REG
                        .registerDetails("mcf_transformer_coil",
                                        () -> new BlockBasicMultiblock<>(MekNTBlockType.MCF_TRANSFORMER_COIL,
                                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockBasicMultiblock<MCFPort>, ItemBlockTooltip<BlockBasicMultiblock<MCFPort>>> MCF_PORT = REG
                        .registerDetails("mcf_port", () -> new BlockBasicMultiblock<>(MekNTBlockType.MCF_PORT,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final DeferredBlock<MCFBoundingBlock> MCF_BOUNDING = REG.VANILLA
                        .register("mcf_bounding", () -> new MCFBoundingBlock(MekNTBlockType.MCF_BOUNDING,
                                        (prop) -> prop.mapColor(MapColor.METAL)));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<PulseLaser, BlockTypeTile<PulseLaser>>, ItemBlockTooltip<BlockTileModel<PulseLaser, BlockTypeTile<PulseLaser>>>> PULSE_LASER = REG
                        .registerDetails("pulse_laser", () -> new BlockTileModel<>(MekNTBlockType.PULSE_LASER,
                                        prop -> prop.mapColor(BlockResourceInfo.STEEL.getMapColor()).noOcclusion()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<NukeBlock, ItemBlockTooltip<NukeBlock>> NUKE = REG
                        .registerDetails("nuke", () -> new NukeBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL).noOcclusion()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<ArcFurnace, Machine<ArcFurnace>>, ItemBlockTooltip<BlockTileModel<ArcFurnace, Machine<ArcFurnace>>>> ARC_FURNACE = REG
                        .registerDetails(
                                        "arc_furnace",
                                        () -> new BlockTileModel<>(MekNTBlockType.ARC_FURNACE,
                                                        prop -> prop
                                                                        .mapColor(MapColor.METAL).noOcclusion()))
                        .forItemHolder(h -> h.addAttachmentOnlyContainers(ContainerType.ITEM,
                                        () -> ItemSlotsBuilder.builder()
                                                        .addFormulaSlot()
                                                        .addFormulaSlot()
                                                        .addEnergy()
                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<Compressor, Machine<Compressor>>, ItemBlockTooltip<BlockTileModel<Compressor, Machine<Compressor>>>> COMPRESSOR = REG
                        .registerDetails(
                                        "compressor",
                                        () -> new BlockTileModel<>(MekNTBlockType.COMPRESSOR,
                                                        prop -> prop.mapColor(MapColor.METAL).noOcclusion()))
                        .forItemHolder(h -> h.addAttachmentOnlyContainers(ContainerType.ITEM,
                                        () -> ItemSlotsBuilder.builder()
                                                        .addFormulaSlot()
                                                        .addFormulaSlot()
                                                        .addEnergy()
                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<CombustionChamber, Machine<CombustionChamber>>, ItemBlockTooltip<BlockTileModel<CombustionChamber, Machine<CombustionChamber>>>> COMBUSTION_CHAMBER = REG
                        .registerDetails(
                                        "combustion_chamber",
                                        () -> new BlockTileModel<>(MekNTBlockType.COMBUSTION_CHAMBER,
                                                        prop -> prop
                                                                        .mapColor(MapColor.METAL)
                                                                        .noOcclusion()))
                        .forItemHolder(h -> h.addAttachmentOnlyContainers(ContainerType.ITEM,
                                        () -> ItemSlotsBuilder.builder()
                                                        .addFormulaSlot()
                                                        .addFormulaSlot()
                                                        .addFormulaSlot()
                                                        .addEnergy()
                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<CVDChamber, Machine<CVDChamber>>, ItemBlockTooltip<BlockTileModel<CVDChamber, Machine<CVDChamber>>>> CVD_CHAMBER = REG.MEK
                        .register(
                                        "cvd_chamber",
                                        () -> new BlockTileModel<>(MekNTBlockType.CVD_CHAMBER,
                                                        properties -> properties.mapColor(
                                                                        BlockResourceInfo.STEEL.getMapColor())),
                                        (block, properties) -> new ItemBlockTooltip<>(block, true, properties
                                                        .component(MekanismDataComponents.DUMP_MODE, GasMode.IDLE)
                                                        .component(MekanismDataComponents.EJECTOR,
                                                                        AttachedEjector.DEFAULT)
                                                        .component(MekanismDataComponents.SIDE_CONFIG,
                                                                        MekNTAttach.CVD_CHAMBER)))
                        .forItemHolder(h -> h.addAttachmentOnlyContainers(ContainerType.ITEM,
                                        () -> ItemSlotsBuilder.builder()
                                                        .addEnergy()
                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<Electrolyzer, Machine<Electrolyzer>>, ItemBlockTooltip<BlockTileModel<Electrolyzer, Machine<Electrolyzer>>>> ELECTROLYZER = REG.MEK
                        .register(
                                        "electrolyzer",
                                        () -> new BlockTileModel<>(MekNTBlockType.ELECTROLYZER,
                                                        properties -> properties.mapColor(
                                                                        BlockResourceInfo.STEEL.getMapColor())
                                                                        .noOcclusion()),
                                        (block, properties) -> new ItemBlockTooltip<>(block, true, properties
                                                        .component(MekanismDataComponents.DUMP_MODE, GasMode.IDLE)
                                                        .component(MekanismDataComponents.SECONDARY_DUMP_MODE,
                                                                        GasMode.IDLE)
                                                        .component(MekanismDataComponents.EJECTOR,
                                                                        AttachedEjector.DEFAULT)
                                                        .component(MekanismDataComponents.SIDE_CONFIG,
                                                                        MekNTAttach.ELECTROLYZER)))
                        .forItemHolder(holder -> holder
                                        .addAttachmentOnlyContainers(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder
                                                        .builder()
                                                        .addBasic(TileEntityElectrolyticSeparator.MAX_FLUID)
                                                        .addBasic(TileEntityElectrolyticSeparator.MAX_GAS)
                                                        .addBasic(TileEntityElectrolyticSeparator.MAX_GAS)
                                                        .build())
                                        .addAttachmentOnlyContainers(ContainerType.ITEM,
                                                        () -> ItemSlotsBuilder.builder()
                                                                        .addChemicalFillSlot(0)
                                                                        .addChemicalDrainSlot(1)
                                                                        .addChemicalDrainSlot(2)
                                                                        .addEnergy()
                                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<Melter, Machine<Melter>>, ItemBlockTooltip<BlockTileModel<Melter, Machine<Melter>>>> MELTER = REG.MEK
                        .register(
                                        "melter",
                                        () -> new BlockTileModel<>(MekNTBlockType.MELTER,
                                                        properties -> properties.mapColor(
                                                                        BlockResourceInfo.STEEL.getMapColor())
                                                                        .noOcclusion()),
                                        (block, properties) -> new ItemBlockTooltip<>(block, true, properties
                                                        .component(MekanismDataComponents.EJECTOR,
                                                                        AttachedEjector.DEFAULT)
                                                        .component(MekanismDataComponents.SIDE_CONFIG,
                                                                        MekNTAttach.MELTER)))
                        .forItemHolder(holder -> holder
                                        .addAttachmentOnlyContainers(ContainerType.FLUID, () -> FluidTanksBuilder
                                                        .builder()
                                                        .addBasic(24000)
                                                        .build())
                                        .addAttachmentOnlyContainers(ContainerType.ITEM,
                                                        () -> ItemSlotsBuilder.builder()

                                                                        .addEnergy()
                                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<Mixer, Machine<Mixer>>, ItemBlockTooltip<BlockTileModel<Mixer, Machine<Mixer>>>> MIXER = REG.MEK
                        .register(
                                        "mixer",
                                        () -> new BlockTileModel<>(MekNTBlockType.MIXER,
                                                        properties -> properties.mapColor(
                                                                        BlockResourceInfo.STEEL.getMapColor())
                                                                        .noOcclusion()),
                                        (block, properties) -> new ItemBlockTooltip<>(block, true, properties
                                                        .component(MekanismDataComponents.EJECTOR,
                                                                        AttachedEjector.DEFAULT)
                                                        .component(MekanismDataComponents.SIDE_CONFIG,
                                                                        MekNTAttach.MIXER)))
                        .forItemHolder(holder -> holder
                                        .addAttachmentOnlyContainers(ContainerType.FLUID, () -> FluidTanksBuilder
                                                        .builder()
                                                        .addBasic(24000)
                                                        .addBasic(24000)
                                                        .addBasic(24000)
                                                        .build())
                                        .addAttachmentOnlyContainers(ContainerType.ITEM,
                                                        () -> ItemSlotsBuilder.builder()
                                                                        .addEnergy()
                                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<Centrifuge, Machine<Centrifuge>>, ItemBlockTooltip<BlockTileModel<Centrifuge, Machine<Centrifuge>>>> CENTRIFUGE = REG.MEK
                        .register(
                                        "centrifuge",
                                        () -> new BlockTileModel<>(MekNTBlockType.CENTRIFUGE,
                                                        properties -> properties.mapColor(
                                                                        BlockResourceInfo.STEEL.getMapColor())
                                                                        .noOcclusion()),
                                        (block, properties) -> new ItemBlockTooltip<>(block, true, properties
                                                        .component(MekanismDataComponents.DUMP_MODE, GasMode.IDLE)
                                                        .component(MekanismDataComponents.SECONDARY_DUMP_MODE,
                                                                        GasMode.IDLE)
                                                        .component(MekanismDataComponents.EJECTOR,
                                                                        AttachedEjector.DEFAULT)
                                                        .component(MekanismDataComponents.SIDE_CONFIG,
                                                                        MekNTAttach.CENTRIFUGE)))
                        .forItemHolder(holder -> holder
                                        .addAttachmentOnlyContainers(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder
                                                        .builder()
                                                        .addBasic(TileEntityIsotopicCentrifuge.MAX_GAS)
                                                        .addBasic(TileEntityIsotopicCentrifuge.MAX_GAS)
                                                        .addBasic(TileEntityIsotopicCentrifuge.MAX_GAS)
                                                        .build())
                                        .addAttachmentOnlyContainers(ContainerType.ITEM,
                                                        () -> ItemSlotsBuilder.builder()
                                                                        .addChemicalFillSlot(0)
                                                                        .addChemicalDrainSlot(1)
                                                                        .addChemicalDrainSlot(2)
                                                                        .addEnergy()
                                                                        .build()));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<BlockTileModel<IrradiationAssembly, BlockTypeTile<IrradiationAssembly>>, ItemBlockTooltip<BlockTileModel<IrradiationAssembly, BlockTypeTile<IrradiationAssembly>>>> IRRADIATION_ASSEMBLY = REG
                        .registerDetails("irradiation_assembly", () -> new BlockTileModel<>(
                                        MekNTBlockType.IRRADIATION_ASSEMBLY,
                                        (properties) -> properties.mapColor(MapColor.METAL).noOcclusion()));

        public static final BlockRegistryObject<DiepiLeadBlock, ItemBlockTooltip<DiepiLeadBlock>> DEPLETED_URANIUM_BLOCK = REG
                        .registerDetails("depleted_uranium", () -> new DiepiLeadBlock(BlockBehaviour.Properties.of(),
                                        MekNTLang.DESC_DEPLETED_URANIUM));

        @SuppressWarnings("null")
        public static final BlockRegistryObject<DescBlock, ItemBlockTooltip<DescBlock>> BERYLITE_BLOCK = REG
                        .registerDetails("berylite_block",
                                        () -> new DescBlock(BlockBehaviour.Properties.of().sound(SoundType.AMETHYST),
                                                        MekNTLang.DESC_BERYLIUM_BLOCK));

        public static final BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> BASIC_RADIOACTIVE_TANK = regRadioactiveTank(
                        MekNTBlockType.BASIC_RADIOACTIVE_TANK);
        public static final BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> ADVANCED_RADIOACTIVE_TANK = regRadioactiveTank(
                        MekNTBlockType.ADVANCED_RADIOACTIVE_TANK);
        public static final BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> ELITE_RADIOACTIVE_TANK = regRadioactiveTank(
                        MekNTBlockType.ELITE_RADIOACTIVE_TANK);
        public static final BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> ULTIMATE_RADIOACTIVE_TANK = regRadioactiveTank(
                        MekNTBlockType.ULTIMATE_RADIOACTIVE_TANK);
        public static final BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> CREATIVE_RADIOACTIVE_TANK = regRadioactiveTank(
                        MekNTBlockType.CREATIVE_RADIOACTIVE_TANK);

        @SuppressWarnings("null")
        private static BlockRegistryObject<BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>, RadioactiveTankItem> regRadioactiveTank(
                        Machine<RadioactiveTank> type) {
                return registerTieredBlock(type, "_radioactive_tank",
                                color -> new BlockTileModel<>(type, properties -> properties.mapColor(color)),
                                RadioactiveTankItem::new)
                                .forItemHolder(holder -> holder
                                                .addAttachedContainerCapabilities(ContainerType.CHEMICAL,
                                                                () -> ChemicalTanksBuilder.builder()
                                                                                .addTank(CompBakedRadioactiveTank::create)
                                                                                .build())
                                                .addAttachmentOnlyContainers(ContainerType.ITEM,
                                                                () -> ItemSlotsBuilder.builder()
                                                                                .addChemicalDrainSlot(0)
                                                                                .addChemicalFillSlot(0)
                                                                                .build()));
        }

        private static <BLOCK extends Block, ITEM extends BlockItem> BlockRegistryObject<BLOCK, ITEM> registerTieredBlock(
                        BlockType type, String suffix,
                        Function<MapColor, ? extends BLOCK> blockSupplier,
                        BiFunction<BLOCK, Item.Properties, ITEM> itemCreator) {
                ITier tier = type.get(AttributeTier.class).tier();
                return registerTieredBlock(tier, suffix, () -> blockSupplier.apply(tier.getBaseTier().getMapColor()),
                                itemCreator);
        }

        private static <BLOCK extends Block, ITEM extends BlockItem> BlockRegistryObject<BLOCK, ITEM> registerTieredBlock(
                        ITier tier, String suffix,
                        Supplier<? extends BLOCK> blockSupplier, BiFunction<BLOCK, Item.Properties, ITEM> itemCreator) {
                return REG.MEK.register(tier.getBaseTier().getLowerName() + suffix, blockSupplier, itemCreator);
        }

        /*
        
        注册↑
        
        方法↓
        
        */

        static {
                OreType.values();

                for (MekNTRes res : MekNTRes.values()) {
                        if (res.getResourceBlockInfo() != null)
                                RES_BLOCKS.put(res, regResBlock(res.getResourceBlockInfo()));
                        if (res.getRawResourceBlockInfo() != null)
                                RES_BLOCKS.put(res, regResBlock(res.getRawResourceBlockInfo()));
                }
        }

        public static OreBlockType regOre(OreType ore) {
                String name = ore.getResource().getRegistrySuffix() + "_ore";
                BlockRegistryObject<BlockOre, ItemBlockTooltip<BlockOre>> stoneOre = REG.MEK.register(name,
                                () -> new BlockOre(ore),
                                ItemBlockTooltip::new);
                @SuppressWarnings("null")
                BlockRegistryObject<BlockOre, ItemBlockTooltip<BlockOre>> deepslateOre = REG.MEK.register(
                                "deepslate_" + name,
                                () -> new BlockOre(ore, Properties.of()
                                                .mapColor(MapColor.DEEPSLATE)
                                                .strength(4.5f, 3.0f).sound(SoundType.DEEPSLATE)),
                                ItemBlockTooltip::new);
                return new OreBlockType(stoneOre, deepslateOre);
        }

        private static BlockRegistryObject<MekNTResBlock, ItemBlockMekanism<MekNTResBlock>> regResBlock(
                        MekNTResInfo res) {
                return REG.MEK.register("block_" + res.getRegistrySuffix(), () -> new MekNTResBlock(res),
                                (block, prop) -> {
                                        return new ItemBlockMekanism<>(block, prop);
                                });
        }
}