package com.claudeclient.mixin;

import com.claudeclient.ClaudeClient;
import com.claudeclient.module.ClientOptions;
import com.claudeclient.module.HudStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void claudeclient$brand(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClientOptions options = ClientOptions.get();
        if (!options.titleBranding.get()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        // Bandeau d'accent en haut et en bas de l'écran
        ctx.fill(0, 0, w, 2, HudStyle.accent());
        ctx.fill(0, h - 2, w, h, HudStyle.accent());

        ctx.getMatrices().push();
        ctx.getMatrices().translate(8, 8, 0);
        ctx.getMatrices().scale(1.6f, 1.6f, 1f);
        ctx.drawTextWithShadow(mc.textRenderer, "CLAUDE CLIENT", 0, 0, HudStyle.accent());
        ctx.getMatrices().pop();

        ctx.drawTextWithShadow(mc.textRenderer, "v" + ClaudeClient.VERSION + "  -  Minecraft " + ClaudeClient.MC_VERSION,
                8, 26, HudStyle.TEXT_DIM);
        if (options.titleHint.get()) {
            ctx.drawTextWithShadow(mc.textRenderer, "Shift droit : ouvrir le menu", 8, 38, HudStyle.TEXT_DIM);
        }
    }
}
