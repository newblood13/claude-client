package com.claudeclient.mixin;

import com.claudeclient.module.ModuleManager;
import com.claudeclient.module.modules.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void claudeclient$zoom(Camera camera, float tickDelta, boolean changingFov,
                                   CallbackInfoReturnable<Double> cir) {
        // changingFov = true pour le rendu du monde (false pour la main du joueur)
        if (!changingFov) return;
        ZoomModule zoom = ModuleManager.get(ZoomModule.class);
        if (zoom != null) {
            cir.setReturnValue(zoom.apply(cir.getReturnValue()));
        }
    }
}
