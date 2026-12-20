package com.motherose.luminassimplebrews.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.advancements.Advancement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AdvancementWidget.class)
public class AdvancementWidgetMixin {
    private static final ResourceLocation pinkWidgets = new ResourceLocation("luminassimplebrews", "textures/gui/advancements/widgets.png");
    private static final ResourceLocation vanillaWidgets = new ResourceLocation("minecraft", "textures/gui/advancements/widgets.png");

    @Shadow @Final private Advancement advancement;

    @Redirect(
            method = {"draw", "drawHover"},
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/client/gui/screens/advancements/AdvancementWidget;WIDGETS_LOCATION:Lnet/minecraft/resources/ResourceLocation;",
                    opcode = Opcodes.GETSTATIC))
    private ResourceLocation luminassimplebrews$swapWidgets() {
        if (advancement.getId().getNamespace().equals("luminassimplebrews")) {
            return pinkWidgets;
        }
        return vanillaWidgets;
    }
    @Redirect(
            method = "drawHover",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"))
    private int luminassimplebrews$noShadow(GuiGraphics guiGraphics, Font font, FormattedCharSequence text, int x, int y, int colour) {
        boolean isMine = advancement.getId().getNamespace().equals("luminassimplebrews");
        return guiGraphics.drawString(font, text, x, y, colour, !isMine);
    }
}