package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import com.claudeclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.HitResult;

/** Viseur personnalisé : remplace le viseur de Minecraft. */
public class CrosshairModule extends Module {
    private static final String[] STYLES = {"Croix", "Point", "Carré", "Cercle", "Croix et point"};

    private final ChoiceSetting style = addChoice("Style", STYLES, 0);
    private final NumberSetting size = addNumber("Taille", 5, 2, 15, 1);
    private final NumberSetting thickness = addNumber("Épaisseur", 1, 1, 4, 1);
    private final NumberSetting gap = addNumber("Espace au centre", 2, 0, 10, 1);
    private final ChoiceSetting color = addChoice("Couleur", HudStyle.COLOR_NAMES, 0);
    private final BoolSetting outline = addBool("Contour noir", true);
    private final BoolSetting enemy = addBool("Rouge quand tu vises une entité", true);

    public CrosshairModule() {
        super("Viseur", "Viseur personnalisé (style, taille, couleur)", Category.VISUAL, false, false, 0, 0);
    }

    @Override
    public void renderAlways(DrawContext ctx, MinecraftClient mc) {
        if (mc.options.debugEnabled || mc.currentScreen != null) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;

        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int c = HudStyle.COLOR_VALUES[color.getIndex()];
        if (enemy.get() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            c = 0xFFFF4040;
        }

        int t = thickness.getInt();
        int half = t / 2;
        int s = size.getInt();
        int g = gap.getInt();

        switch (style.getIndex()) {
            case 0 -> cross(ctx, cx, cy, s, t, half, g, c);
            case 1 -> dot(ctx, cx, cy, s, t, half, c);
            case 2 -> square(ctx, cx, cy, s, t, c);
            case 3 -> circle(ctx, cx, cy, s, t, half, c);
            default -> {
                cross(ctx, cx, cy, s, t, half, g + 2, c);
                dot(ctx, cx, cy, 2, t, half, c);
            }
        }
    }

    private void rect(DrawContext ctx, int x, int y, int w, int h, int c) {
        if (outline.get()) ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        ctx.fill(x, y, x + w, y + h, c);
    }

    private void cross(DrawContext ctx, int cx, int cy, int s, int t, int half, int g, int c) {
        rect(ctx, cx - half - g - s, cy - half, s, t, c);        // gauche
        rect(ctx, cx - half + t + g, cy - half, s, t, c);        // droite
        rect(ctx, cx - half, cy - half - g - s, t, s, c);        // haut
        rect(ctx, cx - half, cy - half + t + g, t, s, c);        // bas
    }

    private void dot(DrawContext ctx, int cx, int cy, int s, int t, int half, int c) {
        int d = Math.max(t, s / 3);
        rect(ctx, cx - d / 2, cy - d / 2, d, d, c);
    }

    private void square(DrawContext ctx, int cx, int cy, int s, int t, int c) {
        rect(ctx, cx - s, cy - s, 2 * s + t, t, c);              // haut
        rect(ctx, cx - s, cy + s, 2 * s + t, t, c);              // bas
        rect(ctx, cx - s, cy - s + t, t, 2 * s - t, c);          // gauche
        rect(ctx, cx + s, cy - s + t, t, 2 * s - t, c);          // droite
    }

    private void circle(DrawContext ctx, int cx, int cy, int s, int t, int half, int c) {
        int steps = Math.max(16, s * 8);
        for (int i = 0; i < steps; i++) {
            double a = 2.0 * Math.PI * i / steps;
            int px = cx + (int) Math.round(Math.cos(a) * s) - half;
            int py = cy + (int) Math.round(Math.sin(a) * s) - half;
            ctx.fill(px, py, px + t, py + t, c);
        }
    }
}
