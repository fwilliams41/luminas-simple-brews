package com.motherose.luminassimplebrews;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.RegistryObject;

// The three bottles of one faerie potion: drinkable, splash and lingering
public record BrewItems(RegistryObject<Potion> potion,
                        RegistryObject<Item> drink,
                        RegistryObject<Item> splash,
                        RegistryObject<Item> lingering) {

    public ItemStack drinkStack() {
        return drink.get().getDefaultInstance();
    }

    public ItemStack splashStack() {
        return splash.get().getDefaultInstance();
    }

    public ItemStack lingeringStack() {
        return lingering.get().getDefaultInstance();
    }
}
