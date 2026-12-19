package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.hud.bar.Bar;
import net.minecraft.text.Text;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Shadow protected abstract void renderHotbar(DrawContext context, RenderTickCounter tickCounter);
    @Unique private static int yogurgui$statusBottom;

    @Redirect(method = "renderMainHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/InGameHud;renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"), require = 1)
    private void yogurgui$renderHotbar(InGameHud hud, DrawContext context, RenderTickCounter tickCounter) {
        yogurgui$statusBottom = YogurGuiClient.CONFIG.topOffset + 29;
        int delta = YogurGuiClient.CONFIG.enabled
                ? YogurGuiClient.CONFIG.topOffset - (context.getScaledWindowHeight() - 23) : 0;
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(0.0F, delta);
            ((InGameHudMixin)(Object) hud).renderHotbar(context, tickCounter);
        } finally {
            context.getMatrices().popMatrix();
        }
        com.yogur.gui.EquipmentHud.render(context);
    }

    // Reflect sprite POSITIONS around the status baseline, never the sprites.
    // Vanilla's upward-growing heart, armor, air and mount rows now grow down.
    @Unique
    private static int yogurgui$mirrorStatusY(int y) {
        if (!YogurGuiClient.CONFIG.enabled) return y;
        int vanillaBaseline = MinecraftClient.getInstance().getWindow().getScaledHeight() - 39;
        int mirroredY = YogurGuiClient.CONFIG.topOffset + 31 + vanillaBaseline - y;
        yogurgui$statusBottom = Math.max(yogurgui$statusBottom, mirroredY + 9);
        return mirroredY;
    }

    @ModifyArg(method = {"drawHeart", "renderFood", "renderAirBubbles", "renderMountHealth"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"), index = 3, require = 1)
    private int yogurgui$mirrorStatusSprite(int y) {
        return yogurgui$mirrorStatusY(y);
    }

    @ModifyArg(method = "renderArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"), index = 3, require = 1)
    private static int yogurgui$mirrorArmorSprite(int y) {
        return yogurgui$mirrorStatusY(y);
    }

    // Position the name below the lowest status sprite drawn this frame.
    // Only change Y: preserve vanilla centering, rarity, background and fading.
    @ModifyArg(method = "renderHeldItemTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithBackground(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIII)V"), index = 3, require = 1)
    private int yogurgui$moveHeldItemName(int y) {
        return YogurGuiClient.CONFIG.enabled ? yogurgui$statusBottom + 4 : y;
    }

    // ActionBar uses the same original text, fade and tint, rendered in the top HUD area.
    @Redirect(method = "renderOverlayMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithBackground(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIII)V"), require = 1)
    private void yogurgui$renderActionBarAtTop(DrawContext context, TextRenderer renderer, Text text, int x, int y, int width, int color) {
        if (!YogurGuiClient.CONFIG.enabled) {
            context.drawTextWithBackground(renderer, text, x, y, width, color);
            return;
        }
        int targetY = YogurGuiClient.CONFIG.topOffset + 34;
        context.drawTextWithBackground(renderer, text, x, targetY, width, color);
    }

    // Move the active bar (experience/jump/etc.) directly below the hotbar.
    @Redirect(method = "renderMainHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderBar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"), require = 1)
    private void yogurgui$renderBar(Bar bar, DrawContext context, RenderTickCounter ticks) {
        yogurgui$renderBarPart(bar, context, ticks, false);
    }

    @Redirect(method = "renderMainHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderAddons(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"), require = 1)
    private void yogurgui$renderBarAddons(Bar bar, DrawContext context, RenderTickCounter ticks) {
        yogurgui$renderBarPart(bar, context, ticks, true);
    }

    @Unique
    private static void yogurgui$renderBarPart(Bar bar, DrawContext context, RenderTickCounter ticks, boolean addons) {
        int delta = YogurGuiClient.CONFIG.enabled
                ? YogurGuiClient.CONFIG.topOffset + 24 - (context.getScaledWindowHeight() - 29) : 0;
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(0.0F, delta);
            if (addons) bar.renderAddons(context, ticks);
            else bar.renderBar(context, ticks);
        } finally {
            context.getMatrices().popMatrix();
        }
    }

    @Redirect(method = "renderMainHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/bar/Bar;drawExperienceLevel(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V"), require = 1)
    private void yogurgui$renderExperienceLevel(DrawContext context, TextRenderer renderer, int level) {
        // Keep the level beside the bar instead of reserving an empty HUD row.
        boolean enabled = YogurGuiClient.CONFIG.enabled;
        int delta = enabled
                ? YogurGuiClient.CONFIG.topOffset + 23 - (context.getScaledWindowHeight() - 35) : 0;
        int textWidth = renderer.getWidth(net.minecraft.text.Text.translatable("gui.experience.level", level));
        int originalX = (context.getScaledWindowWidth() - textWidth) / 2;
        int targetX = (context.getScaledWindowWidth() - 182) / 2 + 182 + 4;
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(enabled ? targetX - originalX : 0.0F, delta);
            Bar.drawExperienceLevel(context, renderer, level);
        } finally {
            context.getMatrices().popMatrix();
        }
    }
}
