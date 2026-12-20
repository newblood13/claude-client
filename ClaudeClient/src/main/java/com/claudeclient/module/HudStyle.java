package com.claudeclient.module;

import net.minecraft.client.gui.DrawContext;

public final class HudStyle {
    public static final int BG = 0x90000000;
    public static final int ACCENT = 0xFFD97757;
    public static final int ACCENT_SOFT = 0xA0D97757;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFAAAAAA;

    private HudStyle() {}

    /** Fond sombre avec une fine barre d'accent à gauche. */
    public static void box(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + 2, y + h, ACCENT);
    }
}
