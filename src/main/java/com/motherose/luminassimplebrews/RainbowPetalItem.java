package com.motherose.luminassimplebrews;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// The Rainbow Petal drifts petals and little glowing motes around it, just like a blessed Moonlit Pool,
// whether you're holding it or it's lying on the ground.
// (its twinkling sparkles are in the animated texture, rainbow_petal.png + .mcmeta)
public class RainbowPetalItem extends Item {

    public RainbowPetalItem(Properties properties) {
        super(properties);
    }

    // held in either hand: petals drift around you
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide || !(entity instanceof LivingEntity holder)) return;
        boolean inHand = selected || holder.getOffhandItem() == stack;
        if (inHand) {
            drift(level, holder.getX(), holder.getY() + 1.0, holder.getZ(), 0.6, level.getRandom());
        }
    }

    // dropped on the ground: petals drift around it
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity itemEntity) {
        Level level = itemEntity.level();
        if (level.isClientSide) {
            drift(level, itemEntity.getX(), itemEntity.getY() + 0.3, itemEntity.getZ(), 0.3, level.getRandom());
        }
        return false;   // let the item behave normally otherwise
    }

    // the same petals + glow the Moonlit Pool uses, a little less often so it stays gentle
    private static void drift(Level level, double x, double y, double z, double spread, RandomSource random) {
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.CHERRY_LEAVES,
                    x + (random.nextDouble() - 0.5) * spread * 2, y + random.nextDouble() * 0.4,
                    z + (random.nextDouble() - 0.5) * spread * 2, 0, 0.02, 0);
        }
        if (random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.GLOW,
                    x + (random.nextDouble() - 0.5) * spread * 2, y + random.nextDouble() * 0.4,
                    z + (random.nextDouble() - 0.5) * spread * 2, 0, 0.02, 0);
        }
    }
}
