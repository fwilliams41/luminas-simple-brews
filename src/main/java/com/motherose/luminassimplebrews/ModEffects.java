package com.motherose.luminassimplebrews;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> effects =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, LuminasSimpleBrews.modID);

    public static final RegistryObject<MobEffect> faerieFlight = effects.register("faerie_flight",
            () -> new FaerieFlightEffect(MobEffectCategory.BENEFICIAL, 0xF4A6C8));

    // Lilybell Tonic's instant cleanse (stronger with each brew)
    public static final RegistryObject<MobEffect> wiltingCure = effects.register("wilting_cure",
            () -> new WiltingCureEffect(MobEffectCategory.BENEFICIAL, 0xE8F5E0));

    // from Radiant Lilybell Tonic: keeps Poison, Hunger, Weakness and Wither away for a while
    public static final RegistryObject<MobEffect> wiltingWard = effects.register("wilting_ward",
            () -> new WiltingWardEffect(MobEffectCategory.BENEFICIAL, 0xDDEFF7));
}
