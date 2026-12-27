package com.motherose.luminassimplebrews.mixin;

import com.motherose.luminassimplebrews.FaerieBrewItem;
import com.motherose.luminassimplebrews.FaerieThrowableBrewItem;
import com.motherose.luminassimplebrews.ModBrewingRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BrewingRecipeRegistry.class, remap = false)
public class BrewingRecipeRegistryMixin {

    @Inject(method = "getOutput", at = @At("HEAD"), cancellable = true)
    private static void luminassimplebrews$onlyMyRecipes(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<ItemStack> cir) {
        if (input.getItem() instanceof FaerieBrewItem || input.getItem() instanceof FaerieThrowableBrewItem) {
            cir.setReturnValue(ModBrewingRecipes.getMyOutput(input, ingredient));
        }
    }
}