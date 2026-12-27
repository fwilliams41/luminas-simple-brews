package com.motherose.luminassimplebrews;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> creativeTabs =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LuminasSimpleBrews.modID);

    public static final RegistryObject<CreativeModeTab> brewsTab = creativeTabs.register("brews_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.luminassimplebrews"))
                    .icon(() -> ModItems.radiantFaerieDust.drinkStack())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.dewdrop.get());
                        output.accept(ModItems.naturesBloomOrb.get());
                        output.accept(ModItems.dustKeeperOrb.get());
                        output.accept(ModItems.mortarAndPestle.get());
                        output.accept(ModItems.stoneMortarAndPestle.get());
                        output.accept(ModItems.bloomDust.get());
                        output.accept(ModItems.faerieDustPowder.get());
                        output.accept(ModItems.rainbowPetal.get());
                        output.accept(ModItems.amber.get());
                        output.accept(ModItems.faerieFlask.get());
                        output.accept(ModItems.emptyFaerieBottle.get());
                        output.accept(ModItems.emptyTallFaerieBottle.get());
                        output.accept(ModItems.emptyWideFaerieBottle.get());
                        output.accept(ModItems.emptyFaerieVial.get());
                        output.accept(ModItems.emptyMoonlitDewBottle.get());
                        output.accept(ModItems.goldPowder.get());
                        output.accept(ModItems.frozenDew.get());
                        output.accept(ModItems.fiddleHeadScepter.get());
                        for (BrewItems brew : ModItems.allBrews) {
                            output.accept(brew.drinkStack());
                            output.accept(brew.splashStack());
                            output.accept(brew.lingeringStack());
                            output.accept(PotionUtils.setPotion(new ItemStack(Items.TIPPED_ARROW), brew.potion().get()));
                        }
                    })
                    .build());
}
