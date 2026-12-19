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
  int x = width / 2 - 100, y = Math.max(38, height / 2 - 112);
  int step = Math.max(20, Math.min(25, (height - y - 24) / 9));
  Config c = YogurGuiClient.CONFIG;
  addToggle(x,y,"Enable HUD", () -> c.enabled, () -> c.enabled = !c.enabled);
  addToggle(x,y += step,"Hotbar", () -> c.hotbar, () -> c.hotbar = !c.hotbar);
  addToggle(x,y += step,"Health", () -> c.health, () -> c.health = !c.health);
  addToggle(x,y += step,"Hunger", () -> c.hunger, () -> c.hunger = !c.hunger);
  addToggle(x,y += step,"Armor", () -> c.armor, () -> c.armor = !c.armor);
  addToggle(x,y += step,"Status effects", () -> c.statusEffects, () -> c.statusEffects = !c.statusEffects);
  addTotemSizeControl(x,y += step,"Held Totem Size","heldTotemScale");
  addTotemSizeControl(x,y += step,"Totem Pop Size","totemActivationScale");
  addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x,y += step,200,20).build());
 }
 private void addTotemSizeControl(int x, int y, String label, String key) {
  int value = key.equals("heldTotemScale") ? YogurGuiClient.CONFIG.heldTotemScale : YogurGuiClient.CONFIG.totemActivationScale;
  addRenderableWidget(Button.builder(Component.literal("-"), b -> changeTotemSize(key, -10)).bounds(x,y,28,20).build());
  addRenderableWidget(Button.builder(Component.literal(label + ": " + value + "%"), b -> {}).bounds(x + 30,y,140,20).build());
  addRenderableWidget(Button.builder(Component.literal("+"), b -> changeTotemSize(key, 10)).bounds(x + 172,y,28,20).build());
 }
 private void changeTotemSize(String key, int delta) {
  Config c = YogurGuiClient.CONFIG;
  if (key.equals("heldTotemScale")) c.heldTotemScale = Math.max(25, Math.min(200, c.heldTotemScale + delta));
  else c.totemActivationScale = Math.max(25, Math.min(200, c.totemActivationScale + delta));
  c.save(); rebuildWidgets();
 }
 private Button addToggle(int x, int y, String name, BooleanSupplier value, Runnable toggle) {
  return addRenderableWidget(Button.builder(Component.literal(name + ": " + (value.getAsBoolean() ? "ON" : "OFF")), b -> {
   toggle.run(); YogurGuiClient.CONFIG.save(); rebuildWidgets();
  }).bounds(x,y,200,20).build());
 }
 @Override public void onClose() { minecraft.gui.setScreen(parent); }
 @Override public void extractRenderState(GuiGraphicsExtractor context) {
  extractBackground(context);
  context.centeredText(font,title,width / 2,25,0xFFFFFFFF);
  super.extractRenderState(context);
 }
}

