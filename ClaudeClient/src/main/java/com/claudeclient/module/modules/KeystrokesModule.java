package com.claudeclient.module.modules;

import com.claudeclient.module.ClickTracker;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

public class KeystrokesModule extends Module {
    private static final int KEY = 22;
    private static final int GAP = 2;

    public KeystrokesModule() {
        super("Keystrokes", "Affiche WASD, espace et les boutons de souris", true, true, 4, 72);
    }

    @Override
    public int getWidth(MinecraftClient mc) {
        return KEY * 3 + GAP * 2;
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return KEY * 3 + GAP * 2;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        GameOptions o = mc.options;
        int x = getX();
        int y = getY();
        int step = KEY + GAP;

        key(ctx, mc, "W", o.forwardKey.isPressed(), x + step, y, KEY, KEY, null);
        key(ctx, mc, "A", o.leftKey.isPressed(), x, y + step, KEY, KEY, null);
        key(ctx, mc, "S", o.backKey.isPressed(), x + step, y + step, KEY, KEY, null);
        key(ctx, mc, "D", o.rightKey.isPressed(), x + step * 2, y + step, KEY, KEY, null);

        int halfW = (KEY * 3 + GAP * 2 - GAP) / 2;
        int rowY = y + step * 2;
        key(ctx, mc, "LMB", ClickTracker.isLeftDown(), x, rowY, halfW, KEY, ClickTracker.left() + " CPS");
        key(ctx, mc, "RMB", ClickTracker.isRightDown(), x + halfW + GAP, rowY, halfW, KEY, ClickTracker.right() + " CPS");
    }

    private void key(DrawContext ctx, MinecraftClient mc, String label, boolean pressed,
                     int x, int y, int w, int h, String sub) {
        ctx.fill(x, y, x + w, y + h, pressed ? HudStyle.ACCENT_SOFT : HudStyle.BG);
        int color = pressed ? 0xFF000000 : HudStyle.TEXT;
        if (sub == null) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + (h - 8) / 2, color);
        } else {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 3, color);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, sub, x + w / 2, y + 12, pressed ? 0xFF222222 : HudStyle.TEXT_DIM);
        }
    }
}
