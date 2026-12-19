package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(net.minecraft.client.gui.hud.InGameHud.class)
public abstract class BossBarHudMixin {
    @Redirect(
            method = "renderBossBarHud",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/BossBarHud;render(Lnet/minecraft/client/gui/DrawContext;)V"
            ),
            require = 1
    )
    private void yogurgui$renderBossBarAtBottom(BossBarHud bossBarHud, DrawContext context) {
        if (!YogurGuiClient.CONFIG.enabled) {
            bossBarHud.render(context);
            return;
        }

        int originalTop = 12;
        int targetTop = context.getScaledWindowHeight() - 60;
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate(0.0F, targetTop - originalTop);
            bossBarHud.render(context);
        } finally {
            context.getMatrices().popMatrix();
        }
    }
}
