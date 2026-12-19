package com.yogur.gui.mixin;

import com.yogur.gui.YogurGuiClient;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler", remap = false)
abstract class AppleSkinHudOverlayHandlerMixin {
    @ModifyVariable(method = {
        "onPreRenderFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V",
        "onRenderFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"
    }, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int yogurgui$foodOverlayY(int top) {
        var config = YogurGuiClient.CONFIG;
        return FabricLoader.getInstance().isModLoaded("appleskin") && config.enabled && config.hunger ? Math.max(0, config.topOffset) + 31 : top;
    }
}
