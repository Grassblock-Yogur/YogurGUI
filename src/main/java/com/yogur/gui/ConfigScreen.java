package com.yogur.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ConfigScreen extends Screen {
    private final Screen parent;
    public ConfigScreen(Screen parent) { super(Text.literal("YogurGUI")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 100, y = Math.max(38, height / 2 - 114);
        int step = Math.max(20, Math.min(25, (height - y - 24) / 9));
        addDrawableChild(ButtonWidget.builder(label("enabled", YogurGuiClient.CONFIG.enabled), b -> toggle("enabled")).dimensions(x, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("hotbar", YogurGuiClient.CONFIG.hotbar), b -> toggle("hotbar")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("health", YogurGuiClient.CONFIG.health), b -> toggle("health")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("hunger", YogurGuiClient.CONFIG.hunger), b -> toggle("hunger")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("armor", YogurGuiClient.CONFIG.armor), b -> toggle("armor")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("status effects", YogurGuiClient.CONFIG.statusEffects), b -> toggle("statusEffects")).dimensions(x, y += step, 200, 20).build());
        int equipmentY = y += step;
        var equipment = ButtonWidget.builder(label(EquipmentHud.externalHudPresent() ? "装备栏（uku 已接管）" : "内置装备栏", YogurGuiClient.CONFIG.equipmentHud), b -> toggle("equipmentHud")).dimensions(x, equipmentY, 200, 20).build();
        equipment.active = !EquipmentHud.externalHudPresent();
        addDrawableChild(equipment);
        addDrawableChild(ButtonWidget.builder(Text.literal("耐久显示: " + YogurGuiClient.CONFIG.equipmentDurability), b -> {
            var c = YogurGuiClient.CONFIG;
            c.equipmentDurability = c.equipmentDurability == Config.DurabilityMode.NUMERIC ? Config.DurabilityMode.BAR : Config.DurabilityMode.NUMERIC;
            c.save(); refreshScreen();
        }).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("低耐久提醒", YogurGuiClient.CONFIG.equipmentWarning), b -> toggle("equipmentWarning")).dimensions(x, y += step, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> returnToParent()).dimensions(x, y += step, 200, 20).build());
    }
    private Text label(String key, boolean value) { return Text.literal(key + ": " + (value ? "ON" : "OFF")); }
    private void toggle(String key) { var c = YogurGuiClient.CONFIG; switch (key) { case "enabled" -> c.enabled = !c.enabled; case "hotbar" -> c.hotbar = !c.hotbar; case "health" -> c.health = !c.health; case "hunger" -> c.hunger = !c.hunger; case "armor" -> c.armor = !c.armor; case "statusEffects" -> c.statusEffects = !c.statusEffects; case "equipmentHud" -> c.equipmentHud = !c.equipmentHud; case "equipmentWarning" -> c.equipmentWarning = !c.equipmentWarning; } c.save(); refreshScreen(); }
    private void refreshScreen() { clearChildren(); init(); }
    private void returnToParent() { client.setScreen(parent); }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) { renderBackground(context, mouseX, mouseY, delta); context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFFFFF); super.render(context, mouseX, mouseY, delta); }
}
