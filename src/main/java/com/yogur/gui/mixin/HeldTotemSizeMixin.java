package com.yogur.gui.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class HeldTotemSizeMixin {
    @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), require = 2)
    private void yogur$scaleHeldTotem(ItemStackRenderState renderState, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int flags,
            PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float swing, float equip, InteractionHand hand, float handHeight,
            ItemStack stack, float partialTick, PoseStack outerPose, SubmitNodeCollector outerCollector, int packedLight) {
        if (!stack.is(Items.TOTEM_OF_UNDYING)) {
            renderState.submit(pose, collector, light, overlay, flags);
            return;
        }
        float scale = YogurGuiClient.CONFIG.heldTotemScale / 100.0F;
        pose.pushPose();
        try {
            pose.scale(scale, scale, scale);
            renderState.submit(pose, collector, light, overlay, flags);
        } finally {
            pose.popPose();
        }
    }
}
