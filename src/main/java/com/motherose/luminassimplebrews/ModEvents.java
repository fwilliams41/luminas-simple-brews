package com.motherose.luminassimplebrews;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.brewing.PotionBrewEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = LuminasSimpleBrews.modID)
public class ModEvents {

    // gives the matching empty bottle back after drinking
    @SubscribeEvent
    public static void onFinishDrinking(LivingEntityUseItemEvent.Finish event) {
        Potion drankPotion = PotionUtils.getPotion(event.getItem());
        ResourceLocation potionName = ForgeRegistries.POTIONS.getKey(drankPotion);
        boolean isMyPotion = potionName != null && potionName.getNamespace().equals(LuminasSimpleBrews.modID);

        // radiant brews chime when you drink them
        if (FaerieBrewItem.isRadiant(drankPotion) && !event.getEntity().level().isClientSide) {
            LivingEntity drinker = event.getEntity();
            FaerieBrewItem.playRadiantChime(drinker.level(), drinker.getX(), drinker.getY(), drinker.getZ(), SoundSource.PLAYERS);
        }

        if (isMyPotion && event.getResultStack().is(Items.GLASS_BOTTLE)) {
            // Moonlit Dew comes back as its own empty bottle, everything else as the small jar
            Item emptyBottle = drankPotion == ModPotions.moonlitDew.get()
                    ? ModItems.emptyMoonlitDewBottle.get()
                    : ModItems.emptyFaerieBottle.get();
            event.setResultStack(new ItemStack(emptyBottle));
        }
    }
    // chance to get water dewdrop like dewdrops in the morning and after leaving offering
    @SubscribeEvent
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide) {
            return;
        }
        if (event.getPlayer().isCreative()) {
            return;
        }

        BlockState brokenBlock = event.getState();
        boolean isGrassOrFlower = brokenBlock.is(BlockTags.FLOWERS)
                || brokenBlock.is(Blocks.GRASS)
                || brokenBlock.is(Blocks.TALL_GRASS)
                || brokenBlock.is(Blocks.FERN)
                || brokenBlock.is(Blocks.LARGE_FERN);

        long timeOfDay = level.getDayTime() % 24000;
        boolean isMorning = timeOfDay < 2000;

        if (isGrassOrFlower && isMorning && level.random.nextInt(10) == 0) {
            Block.popResource(level, event.getPos(), new ItemStack(ModItems.dewdrop.get()));
        }
    }
    private static final String flightTag = "luminassimplebrewsFaerieFlight";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide) return;

        boolean hasFlight = player.hasEffect(ModEffects.faerieFlight.get());
        boolean wasGivenFlight = player.getPersistentData().getBoolean(flightTag);

        if (hasFlight && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.getPersistentData().putBoolean(flightTag, true);
            player.onUpdateAbilities();
        } else if (!hasFlight && wasGivenFlight) {
            player.getPersistentData().putBoolean(flightTag, false);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
        }
        // with wings out: drift gently down instead of falling
        boolean fallingWithWings = hasFlight
                && !player.getAbilities().flying
                && !player.onGround()
                && player.getDeltaMovement().y < 0
                && FaerieFlightEffect.isHighUp(player, 3);
        if (fallingWithWings) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 5, 0, false, false, false));
        }
    }

    // thrown splash or lingering potions leave their empty bottle where they land
    @SubscribeEvent
    public static void onPotionLands(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownPotion thrownPotion)) return;
        Level level = thrownPotion.level();
        if (level.isClientSide) return;

        ItemStack thrownItem = thrownPotion.getItem();
        Potion thrownBrew = PotionUtils.getPotion(thrownItem);
        ResourceLocation potionName = ForgeRegistries.POTIONS.getKey(thrownBrew);
        boolean isMyPotion = potionName != null && potionName.getNamespace().equals(LuminasSimpleBrews.modID);
        if (!isMyPotion) return;

        // splash potions leave tall jars, lingering potions leave vials
        Item emptyBottle;
        if (thrownItem.is(Items.LINGERING_POTION)) {
            emptyBottle = ModItems.emptyFaerieVial.get();
        } else {
            emptyBottle = ModItems.emptyTallFaerieBottle.get();
        }

        Vec3 landingSpot = event.getRayTraceResult().getLocation();
        if (FaerieBrewItem.isRadiant(thrownBrew)) {
            FaerieBrewItem.playRadiantChime(level, landingSpot.x, landingSpot.y, landingSpot.z, SoundSource.NEUTRAL);
        }
        level.addFreshEntity(new ItemEntity(level, landingSpot.x, landingSpot.y, landingSpot.z, new ItemStack(emptyBottle)));
    }

    // crafting a Rainbow Petal: a burst of petals and glowing motes, and the amethyst chime
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!event.getCrafting().is(ModItems.rainbowPetal.get())) return;
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;

        Player crafter = event.getEntity();
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, crafter.getX(), crafter.getY() + 1.2, crafter.getZ(),
                20, 0.6, 0.5, 0.6, 0.02);
        level.sendParticles(ParticleTypes.GLOW, crafter.getX(), crafter.getY() + 1.2, crafter.getZ(),
                10, 0.6, 0.5, 0.6, 0.02);
        FaerieBrewItem.playRadiantChime(level, crafter.getX(), crafter.getY(), crafter.getZ(), SoundSource.PLAYERS);
    }

    // Wilting Ward (from Radiant Lilybell Tonic) stops Poison, Hunger, Weakness and Wither from taking hold
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEntity().hasEffect(ModEffects.wiltingWard.get())) return;

        MobEffect incoming = event.getEffectInstance().getEffect();
        if (incoming == MobEffects.POISON || incoming == MobEffects.HUNGER
                || incoming == MobEffects.WEAKNESS || incoming == MobEffects.WITHER) {
            event.setResult(Event.Result.DENY);
        }
    }

    // my brewing recipes go first, so other mods' loose recipes can't steal my potions
    @SubscribeEvent
    public static void onBrewing(PotionBrewEvent.Pre event) {
        ItemStack ingredient = event.getItem(3);   // slot 3 is the top ingredient slot
        ItemStack[] normalResults = new ItemStack[3];   // one spot for each of the 3 bottles
        boolean brewedOneOfMine = false;

        for (int slot = 0; slot < 3; slot++) {     // slots 0-2 are the three bottles
            ItemStack bottle = event.getItem(slot);
            if (bottle.isEmpty()) continue;

            ItemStack myResult = ModBrewingRecipes.getMyOutput(bottle, ingredient);
            if (!myResult.isEmpty()) {
                event.setItem(slot, myResult);
                brewedOneOfMine = true;
            } else {
                // not one of mine: remember what it would normally become
                normalResults[slot] = BrewingRecipeRegistry.getOutput(bottle, ingredient);
            }
        }

        if (brewedOneOfMine) {
            // i'm handling this brew, so brew the other bottles the normal way too ~
            for (int slot = 0; slot < 3; slot++) {
                if (normalResults[slot] != null && !normalResults[slot].isEmpty()) {
                    event.setItem(slot, normalResults[slot]);
                }
            }

            // use up one ingredient (if it leaves something behind, like a bottle, that stays in the slot)
            ItemStack leftover = ingredient.hasCraftingRemainingItem() ? ingredient.getCraftingRemainingItem() : ItemStack.EMPTY;
            ingredient.shrink(1);
            if (ingredient.isEmpty()) event.setItem(3, leftover);
            event.setCanceled(true);                // tell Minecraft: done, skip your normal search
        }
    }

    // stone mortar and pestle gives extra things
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide)
            return;
        ItemStack result = event.getCrafting();
        if (!(result.is(ModItems.faerieDustPowder.get()) || result.is(ModItems.bloomDust.get()) || result.is(ModItems.goldPowder.get())))
            return;

        Container grid = event.getInventory();
        boolean usedStoneMortar = false;
        ItemStack ingredient = ItemStack.EMPTY;

        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack stack = grid.getItem(slot);
            if (stack.is(ModItems.stoneMortarAndPestle.get())) {
                usedStoneMortar = true;
            } else if (!stack.isEmpty()) {
                ingredient = stack;
            }
        }
        if (!usedStoneMortar) {
            return;
        }

        // give the player extra
        int extra = 1 + player.getRandom().nextInt(2);
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(result.getItem(), extra));

        // percentage chance to get an ingredient back
        if (player.getRandom().nextFloat() < 0.25) {
            ItemHandlerHelper.giveItemToPlayer(player, ingredient.copyWithCount(2));
        }
    }
}
