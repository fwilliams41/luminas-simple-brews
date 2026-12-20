package com.motherose.luminassimplebrews;

import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = LuminasSimpleBrews.modID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    // the faerie wings get their own model name, so other mods (like Fresh Moves) don't re-animate them as an elytra
    public static final ModelLayerLocation faerieWingsLayer =
            new ModelLayerLocation(new ResourceLocation(LuminasSimpleBrews.modID, "faerie_wings"), "main");

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(faerieWingsLayer, ElytraModel::createLayer);   // same shape as the elytra
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation potionId = new ResourceLocation(LuminasSimpleBrews.modID, "potion_id");
            ItemProperties.register(Items.POTION, potionId, (stack, level, entity, seed) -> getPotionId(stack));
            ItemProperties.register(Items.SPLASH_POTION, potionId, (stack, level, entity, seed) -> getPotionId(stack));
            ItemProperties.register(Items.LINGERING_POTION, potionId, (stack, level, entity, seed) -> getPotionId(stack));
        });
    }

    // works out which of my potions is in the bottle, so the models know which texture to show
    private static float getPotionId(ItemStack stack) {
        Potion brewedPotion = PotionUtils.getPotion(stack);
        if (brewedPotion == ModPotions.lilybellTonic.get()) {
            return 1f;
        }
        if (brewedPotion == ModPotions.faintLilybellTonic.get()) {
            return 2f;
        }
        if (brewedPotion == ModPotions.radiantLilybellTonic.get()) {
            return 3f;
        }
        if (brewedPotion == ModPotions.moonlitDew.get()) {
            return 4f;
        }
        if (brewedPotion == ModPotions.faerieDust.get()) {
            return 5f;
        }
        if (brewedPotion == ModPotions.faintFaerieDust.get()) {
            return 6f;
        }
        if (brewedPotion == ModPotions.radiantFaerieDust.get()) {
            return 7f;
        }
        return 0f; // not one of mine, so use the normal vanilla bottle

    }
    @SubscribeEvent
    public static void onBlockColours(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> 0xBFE6FF, ModBlocks.moonlitPool.get());
    }
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new FaerieWingsLayer<>(renderer, event.getEntityModels()));
            }
        }
    }

}
