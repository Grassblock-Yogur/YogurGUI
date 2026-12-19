package com.yogur.gui.mixin;

import com.yogur.gui.EquipmentHud;
import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class InGameHudMixin {
 @Shadow protected abstract void extractItemHotbar(GuiGraphicsExtractor context, DeltaTracker ticks);
 @Unique private static int yogurgui$statusBottom;
 @Unique private static int yogurgui$top() { return Math.max(0,YogurGuiClient.CONFIG.topOffset); }
 @Inject(method="extractHotbarAndDecorations",at=@At("HEAD"),require=1)
 private void yogurgui$begin(GuiGraphicsExtractor context,DeltaTracker ticks,CallbackInfo ci) { yogurgui$statusBottom = yogurgui$top() + 29; }
 @Redirect(method="extractHotbarAndDecorations",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/Hud;extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"),require=1)
 private void yogurgui$hotbar(Hud hud,GuiGraphicsExtractor context,DeltaTracker ticks) {
  int delta = YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.hotbar ? yogurgui$top() - (context.guiHeight() - 22) : 0;
  context.pose().pushMatrix();
  try { context.pose().translate(0,delta); ((InGameHudMixin)(Object)hud).extractItemHotbar(context,ticks); }
  finally { context.pose().popMatrix(); }
  EquipmentHud.render(context);
 }
 @Unique private static int yogurgui$mirror(int y) {
  int baseline = Minecraft.getInstance().getWindow().getGuiScaledHeight() - 39;
  int result = yogurgui$top() + 31 + baseline - y;
  yogurgui$statusBottom = Math.max(yogurgui$statusBottom,result + 9);
  return result;
 }
 @ModifyArg(method="extractHeart",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),index=3,require=1)
 private int yogurgui$heart(int y) { return YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.health ? yogurgui$mirror(y) : y; }
 @ModifyArg(method="extractFood",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),index=3,require=1)
 private int yogurgui$food(int y) { return YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.hunger ? yogurgui$mirror(y) : y; }
 @ModifyArg(method={"extractAirBubbles","extractVehicleHealth"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),index=3,require=1)
 private int yogurgui$status(int y) { return YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.health ? yogurgui$mirror(y) : y; }
 @ModifyArg(method="extractArmor",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),index=3,require=1)
 private static int yogurgui$armor(int y) { return YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.armor ? yogurgui$mirror(y) : y; }
 @ModifyArg(method="extractSelectedItemName",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"),index=3,require=1)
 private int yogurgui$itemName(int y) { return YogurGuiClient.CONFIG.enabled ? yogurgui$statusBottom + 4 : y; }
 // Vanilla has already translated to (width/2,height-68): offset in that space,
 // preserving the original centered X, fading and animated color.
 @Redirect(method="extractOverlayMessage",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"),require=1)
 private void yogurgui$action(GuiGraphicsExtractor context,Font font,Component text,int x,int y,int width,int color) {
  int delta = YogurGuiClient.CONFIG.enabled ? yogurgui$statusBottom + 18 - (context.guiHeight() - 68 + y) : 0;
  context.pose().pushMatrix();
  try { context.pose().translate(0,delta); context.textWithBackdrop(font,text,x,y,width,color); }
  finally { context.pose().popMatrix(); }
 }
 @Redirect(method="extractHotbarAndDecorations",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"),require=1)
 private void yogurgui$barBackground(ContextualBar bar,GuiGraphicsExtractor context,DeltaTracker ticks) { yogurgui$bar(bar,context,ticks,true); }
 @Redirect(method="extractHotbarAndDecorations",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"),require=1)
 private void yogurgui$barForeground(ContextualBar bar,GuiGraphicsExtractor context,DeltaTracker ticks) { yogurgui$bar(bar,context,ticks,false); }
 @Unique private static void yogurgui$bar(ContextualBar bar,GuiGraphicsExtractor context,DeltaTracker ticks,boolean background) {
  int delta = YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.hotbar ? yogurgui$top() + 24 - (context.guiHeight() - 29) : 0;
  context.pose().pushMatrix();
  try { context.pose().translate(0,delta); if (background) bar.extractBackground(context,ticks); else bar.extractRenderState(context,ticks); }
  finally { context.pose().popMatrix(); }
 }
 @Redirect(method="extractHotbarAndDecorations",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"),require=1)
 private void yogurgui$level(GuiGraphicsExtractor context,Font font,int level) {
  boolean enabled = YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.hotbar;
  int width = font.width(Component.translatable("gui.experience.level",level));
  int dx = enabled ? (context.guiWidth() - 182) / 2 + 186 - (context.guiWidth() - width) / 2 : 0;
  int dy = enabled ? yogurgui$top() + 23 - (context.guiHeight() - 35) : 0;
  context.pose().pushMatrix();
  try { context.pose().translate(dx,dy); ContextualBar.extractExperienceLevel(context,font,level); }
  finally { context.pose().popMatrix(); }
 }
}
