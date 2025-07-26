package net.armet.teatime.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record KettleRecipeInput(ItemStack input, ItemStack base) implements RecipeInput {
    @Override
    public ItemStack getItem(int i) {
        if (i==0){return input;}
        if (i==1){return base;}

        return input;
    }

    @Override
    public int size() {
        return 2;
    }
}
