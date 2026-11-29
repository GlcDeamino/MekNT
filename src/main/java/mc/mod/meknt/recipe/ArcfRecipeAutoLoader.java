package mc.mod.meknt.recipe;

import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.ArrayList;
import java.util.List;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.type.ArcfProcess;

@EventBusSubscriber(modid = MekNT.MODID)
public class ArcfRecipeAutoLoader {
    public static final List<ArcfProcess> ARCF_BLAST_RECIPES = new ArrayList<>();
    private static boolean loaded = false;

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        if (loaded) return;
        loaded = true;

        @SuppressWarnings("null")
        var listener = new net.minecraft.server.packs.resources.SimplePreparableReloadListener<RecipeManager>() {
            @Override
            protected RecipeManager prepare(net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
                return event.getServerResources().getRecipeManager();
            }

            @Override
            protected void apply(RecipeManager recipeManager, net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
                ARCF_BLAST_RECIPES.clear();

                var smeltingRecipes = recipeManager.getAllRecipesFor(RecipeType.SMELTING);
                for (RecipeHolder<?> holder : smeltingRecipes) {
                    var rawRecipe = holder.value();
                    if (!(rawRecipe instanceof SmeltingRecipe smeltRecipe)) continue;

                    Ingredient vanillaIng = smeltRecipe.getIngredients().get(0);
                    ItemStack outStack = smeltRecipe.getResultItem((HolderLookup.Provider) null);
                    if (outStack.isEmpty()) continue;

                    SizedIngredient sized = new SizedIngredient(vanillaIng, 1);
                    ItemStackIngredient mekIng = ItemStackIngredient.of(sized);

                    ArcfProcess arcf = new ArcfProcess(mekIng, outStack);
                    ARCF_BLAST_RECIPES.add(arcf);
                }
            }

            @Override
            public String getName() {
                return "meknt:arcf_blast_auto_loader";
            }
        };
        event.addListener(listener);
    }

    public static ArcfProcess findRecipe(ItemStack input) {
        for (ArcfProcess r : ARCF_BLAST_RECIPES) {
            if (r.test(input)) {
                return r;
            }
        }
        return null;
    }
}
