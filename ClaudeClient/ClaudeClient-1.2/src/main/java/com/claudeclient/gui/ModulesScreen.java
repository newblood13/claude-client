package com.claudeclient.gui;

import com.claudeclient.ClaudeClient;
import com.claudeclient.ConfigManager;
import com.claudeclient.module.Category;
import com.claudeclient.module.ClientOptions;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import com.claudeclient.setting.NumberSetting;
import com.claudeclient.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Menu principal en jeu : catégories, recherche, cartes de modules et page d'options. */
public class ModulesScreen extends Screen {
    private static final int PANEL = 0xFF14120F;
    private static final int CARD = 0xFF1F1C19;
    private static final int CARD_HOVER = 0xFF29251F;
    private static final int OFF = 0xFF3A342E;
    private static final int WHITE = 0xFFFFFFFF;

    private static final int SIDEBAR_W = 92;
    private static final int HEADER_H = 30;
    private static final int CARD_H = 46;
    private static final int GAP = 6;
    private static final int ROW_H = 26;
    private static final int ROW_GAP = 4;
    private static final int CTRL_W = 126;

    private Category filter = null;
    private String search = "";
    private boolean searchFocus;
    private Module open = null;
    private double scroll = 0;
    private int contentH = 0;

    private NumberSetting dragging = null;
    private int dragX;
    private int dragW = 1;

    // Disposition (recalculée à chaque image)
    private int px, py, pw, ph;
    private int cx, cy, cw, ch;

    public ModulesScreen() {
        super(Text.literal("Claude Client"));
    }

    /* ---------- Disposition ---------- */

    private void layout() {
        pw = Math.min(width - 16, 470);
        ph = Math.min(height - 16, 280);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + SIDEBAR_W + 8;
        cy = py + HEADER_H + 6;
        cw = pw - SIDEBAR_W - 16;
        ch = ph - HEADER_H - 12;
    }

    private int areaTop() {
        return open == null ? cy : cy + 22;
    }

    private int areaBottom() {
        return cy + ch;
    }

