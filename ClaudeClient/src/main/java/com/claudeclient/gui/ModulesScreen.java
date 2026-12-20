package com.claudeclient.gui;

import com.claudeclient.ClaudeClient;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class ModulesScreen extends Screen {
    private static final int COL_W = 170;
    private static final int ROW_H = 34;
    private static final int GAP = 10;
    private static final int COLS = 2;

    private int startX;
    private int startY;

    public ModulesScreen() {
        super(Text.literal("Claude Client"));
    }

    @Override
    protected void init() {
        List<Module> mods = ModuleManager.getAll();
        int rows = (mods.size() + COLS - 1) / COLS;
        int totalW = COLS * COL_W + (COLS - 1) * GAP;
        startX = (width - totalW) / 2;
        startY = Math.max(40, (height - rows * ROW_H) / 2 - 10);

        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int cx = startX + (i % COLS) * (COL_W + GAP);
            int cy = startY + (i / COLS) * ROW_H;
            addDrawableChild(ButtonWidget.builder(label(m), btn -> {
                m.toggle();
                btn.setMessage(label(m));
            }).dimensions(cx, cy, COL_W, 20).build());
        }

        int by = startY + rows * ROW_H + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Éditer le HUD"),
                b -> client.setScreen(new HudEditorScreen()))
                .dimensions(width / 2 - COL_W - GAP / 2, by, COL_W, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fermer"), b -> close())
                .dimensions(width / 2 + GAP / 2, by, COL_W, 20).build());
    }

    private static Text label(Module m) {
        return Text.literal(m.getName() + " : " + (m.isEnabled() ? "ON" : "OFF"))
                .formatted(m.isEnabled() ? Formatting.GREEN : Formatting.RED);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xF0181210, 0xF0100C0A);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        // Titre
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, 12, 0);
        ctx.getMatrices().scale(2f, 2f, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, "CLAUDE CLIENT", 0, 0, HudStyle.ACCENT);
        ctx.getMatrices().pop();
        ctx.drawCenteredTextWithShadow(textRenderer, "v" + ClaudeClient.VERSION, width / 2, 30, HudStyle.TEXT_DIM);

        // Descriptions sous chaque bouton
        List<Module> mods = ModuleManager.getAll();
        for (int i = 0; i < mods.size(); i++) {
            int cx = startX + (i % COLS) * (COL_W + GAP);
            int cy = startY + (i / COLS) * ROW_H;
            String desc = textRenderer.trimToWidth(mods.get(i).getDescription(), COL_W);
            ctx.drawTextWithShadow(textRenderer, desc, cx + 2, cy + 23, HudStyle.TEXT_DIM);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ClaudeClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
