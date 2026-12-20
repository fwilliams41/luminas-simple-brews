package com.motherose.luminassimplebrews;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FaerieWingsLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation wingsTexture = new ResourceLocation("textures/entity/elytra.png");
    private final ElytraModel<T> wingsModel;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public FaerieWingsLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        ModelPart root = models.bakeLayer(ClientModEvents.faerieWingsLayer);
        this.wingsModel = new ElytraModel<>(root);
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.hasEffect(ModEffects.faerieFlight.get())) return;
        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) return;

        pose.pushPose();
        // follow the body's own movement (twists and tilts from animation packs like Fresh Moves)
        if (this.getParentModel() instanceof HumanoidModel<?> humanoidModel) {
            humanoidModel.body.translateAndRotate(pose);
        }
        pose.translate(0.0f, 0.0f, 0.125f);
        this.getParentModel().copyPropertiesTo(this.wingsModel);
        this.wingsModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // while flying: spread the wings out and flap them
        boolean flying = entity instanceof Player player && player.getAbilities().flying;
        boolean gliding = !entity.onGround() && entity.getDeltaMovement().y < 0 && FaerieFlightEffect.isHighUp(entity, 3);
        if (flying || gliding) {
            // whether the player is going down
            boolean goingDown = entity.getY() - entity.yo < -0.05;

            // always fluttering: quick while flying or hovering, slow while drifting down
            float flutterSpeed = goingDown ? 0.6f : 2.2f;
            float flutter = Mth.sin(ageInTicks * flutterSpeed) * 0.25f;

            this.leftWing.xRot = 0.15f;
            this.leftWing.yRot = 0f;
            this.leftWing.zRot = -0.8f + flutter;
            this.rightWing.xRot = this.leftWing.xRot;
            this.rightWing.yRot = 0f;
            this.rightWing.zRot = -this.leftWing.zRot;
        }

        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(wingsTexture), false, false);
        this.wingsModel.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
        pose.popPose();
    }
}


