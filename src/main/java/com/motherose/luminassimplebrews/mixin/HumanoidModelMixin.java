package com.motherose.luminassimplebrews.mixin;

import com.motherose.luminassimplebrews.FaerieFlightEffect;
import com.motherose.luminassimplebrews.ModEffects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.WeakHashMap;

// runs right after Minecraft poses the arms and legs, so our faerie pose isn't overwritten
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {

    // for each player: { body blend, arm blend, last ageInTicks }; blends ease between 0 (normal) and 1 (faerie pose)
    @Unique
    private static final Map<LivingEntity, float[]> luminassimplebrews$blends = new WeakHashMap<>();

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void luminassimplebrews$faeriePose(T entity, float limbSwing, float limbSwingAmount,
                                               float ageInTicks, float netHeadYaw, float headPitch,
                                               CallbackInfo ci) {
        if (!(entity instanceof Player player)) return;
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;

        boolean hasWings = player.hasEffect(ModEffects.faerieFlight.get());
        boolean flying = player.getAbilities().flying;
        boolean gliding = !player.onGround() && player.getDeltaMovement().y < 0 && FaerieFlightEffect.isHighUp(player, 3);
        boolean inFaeriePose = hasWings && (flying || gliding);

        // the arms go back to normal while swinging or using an item, so you can see yourself click
        boolean armsBusy = model.attackTime > 0 || player.isUsingItem();

        float[] state = luminassimplebrews$blends.computeIfAbsent(player, p -> new float[]{0f, 0f, ageInTicks});
        float timePassed = Mth.clamp(ageInTicks - state[2], 0f, 1f);
        state[2] = ageInTicks;

        float easeSpeed = 0.15f * timePassed;   // about a third of a second to blend fully in or out
        state[0] = luminassimplebrews$approach(state[0], inFaeriePose ? 1f : 0f, easeSpeed);
        state[1] = luminassimplebrews$approach(state[1], inFaeriePose && !armsBusy ? 1f : 0f, easeSpeed * 2f);

        float bodyBlend = state[0];
        float armBlend = state[1];
        if (bodyBlend <= 0f && armBlend <= 0f) return;

        float sway = Mth.sin(ageInTicks * 0.1f) * 0.08f;   // a slow, gentle drift

        // arms: relaxed, a little forward and out to the sides
        luminassimplebrews$blendTo(model.rightArm, armBlend, -0.25f + sway, 0f, 0.3f);
        luminassimplebrews$blendTo(model.leftArm, armBlend, -0.25f - sway, 0f, -0.3f);

        // legs: trailing softly behind, one a little further back than the other
        luminassimplebrews$blendTo(model.rightLeg, bodyBlend, 0.3f + sway, 0f, 0.05f);
        luminassimplebrews$blendTo(model.leftLeg, bodyBlend, 0.6f - sway, 0f, -0.05f);
    }

    // moves a value towards a target by at most "step"
    @Unique
    private static float luminassimplebrews$approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    // blends a body part from its normal pose towards the faerie pose
    @Unique
    private static void luminassimplebrews$blendTo(ModelPart part, float blend, float xRot, float yRot, float zRot) {
        part.xRot = Mth.lerp(blend, part.xRot, xRot);
        part.yRot = Mth.lerp(blend, part.yRot, yRot);
        part.zRot = Mth.lerp(blend, part.zRot, zRot);
    }
}
