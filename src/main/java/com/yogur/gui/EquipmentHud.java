package com.yogur.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

/** Simplified armor HUD adapted from BerdinskiyBear/uku's MIT-licensed Armor HUD. */
public final class EquipmentHud {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Identifier FRAME = Identifier.ofVanilla("hud/hotbar_offhand_left");
    private EquipmentHud() {}

    public static boolean externalHudPresent() {
        return FabricLoader.getInstance().isModLoaded("ukus-armor-hud");
    }

    // Called after the hotbar's translated matrix has been restored: all coordinates are screen-space.
    public static void render(DrawContext context) {
        Config config = YogurGuiClient.CONFIG;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!config.enabled || !config.equipmentHud || externalHudPresent()
                || !(client.getCameraEntity() instanceof PlayerEntity player) || player.isSpectator()) return;
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack item = player.getEquippedStack(slot);
            if (!item.isEmpty()) items.add(item);
        }
        if (items.isEmpty()) return;
        boolean right = player.getMainArm() == Arm.RIGHT;
        int width = items.size() * 22;
        int x = context.getScaledWindowWidth() / 2 + (right ? 98 : -98 - width);
        int y = config.topOffset;
        // On narrow windows continue below the main HUD, rather than clipping an equipment row.
        if (x < 4 || x + width > context.getScaledWindowWidth() - 4) {
            x = Math.max(4, (context.getScaledWindowWidth() - width) / 2);
            y += 76;
        }
        boolean numeric = config.equipmentDurability == Config.DurabilityMode.NUMERIC;
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            int slotX = x + i * 22;
            // The actual 22x22 rounded slot inside the 29x24 offhand sprite; no hotbar seams.
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, FRAME,
                    29, 24, 0, 1, slotX, y, 22, 22);
            context.drawItem(item, slotX + 3, y + 3);
            if (!item.isDamageable()) continue;
            int remaining = Math.max(0, item.getMaxDamage() - item.getDamage());
            if (!numeric) {
                // Draw explicitly outside the item render area, so the item cannot cover the bar.
                int barX = slotX + 4;
                int barY = y + 19;
                int barWidth = Math.clamp(item.getItemBarStep(), 0, 13);
                context.fill(barX, barY, barX + 13, barY + 2, 0xFF000000);
                if (barWidth > 0) {
                    context.fill(barX, barY, barX + barWidth, barY + 1,
                            0xFF000000 | item.getItemBarColor());
                }
            }
            if (numeric) {
                String value = Integer.toString(remaining);
                // Fit even large modded durability values inside the allocated slot width.
                float scale = Math.min(1.0F, 20.0F / Math.max(1, client.textRenderer.getWidth(value)));
                context.getMatrices().pushMatrix();
                try {
                    context.getMatrices().translate(slotX + 11.0F, y + 24.0F);
                    context.getMatrices().scale(scale, scale);
                    context.drawTextWithShadow(client.textRenderer, value,
                            -client.textRenderer.getWidth(value) / 2, 0, 0xFF000000 | item.getItemBarColor());
                } finally { context.getMatrices().popMatrix(); }
            }
            boolean low = remaining <= Math.max(0, config.equipmentWarningValue)
                    || (double) remaining / item.getMaxDamage() <= Math.clamp(config.equipmentWarningFraction, 0.0, 1.0);
            if (config.equipmentWarning && low) {
                int warnY = y + (numeric ? 35 : 24);
                context.drawTextWithShadow(client.textRenderer, "!", slotX + 11 - client.textRenderer.getWidth("!") / 2,
                        warnY, 0xFFFF5555);
            }
        }
    }
}
