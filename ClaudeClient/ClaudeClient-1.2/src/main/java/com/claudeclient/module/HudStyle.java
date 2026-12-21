package com.claudeclient.module;

import net.minecraft.client.gui.DrawContext;

public final class HudStyle {
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFAAAAAA;

    public static final String[] COLOR_NAMES = {"Blanc", "Orange", "Vert", "Cyan", "Rouge", "Jaune", "Rose"};
    public static final int[] COLOR_VALUES = {0xFFFFFFFF, 0xFFF0A27F, 0xFF7ED08A, 0xFF6FD3E8, 0xFFEF6B5F, 0xFFF5D76E, 0xFFF29CC8};

    private HudStyle() {}

    /** Couleur du thème choisie dans « Options Claude ». */
    public static int accent() {
        return ClientOptions.get().accentColor();
    }

    /** Version semi-transparente de la couleur du thème. */
    public static int accentSoft() {
        return (accent() & 0x00FFFFFF) | 0xA0000000;
    }

    /** Version plus claire de la couleur du thème (survol). */
    public static int accentLight() {
        int c = accent();
        int r = Math.min(255, ((c >> 16) & 0xFF) + 40);
        int g = Math.min(255, ((c >> 8) & 0xFF) + 40);
        int b = Math.min(255, (c & 0xFF) + 40);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Fond sombre des modules, avec l'opacité choisie dans les options. */
    public static int bg() {
        int alpha = (int) Math.round(ClientOptions.get().hudOpacity.get() * 2.55);
        return (Math.max(0, Math.min(255, alpha)) << 24);
    }

    /** Fond sombre avec une fine barre d'accent à gauche. */
    public static void box(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, bg());
        ctx.fill(x, y, x + 2, y + h, accent());
    }

    /** Rectangle aux coins légèrement arrondis. */
    public static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 1, y, x + w - 1, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
}
