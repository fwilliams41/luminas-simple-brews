package com.motherose.luminassimplebrews;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModPotions {
    public static final DeferredRegister<Potion> potions =
            DeferredRegister.create(ForgeRegistries.POTIONS, LuminasSimpleBrews.modID);

    // Lilybell Tonic: Regeneration + Wilting Cure (the cure is instant, so its duration is just 1)
    public static final RegistryObject<Potion> lilybellTonic = ModPotions.potions.register("lilybell_tonic",
            () -> new Potion(new MobEffectInstance(MobEffects.REGENERATION, 1200, 0),
                    new MobEffectInstance(ModEffects.wiltingCure.get(), 1, 0)));

    public static final RegistryObject<Potion> faintLilybellTonic = ModPotions.potions.register("faint_lilybell_tonic",
            () -> new Potion(new MobEffectInstance(MobEffects.REGENERATION, 2400, 0),
                    new MobEffectInstance(ModEffects.wiltingCure.get(), 1, 1)));

    public static final RegistryObject<Potion> radiantLilybellTonic = ModPotions.potions.register("radiant_lilybell_tonic",
            () -> new Potion(new MobEffectInstance(MobEffects.REGENERATION, 4800, 1),
                    new MobEffectInstance(ModEffects.wiltingCure.get(), 1, 2)));

    public static final RegistryObject<Potion> moonlitDew = potions.register("moonlit_dew",
            Potion::new);

    public static final RegistryObject<Potion> faerieDust = potions.register("faerie_dust",
            () -> new Potion(new MobEffectInstance(ModEffects.faerieFlight.get(), 2400, 0)));

    public static final RegistryObject<Potion> faintFaerieDust = potions.register("faint_faerie_dust",
            () -> new Potion(new MobEffectInstance(ModEffects.faerieFlight.get(), 4800, 0)));

    public static final RegistryObject<Potion> radiantFaerieDust = potions.register("radiant_faerie_dust",
            () -> new Potion(new MobEffectInstance(ModEffects.faerieFlight.get(), 9600, 0)));
}



