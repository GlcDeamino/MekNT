package mc.mod.meknt.reg;

import java.util.function.Supplier;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.ArcfProcessSer;
import mc.mod.meknt.recipe.ser.CentrifugalSer;
import mc.mod.meknt.recipe.ser.CombustionSer;
import mc.mod.meknt.recipe.ser.CompressSer;
import mc.mod.meknt.recipe.ser.ElectrolysisSer;
import mc.mod.meknt.recipe.ser.FusionSer;
import mc.mod.meknt.recipe.ser.MSRFuelSer;
import mc.mod.meknt.recipe.ser.MSRHeatExchangeSer;
import mc.mod.meknt.recipe.ser.MeltingSer;
import mc.mod.meknt.recipe.ser.MixingSer;
import mc.mod.meknt.recipe.ser.NucXformSer;
import mc.mod.meknt.recipe.ser.VaporDepositionSer;
import mc.mod.meknt.recipe.type.ArcfProcess;
import mc.mod.meknt.recipe.type.Centrifugal;
import mc.mod.meknt.recipe.type.Combustion;
import mc.mod.meknt.recipe.type.Compress;
import mc.mod.meknt.recipe.type.Electrolysis;
import mc.mod.meknt.recipe.type.Fusion;
import mc.mod.meknt.recipe.type.MSRFuel;
import mc.mod.meknt.recipe.type.MSRHeatExchange;
import mc.mod.meknt.recipe.type.Melting;
import mc.mod.meknt.recipe.type.Mixing;
import mc.mod.meknt.recipe.type.NucXform;
import mc.mod.meknt.recipe.type.VaporDeposition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekNTRecipe {

    public static class RecipeHolder<T extends Recipe<?>, S extends RecipeSerializer<?>> {
        public final DeferredHolder<RecipeType<?>, RecipeType<T>> TYPE;
        public final DeferredHolder<RecipeSerializer<?>, S> SER;

        public RecipeHolder(DeferredHolder<RecipeType<?>, RecipeType<T>> type, DeferredHolder<RecipeSerializer<?>, S> ser) {
            TYPE = type;
            SER = ser;
        }

        public RecipeType<T> type() {
            return TYPE.get();
        }

        public S ser() {
            return SER.get();
        }
    }

    public static class RecipeReg {
        public final DeferredRegister<RecipeType<?>> TYPE;
        public final DeferredRegister<RecipeSerializer<?>> SER;

        @SuppressWarnings("null")
        public RecipeReg(String modid) {
            TYPE = DeferredRegister.create(Registries.RECIPE_TYPE, modid);
            SER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, modid);
        }

        public <T extends Recipe<?>, S extends RecipeSerializer<?>> RecipeHolder<T, S> reg(String id, Supplier<RecipeType<T>> type, Supplier<S> ser) {
            @SuppressWarnings("null")
            DeferredHolder<RecipeType<?>, RecipeType<T>> t = TYPE.register(id, type);
            @SuppressWarnings("null")
            DeferredHolder<RecipeSerializer<?>, S> s = SER.register(id, ser);
            return new RecipeHolder<T, S>(t, s);
        }

        @SuppressWarnings("null")
        public void register(IEventBus bus) {
            TYPE.register(bus);
            SER.register(bus);
        }
    }

    public static final RecipeReg REG = new RecipeReg(MekNT.MODID);

    public static final RecipeHolder<NucXform, NucXformSer> NUC_XFORM = REG.reg("nuc_xform", () -> NucXform.TYPE, () -> NucXformSer.SER);
    public static final RecipeHolder<Compress, CompressSer> COMPRESS = REG.reg("compress", () -> Compress.TYPE, () -> CompressSer.SER);
    public static final RecipeHolder<Combustion, CombustionSer> COMBUSTION = REG.reg("combustion", () -> Combustion.TYPE, () -> CombustionSer.SER);
    public static final RecipeHolder<Electrolysis, ElectrolysisSer> ELECTROLYSIS = REG.reg("electrolysis", () -> Electrolysis.TYPE, () -> ElectrolysisSer.SER);
    public static final RecipeHolder<Fusion, FusionSer> FUSION = REG.reg("fusion", () -> Fusion.TYPE, () -> FusionSer.SER);
    public static final RecipeHolder<Centrifugal, CentrifugalSer> CENTRIFUGAL = REG.reg("centrifugal", () -> Centrifugal.TYPE, () -> CentrifugalSer.SER);
    public static final RecipeHolder<ArcfProcess, ArcfProcessSer> ARCF_PROCESS = REG.reg("arcf_process", () -> ArcfProcess.TYPE, () -> ArcfProcessSer.SER);
    public static final RecipeHolder<VaporDeposition, VaporDepositionSer> VAPOR_DEPOSITION = REG.reg("vapor_deposition", () -> VaporDeposition.TYPE, () -> VaporDepositionSer.SER);
    public static final RecipeHolder<Melting, MeltingSer> MELTING = REG.reg("melting", () -> Melting.TYPE, () -> MeltingSer.SER);
    public static final RecipeHolder<Mixing, MixingSer> MIXING = REG.reg("mixing", () -> Mixing.TYPE, () -> MixingSer.SER);
    public static final RecipeHolder<MSRFuel, MSRFuelSer> MSR_FUEL = REG.reg("msr_fuel", () -> MSRFuel.TYPE, () -> MSRFuelSer.SER);
    public static final RecipeHolder<MSRHeatExchange, MSRHeatExchangeSer> MSR_HEAT_EXCHANGE = REG.reg("msr_heat_exchange", () -> MSRHeatExchange.TYPE, () -> MSRHeatExchangeSer.SER);
}