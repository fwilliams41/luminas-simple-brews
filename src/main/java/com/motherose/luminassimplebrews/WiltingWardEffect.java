package com.motherose.luminassimplebrews;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

// Wilting Ward: given by the Radiant Lilybell Tonic's Wilting Cure.
// While it lasts, Poison, Hunger, Weakness and Wither can't take hold (see ModEvents.onEffectApplicable).
public class WiltingWardEffect extends MobEffect {

    public WiltingWardEffect(MobEffectCategory category, int colour) {
        super(category, colour);
    }
}
