package com.motherose.luminassimplebrews;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/*
Dust Keeper's Orb: dewdrop in the middle, lily of the valley on top,
pink petals + any leaves + any sapling on the other three sides (any order), corners empty
*/
public class DustKeeperOrbRecipe extends CustomRecipe {
    private static final int middle = 4;
    private static final int top = 1;
    private static final int[] otherSides = {3, 5, 7};
    private static final int[] corners = {0, 2, 6, 8};

    public DustKeeperOrbRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3) return false;
        if (!grid.getItem(middle).is(ModItems.dewdrop.get())) return false;
        if (!grid.getItem(top).is(Items.LILY_OF_THE_VALLEY)) return false;

        for (int slot : corners) {
            if (!grid.getItem(slot).isEmpty()) return false;
        }

        boolean foundPetals = false;
        boolean foundLeaves = false;
        boolean foundSapling = false;

        for (int slot : otherSides) {
            ItemStack stack = grid.getItem(slot);
            if (stack.is(Items.PINK_PETALS) && !foundPetals) {
                foundPetals = true;
            } else if (stack.is(ItemTags.LEAVES) && !foundLeaves) {
                foundLeaves = true;
            } else if (stack.is(ItemTags.SAPLINGS) && !foundSapling) {
                foundSapling = true;
            } else {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        return new ItemStack(ModItems.dustKeeperOrb.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.dustKeeperOrb.get();
    }
}