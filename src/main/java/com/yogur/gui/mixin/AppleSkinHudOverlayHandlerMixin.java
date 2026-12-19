package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Optional AppleSkin compatibility: move its food overlays to YogurGUI's top HUD. */
@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler", remap = false)
public abstract class AppleSkinHudOverlayHandlerMixin {
    @ModifyVariable(method = "onPreRenderFood", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int yogurgui$movePreFoodOverlay(int top) {
        return yogurgui$topFoodY(top);
    }

    @ModifyVariable(method = "onRenderFood", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int yogurgui$moveFoodOverlay(int top) {
        return yogurgui$topFoodY(top);
    }

    private static int yogurgui$topFoodY(int originalTop) {
        return FabricLoader.getInstance().isModLoaded("appleskin") && YogurGuiClient.CONFIG.enabled && YogurGuiClient.CONFIG.hunger
                ? Math.max(0, YogurGuiClient.CONFIG.topOffset) + 31
                : originalTop;
    }
}
