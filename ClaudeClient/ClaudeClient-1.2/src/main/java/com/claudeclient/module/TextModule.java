package com.claudeclient.module;

import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Module HUD qui affiche une simple ligne de texte, avec fond, ombre et couleur réglables. */
public abstract class TextModule extends Module {
    protected final BoolSetting background = addBool("Fond", true);
    protected final BoolSetting shadow = addBool("Ombre du texte", true);
    protected final ChoiceSetting color = addChoice("Couleur", HudStyle.COLOR_NAMES, 0);

    protected TextModule(String name, String description, int x, int y) {
        this(name, description, true, x, y);
    }

    protected TextModule(String name, String description, boolean enabledByDefault, int x, int y) {
        super(name, description, Category.HUD, enabledByDefault, true, x, y);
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
        if (background.get()) {
            HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));
        }
        ctx.drawText(mc.textRenderer, getText(mc), getX() + 6, getY() + 3,
                HudStyle.COLOR_VALUES[color.getIndex()], shadow.get());
    }
}
