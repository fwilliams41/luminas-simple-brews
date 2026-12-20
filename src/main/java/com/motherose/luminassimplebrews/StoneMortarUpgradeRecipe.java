package com.motherose.luminassimplebrews;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/*
Stone Mortar & Pestle: wooden Mortar & Pestle in the middle, cobblestone surrounding it,
the wooden one gets used up instead of staying behind.
*/

public class StoneMortarUpgradeRecipe extends CustomRecipe {

    public StoneMortarUpgradeRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3) return false;
        if (!grid.getItem(4).is(ModItems.mortarAndPestle.get())) return false;

        for (int slot = 0; slot < 9; slot++) {
            if (slot == 4) continue;
            if (!grid.getItem(slot).is(Items.COBBLESTONE)) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        return new ItemStack(ModItems.stoneMortarAndPestle.get());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        return NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.stoneMortarUpgrade.get();
    }
}

