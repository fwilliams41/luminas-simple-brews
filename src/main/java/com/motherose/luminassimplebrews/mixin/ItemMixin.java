package com.motherose.luminassimplebrews.mixin;

import com.motherose.luminassimplebrews.LuminasSimpleBrews;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {

    // Makes every potion from Lumina's Simple Brews uncommon instead of common,
    // so it gets a coloured name and Immersive UI's sparkle trail.
    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void luminasPotionRarity(ItemStack stack, CallbackInfoReturnable<Rarity> cir) {
        if (stack.getItem() instanceof PotionItem) {
            Potion potion = PotionUtils.getPotion(stack);
            ResourceLocation potionId = ForgeRegistries.POTIONS.getKey(potion);

            if (potionId != null && potionId.getNamespace().equals(LuminasSimpleBrews.modID)) {
                cir.setReturnValue(Rarity.UNCOMMON);
            }
        }
    }
}
