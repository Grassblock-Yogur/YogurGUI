package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow private Text header;
    @Shadow private Text footer;
    @Shadow private List<PlayerListEntry> collectPlayerEntries() { throw new AssertionError(); }

    @Inject(method = "render", at = @At("HEAD"), require = 1)
    private void yogurgui$beginBottomList(DrawContext context, int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
        context.getMatrices().pushMatrix();
        if (!YogurGuiClient.CONFIG.enabled) return;

        // Match vanilla's column splitting and wrapped header/footer heights.
        int count = collectPlayerEntries().size();
        int columns = 1;
        int rows = count;
        while (rows > 20) {
            columns++;
            rows = (count + columns - 1) / columns;
        }
        int vanillaBottom = 10 + rows * 9;
        if (header != null) {
            vanillaBottom += client.textRenderer.wrapLines(header, width - 50).size() * 9 + 1;
        }
        if (footer != null) {
            vanillaBottom += client.textRenderer.wrapLines(footer, width - 50).size() * 9 + 1;
        }
        // Keep four pixels below the whole list. Oversized lists stay at vanilla Y
        // rather than moving their header above the screen.
        int delta = Math.max(0, context.getScaledWindowHeight() - 4 - vanillaBottom);
        context.getMatrices().translate(0.0F, delta);
    }

    @Inject(method = "render", at = @At("RETURN"), require = 1)
    private void yogurgui$endBottomList(DrawContext context, int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
        context.getMatrices().popMatrix();
    }
}
