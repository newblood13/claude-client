package com.claudeclient.mixin;

import com.claudeclient.module.ModuleManager;
import com.claudeclient.module.modules.CrosshairModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quand le viseur Claude Client est actif, on supprime celui de Minecraft. */
@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void claudeclient$replaceCrosshair(CallbackInfo ci) {
        CrosshairModule crosshair = ModuleManager.get(CrosshairModule.class);
        if (crosshair != null && crosshair.isEnabled() && !MinecraftClient.getInstance().options.debugEnabled) {
            ci.cancel();
        }
    }
}
