package com.claudeclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Module HUD qui affiche une simple ligne de texte. */
public abstract class TextModule extends Module {
    protected TextModule(String name, String description, int x, int y) {
        super(name, description, true, true, x, y);
    }

    protected abstract String getText(MinecraftClient mc);

    @Override
    public int getWidth(MinecraftClient mc) {
        return mc.textRenderer.getWidth(getText(mc)) + 10;
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return 14;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));
        ctx.drawTextWithShadow(mc.textRenderer, getText(mc), getX() + 6, getY() + 3, HudStyle.TEXT);
    }
}
