package com.motherose.luminassimplebrews;


import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// main mod class: registers everything when the game loads
@Mod(LuminasSimpleBrews.modID)
public class LuminasSimpleBrews {
    public static final String modID = "luminassimplebrews";
    public static final Logger logger = LogUtils.getLogger();

    public LuminasSimpleBrews() {
        logger.info("Lumina is brewing!");
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEffects.effects.register(modEventBus);
        ModPotions.potions.register(modEventBus);
        ModItems.items.register(modEventBus);
        ModBlocks.blocks.register(modEventBus);
        ModCreativeTabs.creativeTabs.register(modEventBus);
        ModRecipes.serializers.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
    }
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModBrewingRecipes::register);
    }
}
