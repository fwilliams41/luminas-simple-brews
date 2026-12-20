package com.motherose.luminassimplebrews;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public class FaerieFlightEffect extends MobEffect {
    private static final DustParticleOptions goldSparkle =
            new DustParticleOptions(new Vector3f(1.0f, 0.82f, 0.3f), 1.0f);

    public FaerieFlightEffect(MobEffectCategory category, int colour) {
        super(category, colour);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level && entity.tickCount % 2 == 0) {
            level.sendParticles(goldSparkle,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    2, 0.4, 0.6, 0.4, 0);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
    // true if there are no solid blocks in the next few blocks below the entity
    public static boolean isHighUp(LivingEntity entity, int blocks) {
        BlockPos feet = entity.blockPosition();
        for (int i = 1; i <= blocks; i++) {
            BlockPos below = feet.below(i);
            if (!entity.level().getBlockState(below).getCollisionShape(entity.level(), below).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
