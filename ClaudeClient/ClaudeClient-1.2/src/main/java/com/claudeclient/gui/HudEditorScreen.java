package com.claudeclient.gui;

import com.claudeclient.ConfigManager;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Éditeur de HUD : glisse chaque module où tu veux, molette pour changer sa taille.
 * Le HUD réel est déjà affiché derrière, on dessine seulement les cadres.
 */
public class HudEditorScreen extends Screen {
    private Module dragging;
    private int offX;
    private int offY;

    public HudEditorScreen() {
        super(Text.literal("Éditeur de HUD"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        for (Module m : ModuleManager.getHudModules()) {
            if (!m.isEnabled()) continue;
            int w = m.getScaledWidth(client);
            int h = m.getScaledHeight(client);
            boolean hovered = inside(m, mouseX, mouseY);
            ctx.drawBorder(m.getX() - 1, m.getY() - 1, w + 2, h + 2,
                    (hovered || m == dragging) ? HudStyle.accent() : 0x80FFFFFF);
            if (hovered) {
                ctx.drawText(textRenderer, m.getName() + "  x" + String.format(java.util.Locale.ROOT, "%.1f", m.getScale()),
                        m.getX(), Math.max(0, m.getY() - 11), HudStyle.accent(), true);
            }
        }

        ctx.drawCenteredTextWithShadow(textRenderer, "Glisse les modules pour les déplacer, molette pour changer leur taille",
                width / 2, 10, HudStyle.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, "Echap : retour au menu", width / 2, 22, HudStyle.TEXT_DIM);
    }

    private boolean inside(Module m, double mx, double my) {
        return mx >= m.getX() && mx <= m.getX() + m.getScaledWidth(client)
                && my >= m.getY() && my <= m.getY() + m.getScaledHeight(client);
    }

    private Module moduleAt(double mx, double my) {
        Module found = null;
        for (Module m : ModuleManager.getHudModules()) {
            if (m.isEnabled() && inside(m, mx, my)) found = m; // le dernier est dessiné au-dessus
        }
        return found;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Module m = moduleAt(mouseX, mouseY);
            if (m != null) {
                dragging = m;
                offX = (int) mouseX - m.getX();
                offY = (int) mouseY - m.getY();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null) {
            int nx = (int) mouseX - offX;
            int ny = (int) mouseY - offY;
            nx = Math.max(0, Math.min(nx, width - dragging.getScaledWidth(client)));
            ny = Math.max(0, Math.min(ny, height - dragging.getScaledHeight(client)));
            dragging.setPosition(nx, ny);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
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
        Module m = moduleAt(mouseX, mouseY);
        if (m != null) {
            m.setScale(m.getScale() + (verticalAmount > 0 ? 0.1 : -0.1));
            ConfigManager.save();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close() {
        ConfigManager.save();
        client.setScreen(new ModulesScreen());
    }
}
