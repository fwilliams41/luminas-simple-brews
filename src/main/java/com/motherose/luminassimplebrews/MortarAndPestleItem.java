package com.motherose.luminassimplebrews;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/*
A Mortar & Pestle (wooden or stone) for grinding things down in the crafting grid.
It never wears out: after crafting, it stays behind in the grid, ready for the next grind.
*/
public class MortarAndPestleItem extends Item {

    public MortarAndPestleItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return new ItemStack(this);
    }
}
