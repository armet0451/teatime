package net.armet.teatime.compat;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.armet.teatime.block.ModBlocks;
import net.armet.teatime.recipe.KettleRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class KettleRecipeCategory implements IRecipeCategory<KettleRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(net.armet.teatime.Teatime.MOD_ID, "kettle");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(net.armet.teatime.Teatime.MOD_ID,
            "textures/gui/kettle/kettle_jei_gui.png");

    public static final RecipeType<KettleRecipe> KETTLE_RECIPE_RECIPE_TYPE =
            new RecipeType<>(UID, KettleRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;

    public KettleRecipeCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(TEXTURE,0 ,0, 100, 72);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.KETTLE));
    }

    @Override
    public RecipeType<KettleRecipe> getRecipeType() {
        return KETTLE_RECIPE_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.teatime.kettle_brewing");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, KettleRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 42, 1).addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.CATALYST, 42, 23).addItemStack(recipe.baseItem());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 42, 51).addItemStack(recipe.getResultItem(null));
    }
}
