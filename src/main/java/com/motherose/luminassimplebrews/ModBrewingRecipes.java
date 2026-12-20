package com.motherose.luminassimplebrews;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;

import java.util.ArrayList;
import java.util.List;

public class ModBrewingRecipes {
    // every brewing recipe from this mod, so they can be checked before other mods' recipes
    private static final List<BrewingRecipe> myRecipes = new ArrayList<>();

    public static void register() {

        // ---------- Lilybell Tonic (Regeneration, green bottles) ---------- //

        // Moonlit Dew + Nature's Bloom Orb -> Lilybell Tonic
        addBrew(ModItems.moonlitDew, Ingredient.of(ModItems.naturesBloomOrb.get()), ModItems.lilybellTonic);

        // Lilybell Tonic + Bloom Dust (the orb, ground with a Mortar & Pestle) -> Faint Lilybell Tonic (pale green)
        addBrew(ModItems.lilybellTonic, Ingredient.of(ModItems.bloomDust.get()), ModItems.faintLilybellTonic);

        // Faint Lilybell Tonic + Rainbow Petal -> Radiant Lilybell Tonic (strongest, deep green)
        addBrew(ModItems.faintLilybellTonic, Ingredient.of(ModItems.rainbowPetal.get()), ModItems.radiantLilybellTonic);


        // ---------- Faerie Dust (Faerie Flight, pink bottles) ---------- //

        // Moonlit Dew + Dust Keeper's Orb -> Faerie Dust
        addBrew(ModItems.moonlitDew, Ingredient.of(ModItems.dustKeeperOrb.get()), ModItems.faerieDust);

        // Faerie Dust + Faerie Dust Powder (the orb, ground with a Mortar & Pestle) -> Faint Faerie Dust (longer flight)
        addBrew(ModItems.faerieDust, Ingredient.of(ModItems.faerieDustPowder.get()), ModItems.faintFaerieDust);

        // Faint Faerie Dust + Rainbow Petal -> Radiant Faerie Dust (longest flight)
        addBrew(ModItems.faintFaerieDust, Ingredient.of(ModItems.rainbowPetal.get()), ModItems.radiantFaerieDust);

        for (BrewItems brew : ModItems.allBrews) {
            // ---------- Splash versions: any of my potions + Frozen Dewdrop ---------- //
            addRecipe(brew.drinkStack(), Ingredient.of(ModItems.frozenDew.get()), brew.splashStack());

            // ---------- Lingering versions: any of my splash potions + Amber ---------- //
            addRecipe(brew.splashStack(), Ingredient.of(ModItems.amber.get()), brew.lingeringStack());
        }
    }

    // helper: "this potion + this item -> that potion" (drinkable bottles)
    private static void addBrew(BrewItems input, Ingredient ingredient, BrewItems output) {
        addRecipe(input.drinkStack(), ingredient, output.drinkStack());
    }

    // helper: "this bottle + this item -> that bottle"
    private static void addRecipe(ItemStack input, Ingredient ingredient, ItemStack output) {
        BrewingRecipe recipe = new BrewingRecipe(StrictNBTIngredient.of(input), ingredient, output);
        myRecipes.add(recipe);
        BrewingRecipeRegistry.addRecipe(recipe);
    }

    // returns the result if one of MY recipes matches this bottle + ingredient, otherwise nothing
    public static ItemStack getMyOutput(ItemStack bottle, ItemStack ingredient) {
        for (BrewingRecipe recipe : myRecipes) {
            ItemStack result = recipe.getOutput(bottle, ingredient);
            if (!result.isEmpty()) return result;
        }
        return ItemStack.EMPTY;
    }
}
