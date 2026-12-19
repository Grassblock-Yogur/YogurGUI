package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.Collections;

@Mixin(Hud.class)
public abstract class StatusEffectHudMixin {
 @Unique private static final Identifier YOGURGUI_FRAME = Identifier.withDefaultNamespace("hud/hotbar_offhand_right");
 @Inject(method="extractEffects",at=@At("HEAD"),cancellable=true,require=1)
 private void yogurgui$effects(GuiGraphicsExtractor context,DeltaTracker ticks,CallbackInfo ci) {
  if (!YogurGuiClient.CONFIG.enabled || !YogurGuiClient.CONFIG.statusEffects) return;
  ci.cancel();
  Minecraft client = Minecraft.getInstance();
  if (client.player == null || client.player.isSpectator()) return;
  if (client.gui.screen() != null && client.gui.screen().showsActiveEffects()) return;
  var effects = new ArrayList<>(client.player.getActiveEffects());
  Collections.sort(effects,Collections.reverseOrder());
  int startX = context.guiWidth() - 33;
  int columns = Math.max(1,Math.min(8,(startX - 4) / 29 + 1));
  int index = 0;
  for (MobEffectInstance effect : effects) {
   if (!effect.showIcon()) continue;
   int x = startX - (index % columns) * 29, y = 4 + (index / columns) * 24;
   context.blitSprite(RenderPipelines.GUI_TEXTURED,YOGURGUI_FRAME,x,y,29,24);
   float alpha = 1;
   if (!effect.isAmbient() && effect.endsWithin(200)) {
    int duration = effect.getDuration();
    alpha = Math.clamp(duration / 50.0F * 0.5F,0.0F,0.5F)
      + (float)Math.cos(duration * Math.PI / 5.0F) * Math.clamp((10 - duration / 20) / 10.0F * 0.25F,0.0F,0.25F);
   }
   // Actual visible right-hand slot is [7,29)x[1,23); center 16x16 at (+10,+4).
   int tint = ((int)(Math.clamp(alpha,0.0F,1.0F) * 255) << 24) | 0xFFFFFF;
   context.blitSprite(RenderPipelines.GUI_TEXTURED,Hud.getMobEffectSprite(effect.getEffect()),x + 10,y + 4,16,16,tint);
   index++;
  }
 }
}