    private boolean inArea(int my) {
        return my >= areaTop() && my < areaBottom();
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT).trim();
        for (Module m : ModuleManager.getAll()) {
            if (filter != null && m.getCategory() != filter) continue;
            if (!q.isEmpty() && !m.getName().toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private int cols() {
        return Math.max(1, (cw + GAP) / 136);
    }

    private int cardW() {
        int c = cols();
        return (cw - (c - 1) * GAP) / c;
    }

    private int cardX(int i) {
        return cx + (i % cols()) * (cardW() + GAP);
    }

    private int cardY(int i) {
        return cy + (i / cols()) * (CARD_H + GAP) - (int) scroll;
    }

    // Lignes de la page d'options : 0 = "Activé", puis chaque option
    private int rowY(int i) {
        return areaTop() + i * (ROW_H + ROW_GAP) - (int) scroll;
    }

    private int rowW() {
        return cw - 6;
    }

    private int ctrlX() {
        return cx + rowW() - CTRL_W - 10;
    }

    private int trackW() {
        return CTRL_W - 36;
    }

    /* ---------- Rendu ---------- */

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int alpha = (int) Math.round(ClientOptions.get().menuDim.get() * 2.55);
        ctx.fill(0, 0, width, height, (Math.max(0, Math.min(255, alpha)) << 24) | 0x080706);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();
        renderBackground(ctx, mouseX, mouseY, delta);

        HudStyle.round(ctx, px, py, pw, ph, PANEL);
        ctx.fill(px + 1, py + HEADER_H, px + pw - 1, py + HEADER_H + 1, 0xFF2A2621);

        drawHeader(ctx, mouseX, mouseY);
        drawSidebar(ctx, mouseX, mouseY);

        if (open == null) drawGrid(ctx, mouseX, mouseY);
        else drawSettings(ctx, mouseX, mouseY);
    }

    private void drawHeader(DrawContext ctx, int mouseX, int mouseY) {
        HudStyle.round(ctx, px + 10, py + 9, 12, 12, HudStyle.accent());
        ctx.drawText(textRenderer, "C", px + 14, py + 11, 0xFF1A1512, false);
        ctx.drawText(textRenderer, Text.literal("CLAUDE CLIENT").formatted(Formatting.BOLD),
                px + 28, py + 11, HudStyle.accent(), false);
        ctx.drawText(textRenderer, "v" + ClaudeClient.VERSION, px + 28 + textRenderer.getWidth("CLAUDE CLIENT") + 6,
                py + 11, HudStyle.TEXT_DIM, false);

        int sx = px + pw - 136;
        int sy = py + 7;
        HudStyle.round(ctx, sx, sy, 124, 16, CARD);
        if (searchFocus) ctx.drawBorder(sx, sy, 124, 16, HudStyle.accent());
        if (search.isEmpty() && !searchFocus) {
            ctx.drawText(textRenderer, "Rechercher...", sx + 6, sy + 4, 0xFF6F675F, false);
        } else {
            String shown = textRenderer.trimToWidth(search, 108);
            boolean blink = searchFocus && (System.currentTimeMillis() / 500) % 2 == 0;
            ctx.drawText(textRenderer, shown + (blink ? "_" : ""), sx + 6, sy + 4, WHITE, false);
        }
    }

    private void drawSidebar(DrawContext ctx, int mouseX, int mouseY) {
        int x = px + 6;
        int w = SIDEBAR_W - 6;
        int y = py + HEADER_H + 8;

        int total = Category.values().length + 2;   // Tous + catégories + Options
        boolean inOptions = open == ClientOptions.get();

        for (int i = 0; i < total; i++) {
            boolean isOptions = i == total - 1;
            Category c = (i == 0 || isOptions) ? null : Category.values()[i - 1];
            String label = i == 0 ? "Tous" : isOptions ? "Options" : c.getLabel();
            boolean selected = isOptions ? inOptions : (!inOptions && filter == c);
            boolean hover = inside(mouseX, mouseY, x, y, w, 20);
            if (selected || hover) HudStyle.round(ctx, x, y, w, 20, selected ? 0xFF28241F : CARD);
            if (selected) ctx.fill(x, y + 3, x + 2, y + 17, HudStyle.accent());
            ctx.drawText(textRenderer, label, x + 10, y + 6, selected ? HudStyle.accent() : 0xFFB9B0A7, false);
            y += 23;
        }

        int by = py + ph - 30;
        boolean hover = inside(mouseX, mouseY, x, by, w, 20);
        HudStyle.round(ctx, x, by, w, 20, hover ? HudStyle.accentLight() : HudStyle.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, "Editer le HUD", x + w / 2, by + 6, 0xFF1A1109);
    }

    private void pill(DrawContext ctx, int x, int y, boolean on) {
        HudStyle.round(ctx, x, y, 22, 10, on ? HudStyle.accent() : OFF);
        int kx = on ? x + 13 : x + 1;
        ctx.fill(kx, y + 1, kx + 8, y + 9, WHITE);
    }

    private void drawGrid(DrawContext ctx, int mouseX, int mouseY) {
        List<Module> mods = visible();
        int rows = (mods.size() + cols() - 1) / cols();
        contentH = rows * (CARD_H + GAP);
        clampScroll();

        ctx.enableScissor(cx, cy, cx + cw, cy + ch);
        if (mods.isEmpty()) {
            ctx.drawText(textRenderer, "Aucun module trouvé.", cx + 4, cy + 6, HudStyle.TEXT_DIM, false);
        }
        int w = cardW();
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = cardX(i);
            int y = cardY(i);
            if (y + CARD_H < cy || y > cy + ch) continue;

            boolean hover = inArea(mouseY) && inside(mouseX, mouseY, x, y, w, CARD_H);
            HudStyle.round(ctx, x, y, w, CARD_H, hover ? CARD_HOVER : CARD);
            if (m.isEnabled()) ctx.drawBorder(x, y, w, CARD_H, (HudStyle.accent() & 0x00FFFFFF) | 0x80000000);

            ctx.drawText(textRenderer, m.getName(), x + 8, y + 7, WHITE, false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(m.getDescription(), w - 16), x + 8, y + 19, HudStyle.TEXT_DIM, false);
            pill(ctx, x + w - 30, y + 6, m.isEnabled());
            if (!m.getSettings().isEmpty()) {
                boolean optHover = hover && inside(mouseX, mouseY, x, y + 30, 64, 16);
                ctx.drawText(textRenderer, "Options >", x + 8, y + 33, optHover ? HudStyle.accentLight() : HudStyle.accent(), false);
            }
        }
        ctx.disableScissor();
        drawScrollbar(ctx, cy, ch);
    }

