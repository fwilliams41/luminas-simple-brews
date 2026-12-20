package com.motherose.luminassimplebrews;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import org.joml.Vector3f;

import java.util.function.Consumer;

// Wilting Cure: an instant cleanse from the Lilybell Tonic.
// It happens the moment the tonic is drunk, splashed or walked through (lingering), and gets stronger with the brew:
//   amplifier 0 (Lilybell Tonic):         removes Poison
//   amplifier 1 (Faint Lilybell Tonic):   also removes Hunger and Weakness
//   amplifier 2 (Radiant Lilybell Tonic): also removes Wither, then Wilting Ward keeps them away for 30 seconds
public class WiltingCureEffect extends MobEffect {
    private static final DustParticleOptions whitePetal =
            new DustParticleOptions(new Vector3f(1.0f, 1.0f, 0.95f), 1.0f);
    private static final int wardTicks = 600;   // 30 seconds

    public WiltingCureEffect(MobEffectCategory category, int colour) {
        super(category, colour);
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        entity.removeEffect(MobEffects.POISON);
        if (amplifier >= 1) {
            entity.removeEffect(MobEffects.HUNGER);
            entity.removeEffect(MobEffects.WEAKNESS);
        }
        if (amplifier >= 2) {
            entity.removeEffect(MobEffects.WITHER);
            entity.addEffect(new MobEffectInstance(ModEffects.wiltingWard.get(), wardTicks, 0));
        }

        // a little burst of white petals
        level.sendParticles(whitePetal,
                entity.getX(), entity.getY() + 1.0, entity.getZ(),
                20, 0.5, 0.6, 0.5, 0);
    }

    // the effect's icon is a real Lily of the Valley, drawn straight from the game's own item
    @Override
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept(new IClientMobEffectExtensions() {
            private final ItemStack lily = new ItemStack(Items.LILY_OF_THE_VALLEY);

            // in the inventory's effect list (x, y is the 18x18 icon spot; items are 16x16)
            @Override
            public boolean renderInventoryIcon(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen,
                                               GuiGraphics graphics, int x, int y, int blitOffset) {
                graphics.renderItem(lily, x + 1, y + 1);
                return true;
            }

            // in the top-right corner of the screen (x, y is the corner of the effect's box)
            @Override
            public boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics graphics,
                                         int x, int y, float z, float alpha) {
                graphics.renderItem(lily, x + 4, y + 4);
                return true;
            }
        });
    }
}
