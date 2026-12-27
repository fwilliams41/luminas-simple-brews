package com.motherose.luminassimplebrews.mixin;

import net.minecraft.advancements.Advancement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "betteradvancements.common.gui.BetterAdvancementWidget", remap = false)
public class BetterAdvancementWidgetMixin {
    private static final ResourceLocation pinkWidgets = new ResourceLocation("luminassimplebrews", "textures/gui/advancements/better_widgets.png");
    private static final ResourceLocation betterWidgets = new ResourceLocation("betteradvancements", "textures/gui/widgets.png");

    @Shadow @Final private Advancement advancement;

    // pink boxes for my advancements
    @Redirect(
            method = {"draw", "drawHover", "render9Sprite"},
            at = @At(value = "FIELD",
                    target = "Lbetteradvancements/common/reference/Resources$Gui;WIDGETS:Lnet/minecraft/resources/ResourceLocation;",
                    opcode = Opcodes.GETSTATIC),
            require = 0)
    private ResourceLocation luminassimplebrews$swapBetterWidgets() {
        if (advancement.getId().getNamespace().equals("luminassimplebrews")) {
            return pinkWidgets;
        }
        return betterWidgets;
    }

    // dark berry title with no shadow for my advancements
    @Redirect(
            method = "drawHover",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I",
                    remap = true),
            require = 0)
    private int luminassimplebrews$berryTitle(GuiGraphics guiGraphics, Font font, String text, int x, int y, int colour) {
        if (advancement.getId().getNamespace().equals("luminassimplebrews")) {
            return guiGraphics.drawString(font, text, x, y, 0x6B1240, false);
        }
        return guiGraphics.drawString(font, text, x, y, colour);
    }
}