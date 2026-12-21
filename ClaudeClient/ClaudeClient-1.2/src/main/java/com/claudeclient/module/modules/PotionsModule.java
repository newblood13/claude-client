package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class PotionsModule extends Module {
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final int ROW = 11;

    private final BoolSetting background = addBool("Fond", true);

    public PotionsModule() {
        super("Potions", "Affiche tes effets actifs et leur durée", Category.HUD, true, true, 4, 242);
    }

    private List<String> lines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        if (mc.player == null) return out;
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String name = Text.translatable(e.getTranslationKey()).getString();
            int amp = e.getAmplifier();
            String level = amp >= 0 && amp < ROMAN.length ? ROMAN[amp] : String.valueOf(amp + 1);
            int ticks = e.getDuration();
            String time;
            if (ticks < 0 || ticks > 100000) {
                time = "**:**";
            } else {
                int s = ticks / 20;
                time = String.format("%d:%02d", s / 60, s % 60);
            }
            out.add(name + " " + level + "  " + time);
        }
        return out;
    }

    @Override
    public int getWidth(MinecraftClient mc) {
        int w = 90;
        for (String line : lines(mc)) w = Math.max(w, mc.textRenderer.getWidth(line) + 12);
        return w;
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return Math.max(1, lines(mc).size()) * ROW + 4;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        List<String> lines = lines(mc);
        if (lines.isEmpty()) return;
        if (background.get()) HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), getX() + 6, getY() + 3 + i * ROW, HudStyle.TEXT);
        }
    }
}
