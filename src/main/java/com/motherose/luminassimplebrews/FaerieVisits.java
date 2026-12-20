package com.motherose.luminassimplebrews;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LuminasSimpleBrews.modID)
public class FaerieVisits {
    private static final int searchRadius = 16;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % 100 != 0) return;
        if (!isFaerieNight(level)) return;

        for (ServerPlayer player : level.players()) {
            BlockPos centre = player.blockPosition();
            for (int x = -searchRadius; x <= searchRadius; x++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    int surfaceX = centre.getX() + x;
                    int surfaceZ = centre.getZ() + z;
                    int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, surfaceX, surfaceZ) - 1;
                    BlockPos surfacePos = new BlockPos(surfaceX, surfaceY, surfaceZ);

                    if (isOfferingWater(level, surfacePos)) {
                        tryTransformPool(level, surfacePos);
                    }
                }
            }
        }
    }
    // is  it nighttime?
    private static boolean isFaerieNight(ServerLevel level) {
        long timeOfDay = level.getDayTime() % 24000;
        boolean isNight = timeOfDay >= 13000 && timeOfDay < 23000;
        int moonPhase = level.getMoonPhase();
        return isNight && (moonPhase == 0 || moonPhase == 4);
    }
    // earth and sky rules
    private static boolean isOfferingWater(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER)
                && level.getFluidState(pos).isSource()
                && level.canSeeSky(pos.above())
                && level.getBlockState(pos.below()).is(BlockTags.DIRT);
    }
    // faeries finding 2x2 rule
    private static void tryTransformPool(ServerLevel level, BlockPos pos) {
        for (int dx = -1; dx <= 0; dx++) {
            for (int dz = -1; dz <= 0; dz++) {
                BlockPos corner = pos.offset(dx, 0, dz);
                if (isOfferingPool(level, corner)) {
                    transformPool(level, corner);
                    return;
                }
            }
        }
    }

    private static boolean isOfferingPool(ServerLevel level, BlockPos corner) {
        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 2; z++) {
                BlockPos checkPos = corner.offset(x, 0, z);
                boolean insidePool = x >= 0 && x <= 1 && z >= 0 && z <= 1;

                if (insidePool && !isOfferingWater(level, checkPos)) return false;
                if (!insidePool && !level.getFluidState(checkPos).isEmpty()) return false;
            }
        }
        return true;
    }
    // faeries transform water
    private static void transformPool(ServerLevel level, BlockPos corner) {
        for (int x = 0; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
                BlockPos poolPos = corner.offset(x, 0, z);
                level.setBlock(poolPos, ModBlocks.moonlitPool.get().defaultBlockState(), 3);
                level.sendParticles(ParticleTypes.END_ROD,
                        poolPos.getX() + 0.5, poolPos.getY() + 1, poolPos.getZ() + 0.5,
                        8, 0.3, 0.3, 0.3, 0.02);
            }
        }
        level.playSound(null, corner, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 1f);
    }
}