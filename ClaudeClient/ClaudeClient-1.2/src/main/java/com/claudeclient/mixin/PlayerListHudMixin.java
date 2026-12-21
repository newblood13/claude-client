package com.claudeclient.mixin;

import com.claudeclient.module.ModuleManager;
import com.claudeclient.module.modules.TabListModule;
import net.minecraft.client.gui.hud.PlayerListHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quand la liste Claude Client est active, on supprime celle de Minecraft (la nôtre est dessinée à part). */
@Mixin(PlayerListHud.class)
public class PlayerListHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void claudeclient$replaceTab(CallbackInfo ci) {
        TabListModule tab = ModuleManager.get(TabListModule.class);
        if (tab != null && tab.isEnabled()) ci.cancel();
    }
}
