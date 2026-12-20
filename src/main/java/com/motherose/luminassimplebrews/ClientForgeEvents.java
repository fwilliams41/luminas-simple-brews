package com.motherose.luminassimplebrews;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LuminasSimpleBrews.modID, value = Dist.CLIENT)
public class ClientForgeEvents {
    private static boolean tiltedThisFrame = false;

    // lean the player forward while flying with Faerie Flight
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        tiltedThisFrame = player.getAbilities().flying && player.hasEffect(ModEffects.faerieFlight.get());
        if (!tiltedThisFrame) return;

        float partialTick = event.getPartialTick();
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        double moveX = player.getX() - player.xo;
        double moveZ = player.getZ() - player.zo;
        float speed = (float) Math.sqrt(moveX * moveX + moveZ * moveZ);
        float tilt = Mth.clamp(speed * 150f, 0f, 25f);   // a gentle forward lean, like a faerie, not a dive

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0, 0.9, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
        pose.mulPose(Axis.XP.rotationDegrees(tilt));
        pose.mulPose(Axis.YP.rotationDegrees(bodyYaw));
        pose.translate(0, -0.9, 0);
    }

    // undo the lean after the player is drawn
    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (tiltedThisFrame) {
            event.getPoseStack().popPose();
            tiltedThisFrame = false;
        }
    }

    // hide your hands in first person while flying with Faerie Flight
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.getAbilities().flying && player.hasEffect(ModEffects.faerieFlight.get())) {
            event.setCanceled(true);
        }
    }
}
