package com.yogur.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.util.function.BooleanSupplier;

public final class ConfigScreen extends Screen {
 private final Screen parent;
 public ConfigScreen(Screen parent) { super(Component.literal("YogurGUI")); this.parent = parent; }
 @Override protected void init() {
  int x = width / 2 - 100, y = Math.max(38, height / 2 - 114);
  int step = Math.max(20, Math.min(25, (height - y - 24) / 9));
  Config c = YogurGuiClient.CONFIG;
  addToggle(x,y,"Enable HUD", () -> c.enabled, () -> c.enabled = !c.enabled);
  addToggle(x,y += step,"Hotbar", () -> c.hotbar, () -> c.hotbar = !c.hotbar);
  addToggle(x,y += step,"Health", () -> c.health, () -> c.health = !c.health);
  addToggle(x,y += step,"Hunger", () -> c.hunger, () -> c.hunger = !c.hunger);
  addToggle(x,y += step,"Armor", () -> c.armor, () -> c.armor = !c.armor);
  addToggle(x,y += step,"Status effects", () -> c.statusEffects, () -> c.statusEffects = !c.statusEffects);
  Button equipment = addToggle(x,y += step,EquipmentHud.externalHudPresent() ? "Equipment HUD (managed by Uku)" : "Built-in equipment HUD", () -> c.equipmentHud, () -> c.equipmentHud = !c.equipmentHud);
  equipment.active = !EquipmentHud.externalHudPresent();
  addRenderableWidget(Button.builder(Component.literal("Durability display: " + c.equipmentDurability), b -> {
   c.equipmentDurability = c.equipmentDurability == Config.DurabilityMode.NUMERIC ? Config.DurabilityMode.BAR : Config.DurabilityMode.NUMERIC;
   c.save(); rebuildWidgets();
  }).bounds(x,y += step,200,20).build());
  addToggle(x,y += step,"Low durability warning", () -> c.equipmentWarning, () -> c.equipmentWarning = !c.equipmentWarning);
  addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x,y += step,200,20).build());
 }
 private Button addToggle(int x, int y, String name, BooleanSupplier value, Runnable toggle) {
  return addRenderableWidget(Button.builder(Component.literal(name + ": " + (value.getAsBoolean() ? "ON" : "OFF")), b -> {
   toggle.run(); YogurGuiClient.CONFIG.save(); rebuildWidgets();
  }).bounds(x,y,200,20).build());
 }
 @Override public void onClose() { minecraft.gui.setScreen(parent); }
 @Override public void extractRenderState(GuiGraphicsExtractor context,int mouseX,int mouseY,float delta) {
  extractBackground(context,mouseX,mouseY,delta);
  context.centeredText(font,title,width / 2,25,0xFFFFFFFF);
  super.extractRenderState(context,mouseX,mouseY,delta);
 }
}