    private void drawSettings(DrawContext ctx, int mouseX, int mouseY) {
        // Barre du haut : retour + nom du module
        boolean backHover = inside(mouseX, mouseY, cx, cy, 64, 16);
        HudStyle.round(ctx, cx, cy, 64, 16, backHover ? CARD_HOVER : CARD);
        ctx.drawText(textRenderer, "< Retour", cx + 8, cy + 4, WHITE, false);
        ctx.drawText(textRenderer, Text.literal(open.getName()).formatted(Formatting.BOLD),
                cx + 76, cy + 4, HudStyle.accent(), false);

        int base = open.isToggleable() ? 1 : 0;
        int rows = open.getSettings().size() + base;
        contentH = rows * (ROW_H + ROW_GAP);
        clampScroll();

        ctx.enableScissor(cx, areaTop(), cx + cw, areaBottom());

        // Ligne 0 : activer / désactiver (pas pour la page Options)
        if (base == 1) {
            int y0 = rowY(0);
            HudStyle.round(ctx, cx, y0, rowW(), ROW_H, CARD);
            ctx.drawText(textRenderer, "Activé", cx + 10, y0 + 9, WHITE, false);
            pill(ctx, cx + rowW() - 32, y0 + 8, open.isEnabled());
        }

        List<Setting> list = open.getSettings();
        for (int i = 0; i < list.size(); i++) {
            Setting s = list.get(i);
            int y = rowY(i + base);
            if (y + ROW_H < areaTop() || y > areaBottom()) continue;

            HudStyle.round(ctx, cx, y, rowW(), ROW_H, CARD);
            ctx.drawText(textRenderer, s.getName(), cx + 10, y + 9, WHITE, false);

            if (s instanceof BoolSetting b) {
                pill(ctx, cx + rowW() - 32, y + 8, b.get());
            } else if (s instanceof NumberSetting n) {
                int tx = ctrlX();
                int tw = trackW();
                ctx.fill(tx, y + 12, tx + tw, y + 14, OFF);
                int filled = (int) Math.round(tw * n.getRatio());
                ctx.fill(tx, y + 12, tx + filled, y + 14, HudStyle.accent());
                ctx.fill(tx + filled - 2, y + 8, tx + filled + 2, y + 18, WHITE);
                ctx.drawText(textRenderer, n.display(), tx + tw + 8, y + 9, HudStyle.TEXT_DIM, false);
            } else if (s instanceof ChoiceSetting c) {
                int bx = ctrlX();
                boolean hover = inArea(mouseY) && inside(mouseX, mouseY, bx, y + 4, CTRL_W, 18);
                HudStyle.round(ctx, bx, y + 4, CTRL_W, 18, hover ? 0xFF332E28 : 0xFF28241F);
                ctx.drawCenteredTextWithShadow(textRenderer, "< " + c.get() + " >", bx + CTRL_W / 2, y + 9, WHITE);
            }
        }
        ctx.disableScissor();
        drawScrollbar(ctx, areaTop(), areaBottom() - areaTop());
    }

