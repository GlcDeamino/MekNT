package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidType.Properties;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.UnaryOperator;

import mc.mod.meknt.reg.MekNTFluid.FluidRegistryGroup.FluidReg;

public class MekNTFluid {
    private MekNTFluid() {
    }

    public static class FluidRegistryGroup {
        public final DeferredRegister<FluidType> TYPES;
        public final DeferredRegister<Fluid> FLUIDS;
        public final DeferredRegister<Block> BLOCKS;
        public final DeferredRegister<Item> ITEMS;

        @SuppressWarnings("null")
        public FluidRegistryGroup(String modId) {
            TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, modId);
            FLUIDS = DeferredRegister.create(Registries.FLUID, modId);
            BLOCKS = DeferredRegister.create(Registries.BLOCK, modId);
            ITEMS = DeferredRegister.create(Registries.ITEM, modId);
        }

        public record FluidReg(
                DeferredHolder<FluidType, FluidType> type,
                DeferredHolder<Fluid, BaseFlowingFluid.Source> src,
                DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flow,
                DeferredHolder<Block, LiquidBlock> block,
                DeferredHolder<Item, BucketItem> bucket) {
        }

        @SuppressWarnings({ "unchecked", "null" })
        public FluidReg molten(String name, int tint, UnaryOperator<Properties> typeProps) {
            DeferredHolder<FluidType, FluidType>[] typeWrap = new DeferredHolder[1];
            DeferredHolder<Fluid, BaseFlowingFluid.Source>[] srcWrap = new DeferredHolder[1];
            DeferredHolder<Fluid, BaseFlowingFluid.Flowing>[] flowWrap = new DeferredHolder[1];
            DeferredHolder<Block, LiquidBlock>[] blockWrap = new DeferredHolder[1];
            DeferredHolder<Item, BucketItem>[] bucketWrap = new DeferredHolder[1];

            typeWrap[0] = TYPES.register(name, () -> new FluidType(typeProps.apply(Properties.create())));

            srcWrap[0] = FLUIDS.register(name, () -> {
                BaseFlowingFluid.Properties p = new BaseFlowingFluid.Properties(
                        typeWrap[0]::get,
                        srcWrap[0]::get,
                        flowWrap[0]::get)
                        .block(blockWrap[0]::get)
                        .bucket(bucketWrap[0]::get);
                return new BaseFlowingFluid.Source(p);
            });

            flowWrap[0] = FLUIDS.register("flowing_" + name, () -> {
                BaseFlowingFluid.Properties p = new BaseFlowingFluid.Properties(
                        typeWrap[0]::get,
                        srcWrap[0]::get,
                        flowWrap[0]::get)
                        .block(blockWrap[0]::get)
                        .bucket(bucketWrap[0]::get);
                return new BaseFlowingFluid.Flowing(p);
            });

            blockWrap[0] = BLOCKS.register(name, () -> new LiquidBlock((BaseFlowingFluid) srcWrap[0].get(),
                    BlockBehaviour.Properties.of()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .replaceable()
                            .pushReaction(PushReaction.DESTROY)
                            .liquid()));

            bucketWrap[0] = ITEMS.register(name + "_bucket", () -> new BucketItem(srcWrap[0].get(),
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

            FluidClientExtHolder.registerMolten(name, typeWrap[0], tint);
            return new FluidReg(typeWrap[0], srcWrap[0], flowWrap[0], blockWrap[0], bucketWrap[0]);
        }

        @SuppressWarnings({ "unchecked", "null" })
        public FluidReg liquid(String name, int tint, UnaryOperator<Properties> typeProps) {
            DeferredHolder<FluidType, FluidType>[] typeWrap = new DeferredHolder[1];
            DeferredHolder<Fluid, BaseFlowingFluid.Source>[] srcWrap = new DeferredHolder[1];
            DeferredHolder<Fluid, BaseFlowingFluid.Flowing>[] flowWrap = new DeferredHolder[1];
            DeferredHolder<Block, LiquidBlock>[] blockWrap = new DeferredHolder[1];
            DeferredHolder<Item, BucketItem>[] bucketWrap = new DeferredHolder[1];

            typeWrap[0] = TYPES.register(name, () -> new FluidType(typeProps.apply(Properties.create())));

            srcWrap[0] = FLUIDS.register(name, () -> {
                BaseFlowingFluid.Properties p = new BaseFlowingFluid.Properties(
                        typeWrap[0]::get,
                        srcWrap[0]::get,
                        flowWrap[0]::get)
                        .block(blockWrap[0]::get)
                        .bucket(bucketWrap[0]::get);
                return new BaseFlowingFluid.Source(p);
            });

            flowWrap[0] = FLUIDS.register("flowing_" + name, () -> {
                BaseFlowingFluid.Properties p = new BaseFlowingFluid.Properties(
                        typeWrap[0]::get,
                        srcWrap[0]::get,
                        flowWrap[0]::get)
                        .block(blockWrap[0]::get)
                        .bucket(bucketWrap[0]::get);
                return new BaseFlowingFluid.Flowing(p);
            });

            blockWrap[0] = BLOCKS.register(name, () -> new LiquidBlock((BaseFlowingFluid) srcWrap[0].get(),
                    BlockBehaviour.Properties.of()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .replaceable()
                            .pushReaction(PushReaction.DESTROY)
                            .liquid()));

            bucketWrap[0] = ITEMS.register(name + "_bucket", () -> new BucketItem(srcWrap[0].get(),
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

            FluidClientExtHolder.registerLiquid(name, typeWrap[0], tint);
            return new FluidReg(typeWrap[0], srcWrap[0], flowWrap[0], blockWrap[0], bucketWrap[0]);
        }

        @SuppressWarnings("null")
        public void register(IEventBus bus) {
            TYPES.register(bus);
            FLUIDS.register(bus);
            BLOCKS.register(bus);
            ITEMS.register(bus);
        }
    }

    public static final FluidRegistryGroup REG = new FluidRegistryGroup(MekNT.MODID);

    @EventBusSubscriber
    public static class FluidClientExtHolder {
        private static java.util.List<ExtEntry> liquids = new java.util.ArrayList<>();
        private static java.util.List<ExtEntry> moltens = new java.util.ArrayList<>();

        private record ExtEntry(String name, DeferredHolder<FluidType, FluidType> type, int tint) {
        }

        public static void registerLiquid(String name, DeferredHolder<FluidType, FluidType> type, int tint) {
            liquids.add(new ExtEntry(name, type, tint));
        }

        public static void registerMolten(String name, DeferredHolder<FluidType, FluidType> type, int tint) {
            moltens.add(new ExtEntry(name, type, tint));
        }

        @SubscribeEvent
        public static void onRegisterClientExt(RegisterClientExtensionsEvent event) {
            for (var entry : liquids) {
                var typeHolder = entry.type();
                event.registerFluidType(new IClientFluidTypeExtensions() {
                    private static final ResourceLocation STILL = MekNT.res("block/liquid");
                    private static final ResourceLocation FLOW = MekNT.res("block/liquid_flow");

                    @Override
                    public ResourceLocation getStillTexture() {
                        return STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return FLOW;
                    }

                    @Override
                    public int getTintColor() {
                        return entry.tint;
                    }
                }, typeHolder.get());
            }
            for (var entry : moltens) {
                var typeHolder = entry.type();
                event.registerFluidType(new IClientFluidTypeExtensions() {
                    private static final ResourceLocation STILL = MekNT.res("block/molten");
                    private static final ResourceLocation FLOW = MekNT.res("block/molten_flow");

                    @Override
                    public ResourceLocation getStillTexture() {
                        return STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return FLOW;
                    }

                    @Override
                    public int getTintColor() {
                        return entry.tint;
                    }
                }, typeHolder.get());
            }
        }
    }

    @SuppressWarnings("null")
    public static final FluidReg HE_L = REG.liquid("he_l", 0xffff8080, props -> props
            .descriptionId("fluid.meknt.he_l")
            .temperature(4)
            .density(0)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg BEF2 = REG.molten("bef2", 0xffeeeeee, props -> props
            .descriptionId("fluid.meknt.bef2")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg LIF = REG.molten("lif", 0xffeeaa00, props -> props
            .descriptionId("fluid.meknt.lif")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg FLIBE = REG.molten("flibe", 0xffeecc88, props -> props
            .descriptionId("fluid.meknt.flibe")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg LE_UF4 = REG.molten("le_uf4", 0xff88ee88, props -> props
            .descriptionId("fluid.meknt.le_uf4")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg THF4 = REG.molten("thf4", 0xffcccccc, props -> props
            .descriptionId("fluid.meknt.thf4")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg ME_UF4 = REG.molten("me_uf4", 0xff88ee88, props -> props
            .descriptionId("fluid.meknt.me_uf4")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg TBU_SALT = REG.molten("tbu_salt", 0xffccddcc, props -> props
            .descriptionId("fluid.meknt.tbu_salt")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg LEU_FUEL = REG.molten("leu_fuel", 0xffbbdd88, props -> props
            .descriptionId("fluid.meknt.leu_fuel")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg TBU_FUEL = REG.molten("tbu_fuel", 0xffddd8aa, props -> props
            .descriptionId("fluid.meknt.tbu_fuel")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg DEPLETED_LEU_FUEL = REG.molten("depleted_leu_fuel", 0xffbbdd88, props -> props
            .descriptionId("fluid.meknt.depleted_leu_fuel")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

    @SuppressWarnings("null")
    public static final FluidReg DEPLETED_TBU_FUEL = REG.molten("depleted_tbu_fuel", 0xffddd8aa, props -> props
            .descriptionId("fluid.meknt.depleted_tbu_fuel")
            .temperature(1500)
            .density(5)
            .viscosity(0)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));
}
