package net.armet.teatime.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Objects;

public record KettleRecipe(Ingredient inputItem, ItemStack baseItem, ItemStack output) implements Recipe<KettleRecipeInput> {
    // inputItem & output ==> Read From JSON File!
    // KettleRecipeInput --> INVENTORY of the Block Entity

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(inputItem);

        return list;
    }

    @Override
    public boolean matches(KettleRecipeInput kettleRecipeInput, Level level) {
        if (level.isClientSide()) {
            return false;
        }






        PotionContents contents = kettleRecipeInput.getItem(0).getComponents().get(DataComponents.POTION_CONTENTS);
        PotionContents recipe = baseItem.getComponents().get(DataComponents.POTION_CONTENTS);

        //System.out.println(contents.toString());

        boolean potion_matches = true;

        PotionContents recipe_potion =  baseItem.getComponents().get(DataComponents.POTION_CONTENTS);
        PotionContents supplied_potion = kettleRecipeInput.getItem(1).getComponents().get(DataComponents.POTION_CONTENTS);

        if (!Objects.equals(recipe_potion, supplied_potion)){ return false; }

        return inputItem.test(kettleRecipeInput.getItem(0)) & baseItem.getItem().equals(kettleRecipeInput.getItem(1).getItem());


    }

    @Override
    public ItemStack assemble(KettleRecipeInput kettleRecipeInput, HolderLookup.Provider provider) {
        return output.copy();

    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.KETTLE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.KETTLE_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<KettleRecipe> {
        public static final MapCodec<KettleRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(KettleRecipe::inputItem),
                ItemStack.CODEC.fieldOf("base").forGetter(KettleRecipe::baseItem),
                ItemStack.CODEC.fieldOf("result").forGetter(KettleRecipe::output)


        ).apply(inst, KettleRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, KettleRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, KettleRecipe::inputItem,
                        ItemStack.STREAM_CODEC, KettleRecipe::baseItem,
                        ItemStack.STREAM_CODEC, KettleRecipe::output,

                        KettleRecipe::new);

        @Override
        public MapCodec<KettleRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KettleRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
