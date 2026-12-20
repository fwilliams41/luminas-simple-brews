package com.motherose.luminassimplebrews;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> blocks =
            DeferredRegister.create(ForgeRegistries.BLOCKS, LuminasSimpleBrews.modID);

    public static final RegistryObject<Block> moonlitPool = blocks.register("moonlit_pool",
            () -> new MoonlitPoolBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .strength(100f)
                    .lightLevel(state -> 7)
                    .lightLevel(state -> 7)
                    .randomTicks()
            ));
    }
