package com.motherose.luminassimplebrews;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

// A drinkable faerie potion with its own item (luminassimplebrews:lilybell_tonic_potion and so on),
// so it shows up as part of Lumina's Simple Brews in EMI and JEI.
// It still carries one of my ModPotions inside, so the effects work just like a normal potion.
public class FaerieBrewItem extends PotionItem {
    private final Supplier<Potion> brew;

    public FaerieBrewItem(Properties properties, Supplier<Potion> brew) {
        super(properties);
        this.brew = brew;
    }

    public Potion getBrew() {
        return brew.get();
    }

    // a fresh bottle (creative tab, EMI, /give) already has the potion inside
    @Override
    public ItemStack getDefaultInstance() {
        return PotionUtils.setPotion(new ItemStack(this), brew.get());
    }

    // use this item's own name from the lang file, not vanilla's "Potion of ..." name
    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId();
    }

    // if a bottle somehow ends up empty inside (like from /give), fill it with the right potion
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        fillIfEmpty(stack, brew.get());
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity drinker) {
        fillIfEmpty(stack, brew.get());
        return super.finishUsingItem(stack, level, drinker);
    }

    // true for any of my potions whose name starts with "radiant_"
    public static boolean isRadiant(Potion brew) {
        ResourceLocation name = ForgeRegistries.POTIONS.getKey(brew);
        return name != null
                && name.getNamespace().equals(LuminasSimpleBrews.modID)
                && name.getPath().startsWith("radiant_");
    }

    // the magical amethyst chime for radiant brews: two chimes, one a little higher, so it rings like a bell
    public static void playRadiantChime(Level level, double x, double y, double z, SoundSource source) {
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, source, 1.5F, 1.0F);
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, source, 1.0F, 1.5F);
    }

    public static void fillIfEmpty(ItemStack stack, Potion brew) {
        if (PotionUtils.getPotion(stack) == Potions.EMPTY) {
            PotionUtils.setPotion(stack, brew);
        }
    }
}
