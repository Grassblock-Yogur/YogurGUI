package com.yogur.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ConfigScreen extends Screen {
    private final Screen parent;
    public ConfigScreen(Screen parent) { super(Text.literal("YogurGUI")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 100, y = Math.max(38, height / 2 - 90);
        int step = Math.max(20, Math.min(25, (height - y - 24) / 7));
        addDrawableChild(ButtonWidget.builder(label("Enable HUD", YogurGuiClient.CONFIG.enabled), b -> toggle("Enable HUD")).dimensions(x, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Hotbar", YogurGuiClient.CONFIG.hotbar), b -> toggle("Hotbar")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Health", YogurGuiClient.CONFIG.health), b -> toggle("Health")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Hunger", YogurGuiClient.CONFIG.hunger), b -> toggle("Hunger")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Armor", YogurGuiClient.CONFIG.armor), b -> toggle("Armor")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Status effects", YogurGuiClient.CONFIG.statusEffects), b -> toggle("statusEffects")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> returnToParent()).dimensions(x, y += step, 200, 20).build());
    }
    private Text label(String key, boolean value) { return Text.literal(key + ": " + (value ? "ON" : "OFF")); }
    private void toggle(String key) { var c = YogurGuiClient.CONFIG; switch (key) { case "Enable HUD" -> c.enabled = !c.enabled; case "Hotbar" -> c.hotbar = !c.hotbar; case "Health" -> c.health = !c.health; case "Hunger" -> c.hunger = !c.hunger; case "Armor" -> c.armor = !c.armor; case "statusEffects" -> c.statusEffects = !c.statusEffects; } c.save(); refreshScreen(); }
    private void refreshScreen() { clearChildren(); init(); }
    private void returnToParent() { client.setScreen(parent); }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) { renderBackground(context, mouseX, mouseY, delta); context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFFFFF); super.render(context, mouseX, mouseY, delta); }
}

