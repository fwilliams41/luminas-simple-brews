package com.motherose.luminassimplebrews;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

// A splash or lingering faerie potion with its own item.
// When thrown, it flies as a vanilla splash/lingering bottle with my potion inside,
// so Minecraft knows whether to make a splash or a lingering cloud,
// and my existing landing code (empty bottles left behind) keeps working.
public class FaerieThrowableBrewItem extends ThrowablePotionItem {
    private final Supplier<Potion> brew;
    private final Item thrownAs;          // Items.SPLASH_POTION or Items.LINGERING_POTION
    private final SoundEvent throwSound;

    public FaerieThrowableBrewItem(Properties properties, Supplier<Potion> brew, Item thrownAs, SoundEvent throwSound) {
        super(properties);
        this.brew = brew;
        this.thrownAs = thrownAs;
        this.throwSound = throwSound;
    }

    public Potion getBrew() {
        return brew.get();
    }

    @Override
    public ItemStack getDefaultInstance() {
        return PotionUtils.setPotion(new ItemStack(this), brew.get());
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        FaerieBrewItem.fillIfEmpty(stack, brew.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        FaerieBrewItem.fillIfEmpty(heldStack, brew.get());

        level.playSound(null, player.getX(), player.getY(), player.getZ(), throwSound, SoundSource.PLAYERS,
                0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        if (!level.isClientSide) {
            // the flying bottle is a vanilla splash/lingering potion carrying my potion
            ItemStack flyingBottle = new ItemStack(thrownAs);
            if (heldStack.getTag() != null) {
                flyingBottle.setTag(heldStack.getTag().copy());
            }
            ThrownPotion thrownPotion = new ThrownPotion(level, player);
            thrownPotion.setItem(flyingBottle);
            thrownPotion.shootFromRotation(player, player.getXRot(), player.getYRot(), -20.0F, 0.5F, 1.0F);
            level.addFreshEntity(thrownPotion);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            heldStack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(heldStack, level.isClientSide());
    }
}
