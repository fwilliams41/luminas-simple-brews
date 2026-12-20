package com.motherose.luminassimplebrews.mixin;

import com.motherose.luminassimplebrews.FaerieBrewItem;
import com.motherose.luminassimplebrews.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// When a brewing stand finishes and one of the bottles has become a radiant brew,
// the stand rings out a magical amethyst chime.
@Mixin(BrewingStandBlockEntity.class)
public class BrewingStandBlockEntityMixin {

    @Inject(method = "doBrew", at = @At("RETURN"))
    private static void luminassimplebrews$radiantChime(Level level, BlockPos pos, NonNullList<ItemStack> items, CallbackInfo ci) {
        if (level.isClientSide) return;

        for (int slot = 0; slot < 3; slot++) {     // slots 0-2 are the three bottles
            if (FaerieBrewItem.isRadiant(PotionUtils.getPotion(items.get(slot)))) {
                FaerieBrewItem.playRadiantChime(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundSource.BLOCKS);
                return;   // one chime is enough, even with three radiant bottles
            }
        }
    }
    @Redirect(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
        private static boolean luminassimplebrews$fuelCheckTick(ItemStack stack, Item item) {
            return luminassimplebrews$isFuel(stack, item);
    }
    private static boolean luminassimplebrews$isFuel(ItemStack stack, Item item) {
    if (item == Items.BLAZE_POWDER) {
        return stack.is(Items.BLAZE_POWDER) || stack.is(ModItems.goldPowder.get());
    }
        return stack.is(item);
    }

    @Redirect(method = "canPlaceItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean luminassimplebrews$fuelCheckHopper(ItemStack stack, Item item) {
        return luminassimplebrews$isFuel(stack, item);
    }

}
