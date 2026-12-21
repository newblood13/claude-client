package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import com.claudeclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Remplace la liste des joueurs (touche Tab) par un affichage Claude Client. */
public class TabListModule extends Module {
    private static final String[] PING_MODES = {"Nombre", "Barres", "Masqué"};
    private static final String[] SORTS = {"Pseudo", "Ping"};

    private static final int ROW_H = 12;
    private static final int PAD = 6;
    private static final int MAX_NAME_W = 130;
    private static final int PANEL_BG = 0xC0121110;

    private final BoolSetting heads = addBool("Têtes des joueurs", true);
    private final ChoiceSetting pingMode = addChoice("Affichage du ping", PING_MODES, 0);
    private final ChoiceSetting sort = addChoice("Tri", SORTS, 0);
    private final NumberSetting rows = addNumber("Lignes par colonne", 20, 5, 40, 1);
    private final BoolSetting header = addBool("En-tête avec le nombre de joueurs", true);
    private final BoolSetting highlightSelf = addBool("Mettre mon pseudo en avant", true);

    public TabListModule() {
        super("Liste Tab", "Liste des joueurs (touche Tab) au style Claude Client", Category.VISUAL, true, false, 0, 0);
    }

    private static String nameOf(PlayerListEntry e) {
        return e.getProfile().getName();
    }

    private List<PlayerListEntry> entries(MinecraftClient mc) {
        List<PlayerListEntry> list = new ArrayList<>(mc.getNetworkHandler().getPlayerList());
        list.removeIf(e -> e.getProfile().getName() == null || e.getProfile().getName().isEmpty());
        if (sort.getIndex() == 1) {
            list.sort(Comparator.comparingInt(PlayerListEntry::getLatency));
        } else {
            list.sort(Comparator.comparing(e -> nameOf(e).toLowerCase(Locale.ROOT)));
        }
        if (list.size() > 80) return new ArrayList<>(list.subList(0, 80));
        return list;
    }

    private Text displayName(PlayerListEntry e) {
        Text t = e.getDisplayName();
        return t != null ? t : Text.literal(nameOf(e));
    }

    private static int pingColor(int ms) {
        if (ms < 0) return 0xFF888888;
        if (ms <= 80) return 0xFF55FF55;
        if (ms <= 150) return 0xFFFFFF55;
        if (ms <= 300) return 0xFFFFAA00;
        return 0xFFFF5555;
    }

    @Override
    public void renderAlways(DrawContext ctx, MinecraftClient mc) {
        if (mc.getNetworkHandler() == null || mc.player == null) return;
        if (!mc.options.playerListKey.isPressed()) return;

        List<PlayerListEntry> list = entries(mc);
        // Comme Minecraft : pas de liste en solo tant que tu es seul
        if (mc.isInSingleplayer() && list.size() <= 1) return;
        if (list.isEmpty()) return;

        int n = list.size();
        int perCol = Math.min(n, rows.getInt());
        int cols = (n + perCol - 1) / perCol;

        boolean showHeads = heads.get();
        int pm = pingMode.getIndex();
        int pingW = pm == 0 ? mc.textRenderer.getWidth("000") + 2 : pm == 1 ? 12 : 0;
        int headW = showHeads ? 11 : 0;

        // Largeur de chaque colonne
        int[] colW = new int[cols];
        for (int i = 0; i < n; i++) {
            int c = i / perCol;
            int w = Math.min(MAX_NAME_W, mc.textRenderer.getWidth(displayName(list.get(i))));
            colW[c] = Math.max(colW[c], w);
        }
        int totalW = PAD * 2;
        for (int c = 0; c < cols; c++) {
            colW[c] += headW + pingW + 8;
            totalW += colW[c] + (c > 0 ? 6 : 0);
        }

        int headerH = header.get() ? 16 : 0;
        int totalH = PAD * 2 + headerH + perCol * ROW_H;
        int x0 = (ctx.getScaledWindowWidth() - totalW) / 2;
        int y0 = 10;

        HudStyle.round(ctx, x0, y0, totalW, totalH, PANEL_BG);
        ctx.fill(x0 + 1, y0, x0 + totalW - 1, y0 + 2, HudStyle.accent());

        if (header.get()) {
            String title = "CLAUDE CLIENT  -  " + n + (n > 1 ? " joueurs" : " joueur");
            ctx.drawCenteredTextWithShadow(mc.textRenderer, title, x0 + totalW / 2, y0 + PAD + 1, HudStyle.accent());
        }

        int colX = x0 + PAD;
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < perCol; r++) {
                int idx = c * perCol + r;
                if (idx >= n) break;
                PlayerListEntry e = list.get(idx);
                int y = y0 + PAD + headerH + r * ROW_H;
                boolean self = e.getProfile().getId().equals(mc.player.getUuid());

                if (self && highlightSelf.get()) {
                    ctx.fill(colX - 2, y - 1, colX + colW[c] + 2, y + ROW_H - 2, (HudStyle.accent() & 0x00FFFFFF) | 0x40000000);
                }

                int x = colX;
                if (showHeads) {
                    Identifier skin = e.getSkinTextures().texture();
                    ctx.drawTexture(skin, x, y, 8, 8, 8f, 8f, 8, 8, 64, 64);     // visage
                    ctx.drawTexture(skin, x, y, 8, 8, 40f, 8f, 8, 8, 64, 64);    // masque
                    x += headW;
                }

                Text name = displayName(e);
                int color = self && highlightSelf.get() ? HudStyle.accent() : 0xFFFFFFFF;
                if (mc.textRenderer.getWidth(name) > MAX_NAME_W) {
                    ctx.drawTextWithShadow(mc.textRenderer, mc.textRenderer.trimToWidth(name.getString(), MAX_NAME_W), x, y, color);
                } else {
                    ctx.drawText(mc.textRenderer, name, x, y, color, true);
                }

                int px = colX + colW[c] - pingW;
                int ms = e.getLatency();
                if (pm == 0) {
                    String s = String.valueOf(Math.max(ms, 0));
                    ctx.drawTextWithShadow(mc.textRenderer, s, px + pingW - mc.textRenderer.getWidth(s) - 2, y, pingColor(ms));
                } else if (pm == 1) {
                    int bars = ms < 0 ? 0 : ms <= 80 ? 4 : ms <= 150 ? 3 : ms <= 300 ? 2 : 1;
                    for (int b = 0; b < 4; b++) {
                        int h = 2 + b * 2;
                        ctx.fill(px + b * 3, y + 8 - h, px + b * 3 + 2, y + 8, b < bars ? pingColor(ms) : 0xFF3A342E);
                    }
                }
            }
            colX += colW[c] + 6;
        }
    }
}
