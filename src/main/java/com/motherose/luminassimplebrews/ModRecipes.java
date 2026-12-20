package com.motherose.luminassimplebrews;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

// my special crafting recipes that need their own rules (they can't be written as a normal recipe file)
public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> serializers =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, LuminasSimpleBrews.modID);

    // recipe file: {"type": "luminassimplebrews:rainbow_petal"}
    public static final RegistryObject<RecipeSerializer<RainbowPetalRecipe>> rainbowPetal =
            serializers.register("rainbow_petal", () -> new SimpleCraftingRecipeSerializer<>(RainbowPetalRecipe::new));

    // recipe file: {"type": "luminassimplebrews:natures_bloom_orb"}
    public static final RegistryObject<RecipeSerializer<NaturesBloomOrbRecipe>> naturesBloomOrb =
            serializers.register("natures_bloom_orb", () -> new SimpleCraftingRecipeSerializer<>(NaturesBloomOrbRecipe::new));

    // recipe file: {"type": "luminassimplebrews:dust_keeper_orb"}
    public static final RegistryObject<RecipeSerializer<DustKeeperOrbRecipe>> dustKeeperOrb = serializers.register("dust_keeper_orb",
            () -> new SimpleCraftingRecipeSerializer<>(DustKeeperOrbRecipe::new));

    // recipe file: {"type": "luminassimplebrews:stone_mortar_upgrade"}
    public static final RegistryObject<RecipeSerializer<StoneMortarUpgradeRecipe>> stoneMortarUpgrade =
            serializers.register("stone_mortar_upgrade", () -> new SimpleCraftingRecipeSerializer<>(StoneMortarUpgradeRecipe::new));
}
