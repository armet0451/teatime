package net.armet.teatime.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.armet.teatime.compat.KettleRecipeCategory;
import net.armet.teatime.block.ModBlocks;
import net.armet.teatime.recipe.KettleRecipe;
import net.armet.teatime.recipe.ModRecipes;
import net.armet.teatime.screen.custom.KettleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class JEITeatimePlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(net.armet.teatime.Teatime.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new net.armet.teatime.compat.KettleRecipeCategory(
                registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        List<KettleRecipe> kettleRecipes = recipeManager
                .getAllRecipesFor(ModRecipes.KETTLE_TYPE.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(net.armet.teatime.compat.KettleRecipeCategory.KETTLE_RECIPE_RECIPE_TYPE, kettleRecipes);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(KettleScreen.class, 100, 10, 10, 30,
                KettleRecipeCategory.KETTLE_RECIPE_RECIPE_TYPE);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.KETTLE.get().asItem()),
               net.armet.teatime.compat.KettleRecipeCategory.KETTLE_RECIPE_RECIPE_TYPE);
    }
}
