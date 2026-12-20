package com.motherose.luminassimplebrews;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

// Rainbow Petal: fill the whole crafting table with 9 flowers, and every one has to be a different kind.
// Different flowers bloom together into one rainbow petal; the same flower twice doesn't count.
// Any flower in the minecraft:small_flowers tag works, so flowers from other mods count too.
public class RainbowPetalRecipe extends CustomRecipe {

    public RainbowPetalRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3) return false;   // crafting table only

        Set<Item> flowersSeen = new HashSet<>();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = grid.getItem(slot);
            if (stack.isEmpty() || !stack.is(ItemTags.SMALL_FLOWERS)) return false;   // every slot needs a flower
            if (!flowersSeen.add(stack.getItem())) return false;                      // ...and no repeats
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registryAccess) {
        return new ItemStack(ModItems.rainbowPetal.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.rainbowPetal.get();
    }
}
