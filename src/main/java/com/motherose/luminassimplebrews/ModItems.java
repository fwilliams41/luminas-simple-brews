package com.motherose.luminassimplebrews;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> items =
            DeferredRegister.create(ForgeRegistries.ITEMS, LuminasSimpleBrews.modID);

    // font colors
    public static final Rarity goldRarity = Rarity.create("luminassimplebrews_gold", ChatFormatting.GOLD);
    public static final Rarity frostRarity = Rarity.create("luminassimplebrews_frost", ChatFormatting.AQUA);

    // ---------- starting items ---------- //
    public static final RegistryObject<Item> dewdrop = items.register("water_dewdrop",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> faerieFlask = items.register("faerie_flask",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // ---------- empty faerie bottle and their variants ---------- //
    public static final RegistryObject<Item> emptyFaerieBottle = items.register("empty_faerie_bottle",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> emptyTallFaerieBottle = items.register("empty_tall_faerie_bottle",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> emptyWideFaerieBottle = items.register("empty_wide_faerie_bottle",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> emptyFaerieVial = items.register("empty_faerie_vial",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> emptyMoonlitDewBottle = items.register("empty_moonlit_dew_bottle",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // ---------- talent orbs ---------- //
    public static final RegistryObject<Item> naturesBloomOrb = items.register("natures_bloom_orb",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> dustKeeperOrb = items.register("dust_keeper_orb",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // ---------- mortar and pestle ---------- //
    // grinds the orbs/gold ingots in the crafting grid, and stays behind every time
    public static final RegistryObject<Item> mortarAndPestle = items.register("mortar_and_pestle",
            () -> new MortarAndPestleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> stoneMortarAndPestle = items.register("stone_mortar_and_pestle",
            () -> new MortarAndPestleItem(new Item.Properties().stacksTo(1)));

    // ---------- potion levels ---------- //
    // gold powder is ground from gold ingots and can be used as brewing stand fuel instead of blaze rods
    public static final RegistryObject<Item> goldPowder = items.register("gold_powder",
            () -> new Item(new Item.Properties().rarity(goldRarity)));

    // the Dust Keeper's and Nature's Bloom Orbs can be ground with a Mortar & Pestle (for Faint potions)
    public static final RegistryObject<Item> bloomDust = items.register("bloom_dust",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> faerieDustPowder = items.register("faerie_dust_powder",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));


    // ---------- potion variants ---------- //

    // amber is harvested from tree logs with the fiddlehead scepter, it is used to create lingering versions of the potions
    public static final RegistryObject<Item> amber = items.register("amber",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // rainbow petal creates the radiant (strong) versions of the potions
    public static final RegistryObject<Item> rainbowPetal = items.register("rainbow_petal",
            () -> new RainbowPetalItem(new Item.Properties().rarity(Rarity.RARE)));

    // frozen dewdrop creates the splash version of potions
    public static final RegistryObject<Item> frozenDew = items.register("frozen_dewdrop",
            () -> new Item(new Item.Properties().rarity(frostRarity)));

    // ---------- tools ---------- //
    public static final RegistryObject<Item> fiddleHeadScepter = items.register("fiddlehead_scepter",
            () -> new FiddleheadScepterItem(new Item.Properties().durability(59).rarity(Rarity.UNCOMMON)));

    // ---------- my potions, each with its own drinkable, splash and lingering item ---------- //
    // the item names match the model files: lilybell_tonic_potion, lilybell_tonic_splash, lilybell_tonic_lingering
    public static final List<BrewItems> allBrews = new ArrayList<>();

    public static final BrewItems moonlitDew = brew("moonlit_dew", ModPotions.moonlitDew);
    public static final BrewItems lilybellTonic = brew("lilybell_tonic", ModPotions.lilybellTonic);
    public static final BrewItems faintLilybellTonic = brew("faint_lilybell_tonic", ModPotions.faintLilybellTonic);
    public static final BrewItems radiantLilybellTonic = brew("radiant_lilybell_tonic", ModPotions.radiantLilybellTonic);
    public static final BrewItems faerieDust = brew("faerie_dust", ModPotions.faerieDust);
    public static final BrewItems faintFaerieDust = brew("faint_faerie_dust", ModPotions.faintFaerieDust);
    public static final BrewItems radiantFaerieDust = brew("radiant_faerie_dust", ModPotions.radiantFaerieDust);

    // helper: registers the three bottles of one potion
    private static BrewItems brew(String name, RegistryObject<Potion> potion) {
        RegistryObject<Item> drink = items.register(name + "_potion",
                () -> new FaerieBrewItem(brewProperties(), potion));
        RegistryObject<Item> splash = items.register(name + "_splash",
                () -> new FaerieThrowableBrewItem(brewProperties(), potion, Items.SPLASH_POTION, SoundEvents.SPLASH_POTION_THROW));
        RegistryObject<Item> lingering = items.register(name + "_lingering",
                () -> new FaerieThrowableBrewItem(brewProperties(), potion, Items.LINGERING_POTION, SoundEvents.LINGERING_POTION_THROW));

        BrewItems bottles = new BrewItems(potion, drink, splash, lingering);
        allBrews.add(bottles);
        return bottles;
    }

    private static Item.Properties brewProperties() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON);
    }
}
