package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterModule extends Module {
    private static final String[] NAMES = {"Pommes dorées", "Perles", "Flèches", "Potions jetables", "TNT", "Obsidienne"};
    private static final Item[] ITEMS = {
            Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW, Items.SPLASH_POTION, Items.TNT, Items.OBSIDIAN
    };

    private final ChoiceSetting item = addChoice("Objet à compter", NAMES, 0);
    private final BoolSetting background = addBool("Fond", true);

    public ItemCounterModule() {
        super("Compteur d'objets", "Compte un objet dans ton inventaire", Category.HUD, false, true, 130, 266);
    }

    private int count(MinecraftClient mc) {
        if (mc.player == null) return 0;
        Item wanted = ITEMS[item.getIndex()];
        PlayerInventory inv = mc.player.getInventory();
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(wanted)) total += s.getCount();
        }
        return total;
    }

    @Override
    public int getWidth(MinecraftClient mc) {
        return 26 + mc.textRenderer.getWidth("x" + count(mc)) + 6;
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return 20;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        if (background.get()) HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));
        ctx.drawItem(new ItemStack(ITEMS[item.getIndex()]), getX() + 6, getY() + 2);
        ctx.drawTextWithShadow(mc.textRenderer, "x" + count(mc), getX() + 26, getY() + 6, HudStyle.TEXT);
    }
}
