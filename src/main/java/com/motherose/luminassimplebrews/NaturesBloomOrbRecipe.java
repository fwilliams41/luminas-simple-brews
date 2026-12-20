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
import net.minecraftforge.common.Tags;

// Nature's Bloom Orb: a Water Dewdrop sits in the middle of the crafting table,
// with four nature items around it (above, below, left and right) in any order:
//   a Lily of the Valley, any sapling, any seeds and any leaves.
// The four corners stay empty.
public class NaturesBloomOrbRecipe extends CustomRecipe {
    private static final int middle = 4;
    private static final int[] sides = {1, 3, 5, 7};      // top, left, right, bottom
    private static final int[] corners = {0, 2, 6, 8};

    public NaturesBloomOrbRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3) return false;   // crafting table only

        if (!grid.getItem(middle).is(ModItems.dewdrop.get())) return false;
        for (int slot : corners) {
            if (!grid.getItem(slot).isEmpty()) return false;
        }

        // each of the four nature items has to show up exactly once around the dewdrop
        boolean hasLily = false, hasSapling = false, hasSeeds = false, hasLeaves = false;
        for (int slot : sides) {
            ItemStack stack = grid.getItem(slot);
            if (stack.is(Items.LILY_OF_THE_VALLEY) && !hasLily) {
                hasLily = true;
            } else if (stack.is(ItemTags.SAPLINGS) && !hasSapling) {
                hasSapling = true;
            } else if (stack.is(Tags.Items.SEEDS) && !hasSeeds) {
                hasSeeds = true;
            } else if (stack.is(ItemTags.LEAVES) && !hasLeaves) {
                hasLeaves = true;
            } else {
                return false;   // empty, a repeat, or not a nature item
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registryAccess) {
        return new ItemStack(ModItems.naturesBloomOrb.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.naturesBloomOrb.get();
    }
}
