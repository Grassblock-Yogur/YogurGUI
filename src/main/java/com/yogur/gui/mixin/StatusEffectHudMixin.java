package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mixin(InGameHud.class)
public abstract class StatusEffectHudMixin {
    @Shadow @Final private static Identifier HOTBAR_OFFHAND_RIGHT_TEXTURE;
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true, require = 1)
    private void yogurgui$renderEffectSlots(DrawContext context, RenderTickCounter ticks, CallbackInfo ci) {
        if (!YogurGuiClient.CONFIG.enabled || !YogurGuiClient.CONFIG.statusEffects) return;
        ci.cancel();
        if (client.player == null || client.player.isSpectator()) return;

        List<StatusEffectInstance> effects = new ArrayList<>(client.player.getStatusEffects());
        Collections.sort(effects, Collections.reverseOrder());
        int screenWidth = context.getScaledWindowWidth();
        int slotWidth = 29;
        int slotHeight = 24;
        int slotStep = 29;
        int startX = screenWidth - slotWidth - 4;
        int startY = 4;
        // Keep the first effect in the top-right corner; additional effects extend left, then wrap down.
        int columns = Math.max(1, Math.min(8, (startX - 4) / slotStep + 1));
        int index = 0;
        for (StatusEffectInstance effect : effects) {
            if (!effect.shouldShowIcon()) continue;
            int x = startX - (index % columns) * slotStep;
            int y = startY + (index / columns) * slotHeight;
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_TEXTURE,
                    x, y, slotWidth, slotHeight);
            Identifier effectId = Registries.STATUS_EFFECT.getId(effect.getEffectType().value());
            if (effectId != null) {
                Identifier icon = effectId.withPrefixedPath("mob_effect/");
                float alpha = 1.0F;
                if (!effect.isAmbient() && !effect.isInfinite() && effect.getDuration() <= 200) {
                    int duration = effect.getDuration();
                    alpha = Math.min(1.0F, duration / 10.0F / 5.0F * 0.5F)
                            + (float) Math.cos(duration * Math.PI / 5.0F)
                            * Math.min(0.25F, (200 - duration) / 10.0F / 5.0F * 0.25F);
                }
                // Right offhand frame occupies (7, 1)..(29, 23); center inside its 22x22 slot.
                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, icon, x + 10, y + 4,
                        16, 16, Math.max(0.0F, Math.min(1.0F, alpha)));
            }
            index++;
        }
    }
}
