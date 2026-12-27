package com.motherose.luminassimplebrews;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/*
Stone Mortar & Pestle: wooden Mortar & Pestle in the middle, stone surrounding it,
the wooden one gets used up instead of staying behind.
*/

public class StoneMortarUpgradeRecipe extends ShapedRecipe {

    public StoneMortarUpgradeRecipe(ShapedRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(),
                recipe.getIngredients(), recipe.getResultItem(RegistryAccess.EMPTY));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        return NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.stoneMortarUpgrade.get();
    }
    // reads the recipe file like a normal shaped recipe, then wraps it in my recipe
    public static class Serializer implements RecipeSerializer<StoneMortarUpgradeRecipe> {
        @Override
        public StoneMortarUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new StoneMortarUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json));
        }

        @Override
        public StoneMortarUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new StoneMortarUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, StoneMortarUpgradeRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}