package com.yogur.gui.mixin;
import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BossHealthOverlay.class)
public abstract class BossBarHudMixin {
 // Vanilla starts at y=12. The 5-pixel bar leaves 4 pixels below it;
 // later rows grow upward and each name stays 9 pixels above its bar.
 @ModifyArg(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/BossHealthOverlay;extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V"),index=2,require=1)
 private int yogurgui$barY(int y) { return YogurGuiClient.CONFIG.enabled ? Minecraft.getInstance().getWindow().getGuiScaledHeight() - 4 - 5 - (y - 12) : y; }
 @ModifyArg(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"),index=3,require=1)
 private int yogurgui$nameY(int y) { return YogurGuiClient.CONFIG.enabled ? Minecraft.getInstance().getWindow().getGuiScaledHeight() - 4 - 5 - (y - 3) - 9 : y; }
}