    private void drawScrollbar(DrawContext ctx, int top, int h) {
        if (contentH <= h) return;
        int barH = Math.max(16, (int) ((double) h * h / contentH));
        int maxScroll = contentH - h;
        int barY = top + (int) ((h - barH) * (scroll / maxScroll));
        ctx.fill(cx + cw - 3, top, cx + cw - 1, top + h, 0xFF211E1A);
        ctx.fill(cx + cw - 3, barY, cx + cw - 1, barY + barH, HudStyle.accent());
    }

    private void clampScroll() {
        int h = open == null ? ch : areaBottom() - areaTop();
        double max = Math.max(0, contentH - h);
        scroll = Math.max(0, Math.min(max, scroll));
    }

    /* ---------- Souris ---------- */

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        int mx = (int) mouseX;
        int my = (int) mouseY;

        // Recherche
        boolean onSearch = inside(mx, my, px + pw - 136, py + 7, 124, 16);
        searchFocus = onSearch;
        if (onSearch) return true;

        // Barre latérale
        int sx = px + 6;
        int sw = SIDEBAR_W - 6;
        int sy = py + HEADER_H + 8;
        int count = Category.values().length + 2;
        for (int i = 0; i < count; i++) {
            if (inside(mx, my, sx, sy + i * 23, sw, 20)) {
                if (i == count - 1) {
                    open = ClientOptions.get();
                } else {
                    filter = i == 0 ? null : Category.values()[i - 1];
                    open = null;
                }
                scroll = 0;
                return true;
            }
        }
        if (inside(mx, my, sx, py + ph - 30, sw, 20)) {
            client.setScreen(new HudEditorScreen());
            return true;
        }

        if (open == null) return clickGrid(mx, my);
        return clickSettings(mx, my, button);
    }

    private boolean clickGrid(int mx, int my) {
        if (!inArea(my)) return false;
        List<Module> mods = visible();
        int w = cardW();
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = cardX(i);
            int y = cardY(i);
            if (!inside(mx, my, x, y, w, CARD_H)) continue;
            if (!m.getSettings().isEmpty() && inside(mx, my, x, y + 30, 64, 16)) {
                open = m;
                scroll = 0;
            } else {
                m.toggle();
            }
            return true;
        }
        return false;
    }

    private boolean clickSettings(int mx, int my, int button) {
        if (inside(mx, my, cx, cy, 64, 16)) {
            open = null;
            scroll = 0;
            return true;
        }
        if (!inArea(my)) return false;

        int base = open.isToggleable() ? 1 : 0;
        if (base == 1 && inside(mx, my, cx, rowY(0), rowW(), ROW_H)) {
            open.toggle();
            return true;
        }

        List<Setting> list = open.getSettings();
        for (int i = 0; i < list.size(); i++) {
            Setting s = list.get(i);
            int y = rowY(i + base);
            if (!inside(mx, my, cx, y, rowW(), ROW_H)) continue;

            if (s instanceof BoolSetting b) {
                b.toggle();
                ConfigManager.save();
            } else if (s instanceof NumberSetting n) {
                dragging = n;
                dragX = ctrlX();
                dragW = trackW();
                n.setRatio((mx - dragX) / (double) dragW);
            } else if (s instanceof ChoiceSetting c) {
                if (button == 1) c.previous(); else c.next();
                ConfigManager.save();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging != null) {
            dragging.setRatio((mouseX - dragX) / (double) dragW);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) {
            dragging = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll -= verticalAmount * 18;
        clampScroll();
        return true;
    }

    /* ---------- Clavier ---------- */

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocus) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                scroll = 0;
            } else if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                searchFocus = false;
            }
            return true;
        }
        if (ClaudeClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && open != null) {
            open = null;
            scroll = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocus && search.length() < 20 && chr >= 32 && chr != 127) {
            search += chr;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public void close() {
        ConfigManager.save();
        super.close();
    }
}
