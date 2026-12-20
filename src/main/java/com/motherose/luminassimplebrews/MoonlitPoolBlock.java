package com.motherose.luminassimplebrews;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public class MoonlitPoolBlock extends Block {
    public static final IntegerProperty bottles = IntegerProperty.create("bottles", 1, 3);

    public MoonlitPoolBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(bottles, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(bottles);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (!heldItem.is(ModItems.faerieFlask.get())) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            ItemStack moonlitDewBottle = ModItems.moonlitDew.drinkStack();
            player.setItemInHand(hand, ItemUtils.createFilledResult(heldItem, player, moonlitDewBottle));
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);

            int bottlesLeft = state.getValue(bottles);
            for (BlockPos poolPos : findPool(level, pos)) {
                if (bottlesLeft > 1) {
                    level.setBlock(poolPos, level.getBlockState(poolPos).setValue(bottles, bottlesLeft - 1), 3);
                } else {
                    level.removeBlock(poolPos, false);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 0.9;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.CHERRY_LEAVES, x, y, z, 0, 0.02, 0);
        }
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 0.9;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.GLOW, x, y, z, 0, 0.02, 0);
        }
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        long timeOfDay = level.getDayTime() % 24000;
        boolean isDaytime = timeOfDay >= 23000 || timeOfDay < 13000;

        if (isDaytime) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);

            if (random.nextInt(2) == 0) {
                Item[] leftoverGifts = {
                        ModItems.dewdrop.get(),
                        ModItems.naturesBloomOrb.get(),
                        ModItems.dustKeeperOrb.get()
                };
                Item gift = leftoverGifts[random.nextInt(leftoverGifts.length)];
                Block.popResource(level, pos.above(), new ItemStack(gift));
            }
        }
    }

    private List<BlockPos> findPool(Level level, BlockPos start) {
        List<BlockPos> pool = new ArrayList<>();
        pool.add(start);

        for (int i = 0; i < pool.size(); i++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos neighbour = pool.get(i).relative(side);
                if (level.getBlockState(neighbour).is(this) && !pool.contains(neighbour) && pool.size() < 4) {
                    pool.add(neighbour);
                }
            }
        }
        return pool;
    }
}
