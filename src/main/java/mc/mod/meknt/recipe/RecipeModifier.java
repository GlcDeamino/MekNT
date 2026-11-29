package mc.mod.meknt.recipe;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import mc.mod.meknt.MekNT;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import mekanism.common.Mekanism;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.generators.common.MekanismGenerators;

@EventBusSubscriber
public class RecipeModifier {

    // 只存Holder/标记，不提前get()
    private static class RecipeLoc {
        public final DeferredHolder<RecipeType<?>, ? extends RecipeType<?>> TYPE_HOLDER;
        public final RecipeType<?> VANILLA_TYPE;
        public final Set<ResourceLocation> RECIPES;

        // Mek的DeferredHolder类型
        public static RecipeLoc of(DeferredHolder<RecipeType<?>, ? extends RecipeType<?>> typeHolder,
                ResourceLocation... recipes) {
            return new RecipeLoc(typeHolder, null, recipes);
        }

        // 原版CRAFTING特殊入口
        public static RecipeLoc of(RecipeType<?> vanilla, ResourceLocation... recipes) {
            return new RecipeLoc(null, vanilla, recipes);
        }

        private RecipeLoc(DeferredHolder<RecipeType<?>, ? extends RecipeType<?>> holder, RecipeType<?> vanilla,
                ResourceLocation... recipes) {
            this.TYPE_HOLDER = holder;
            this.VANILLA_TYPE = vanilla;
            this.RECIPES = Set.of(recipes);
        }

        public RecipeType<?> type() {
            if (VANILLA_TYPE != null)
                return VANILLA_TYPE;
            else
                return TYPE_HOLDER.get();
        }
    }

    private static final Set<DeferredHolder<RecipeType<?>, ? extends RecipeType<?>>> BAN_TYPES = Set.of(
        MekanismRecipeType.SEPARATING,
        MekanismRecipeType.CENTRIFUGING
    );

    private static final Set<RecipeLoc> BAN_RECIPES = Set.of(
        RecipeLoc.of(MekanismRecipeType.EVAPORATING,
            Mekanism.rl("evaporating/lithium")
        ),
        RecipeLoc.of(MekanismRecipeType.CHEMICAL_INFUSING,
            Mekanism.rl("processing/uranium/sulfuric_acid")
        ),
        RecipeLoc.of(MekanismRecipeType.OXIDIZING,
            Mekanism.rl("processing/uranium/uranium_oxide"),
            Mekanism.rl("processing/uranium/reprocessing/to_fuel")
        ),
        RecipeLoc.of(MekanismRecipeType.INJECTING, 
            Mekanism.rl("processing/uranium/reprocessing/from_plutonium")
        ),
        RecipeLoc.of(MekanismRecipeType.ENRICHING,
            Mekanism.rl("processing/uranium/yellow_cake_uranium")
        ),
        RecipeLoc.of(MekanismRecipeType.ACTIVATING, 
            MekanismGenerators.rl("activating/tritium")
        ),
        RecipeLoc.of(MekanismRecipeType.REACTION,
            Mekanism.rl("processing/lategame/plutonium_pellet/from_reaction")
        ),
        RecipeLoc.of(RecipeType.CRAFTING,
            Mekanism.rl("electrolytic_separator"),
            Mekanism.rl("isotopic_centrifuge"),
            MekanismGenerators.rl("fission_reactor/casing"),
            MekanismGenerators.rl("fission_reactor/port"),
            MekanismGenerators.rl("fission_reactor/logic_adapter")
        )
    );

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        PreparableReloadListener listener = new PreparableReloadListener() {
            @SuppressWarnings("null")
            @Override
            public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resourceManager,
                    ProfilerFiller profiler, ProfilerFiller profiler2, Executor prepareExecutor,
                    Executor applyExecutor) {
                return CompletableFuture.runAsync(() -> {
                }, prepareExecutor)
                        .thenCompose(barrier::wait)
                        .thenRunAsync(() -> {
                            RecipeManager recipeManager = event.getServerResources().getRecipeManager();

                            Set<RecipeType<?>> banTypes = BAN_TYPES.stream()
                                    .map(DeferredHolder::get)
                                    .collect(Collectors.toSet());

                            Map<RecipeType<?>, Set<ResourceLocation>> banRecipeMap = BAN_RECIPES.stream()
                                    .collect(Collectors.toMap(
                                            loc -> loc.type(),
                                            loc -> loc.RECIPES));

                            List<RecipeHolder<?>> filtered = recipeManager.getRecipes().stream()
                                    .filter(holder -> {
                                        RecipeType<?> type = holder.value().getType();
                                        if (banTypes.contains(type)) {
                                            return false;
                                        }
                                        Set<ResourceLocation> banIds = banRecipeMap.get(type);
                                        if (banIds != null && banIds.contains(holder.id())) {
                                            return false;
                                        }
                                        return true;
                                    })
                                    .toList();

                            int removed = recipeManager.getRecipes().size() - filtered.size();
                            MekNT.LOGGER.info("[RecipeModifier] 移除 Mek 配方数量：{}", removed);
                            recipeManager.replaceRecipes(filtered);
                        }, applyExecutor);
            }
        };
        event.addListener(listener);
    }
}
