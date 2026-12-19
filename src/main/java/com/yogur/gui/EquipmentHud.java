package com.yogur.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.List;

/** Simplified armor HUD adapted from BerdinskiyBear/uku's MIT-licensed Armor HUD. */
public final class EquipmentHud {
 private static final EquipmentSlot[] SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
 private static final Identifier FRAME = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
 private EquipmentHud() {}
 public static boolean externalHudPresent() { return FabricLoader.getInstance().isModLoaded("ukus-armor-hud"); }
 public static void render(GuiGraphicsExtractor context) {
  Config config = YogurGuiClient.CONFIG;
  Minecraft client = Minecraft.getInstance();
  if (!config.enabled || !config.equipmentHud || externalHudPresent() || !(client.getCameraEntity() instanceof Player player) || player.isSpectator()) return;
  List<ItemStack> items = new ArrayList<>();
  for (EquipmentSlot slot : SLOTS) { ItemStack item = player.getItemBySlot(slot); if (!item.isEmpty()) items.add(item); }
  if (items.isEmpty()) return;
  boolean right = player.getMainArm() == HumanoidArm.RIGHT;
  int width = items.size() * 22;
  int x = context.guiWidth() / 2 + (right ? 98 : -98 - width);
  int y = Math.max(0, config.topOffset);
  if (x < 4 || x + width > context.guiWidth() - 4) { x = Math.max(4,(context.guiWidth() - width) / 2); y += 76; }
  boolean numeric = config.equipmentDurability == Config.DurabilityMode.NUMERIC;
  for (int i = 0; i < items.size(); i++) {
   ItemStack item = items.get(i); int slotX = x + i * 22;
   context.blitSprite(RenderPipelines.GUI_TEXTURED,FRAME,29,24,0,1,slotX,y,22,22);
   context.item(item,slotX + 3,y + 3);
   if (!item.isDamageableItem()) continue;
   int remaining = Math.max(0,item.getMaxDamage() - item.getDamageValue());
   if (!numeric) {
    int barX = slotX + 4, barY = y + 19, barWidth = Math.clamp(item.getBarWidth(),0,13);
    context.fill(barX,barY,barX + 13,barY + 2,0xFF000000);
    if (barWidth > 0) context.fill(barX,barY,barX + barWidth,barY + 1,0xFF000000 | item.getBarColor());
   } else {
    String value = Integer.toString(remaining);
    float scale = Math.min(1.0F,20.0F / Math.max(1,client.font.width(value)));
    context.pose().pushMatrix();
    try {
     context.pose().translate(slotX + 11.0F,y + 24.0F); context.pose().scale(scale,scale);
     context.text(client.font,value,-client.font.width(value) / 2,0,0xFF000000 | item.getBarColor());
    } finally { context.pose().popMatrix(); }
   }
   boolean low = remaining <= Math.max(0,config.equipmentWarningValue) || (double)remaining / item.getMaxDamage() <= Math.clamp(config.equipmentWarningFraction,0.0,1.0);
   if (config.equipmentWarning && low) context.text(client.font,"!",slotX + 11 - client.font.width("!") / 2,y + (numeric ? 35 : 24),0xFFFF5555);
  }
 }
}
