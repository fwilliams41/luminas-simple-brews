package com.motherose.luminassimplebrews;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

public class FiddleheadScepterItem extends Item {
    public FiddleheadScepterItem (Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
        return toolAction == ToolActions.AXE_STRIP;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // what you need from the click
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        BlockState strippedWoodState = state.getToolModifiedState(context, ToolActions.AXE_STRIP, false);
        if (strippedWoodState == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, strippedWoodState, 3 );
            Block.popResource(level, pos.above(), new ItemStack(ModItems.amber.get()));
            level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            // adds durability to the scepter
            Player player = context.getPlayer();
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
            }
            // 70% chance to drop 1 xp
            if (level.random.nextFloat() < 0.7F) {
                ExperienceOrb.award((ServerLevel) level, Vec3.atCenterOf(pos), 1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
