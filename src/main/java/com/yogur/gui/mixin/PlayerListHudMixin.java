package com.yogur.gui.mixin;
import com.yogur.gui.YogurGuiClient;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Objective;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerListHudMixin {
 @Shadow @Final private Minecraft minecraft;
 @Shadow private Component header;
 @Shadow private Component footer;
 @Shadow private List<PlayerInfo> getPlayerInfos() { throw new AssertionError(); }
 @Inject(method="extractRenderState",at=@At("HEAD"),require=1)
 private void yogurgui$begin(GuiGraphicsExtractor context,int width,Scoreboard scoreboard,Objective objective,CallbackInfo ci) {
  context.pose().pushMatrix();
  if (!YogurGuiClient.CONFIG.enabled) return;
  int count = getPlayerInfos().size(), columns = 1, rows = count;
  while (rows > 20) { columns++; rows = (count + columns - 1) / columns; }
  int bottom = 10 + rows * 9;
  if (header != null) bottom += minecraft.font.split(header,width - 50).size() * 9 + 1;
  if (footer != null) bottom += minecraft.font.split(footer,width - 50).size() * 9 + 1;
  context.pose().translate(0,Math.max(0,context.guiHeight() - 4 - bottom));
 }
 @Inject(method="extractRenderState",at=@At("RETURN"),require=1)
 private void yogurgui$end(GuiGraphicsExtractor context,int width,Scoreboard scoreboard,Objective objective,CallbackInfo ci) { context.pose().popMatrix(); }
}
