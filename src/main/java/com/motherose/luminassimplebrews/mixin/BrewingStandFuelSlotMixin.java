package com.motherose.luminassimplebrews.mixin;

import com.motherose.luminassimplebrews.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

    @Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$FuelSlot")
    public class BrewingStandFuelSlotMixin {
        @Redirect(method = "mayPlaceItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
        private static boolean luminassimplebrews$fuelCheckSlot(ItemStack stack, Item item) {
            if (item == Items.BLAZE_POWDER) {
                return stack.is(Items.BLAZE_POWDER) || stack.is(ModItems.goldPowder.get());
            }
            return stack.is(item);
        }
}

