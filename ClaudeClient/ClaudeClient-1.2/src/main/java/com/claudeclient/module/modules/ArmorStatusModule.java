package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorStatusModule extends Module {
    private static final int ROW = 18;

    private final BoolSetting background = addBool("Fond", true);
    private final BoolSetting durability = addBool("Afficher la durabilité", true);
    private final BoolSetting percent = addBool("En pourcentage", false);

    public ArmorStatusModule() {
        super("Armure", "Affiche ton armure et sa durabilité", Category.HUD, true, true, 4, 166);
    }

    @Override
    public int getWidth(MinecraftClient mc) {
        if (!durability.get()) return 26;
        return percent.get() ? 56 : 58;
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return ROW * 4;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        if (background.get()) HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));

        // slot 3 = casque, 2 = plastron, 1 = jambières, 0 = bottes
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.getInventory().getArmorStack(3 - i);
            int rowY = getY() + i * ROW;
            if (stack.isEmpty()) continue;

            ctx.drawItem(stack, getX() + 4, rowY + 1);
            if (durability.get() && stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                float ratio = (float) left / stack.getMaxDamage();
                int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.2f ? 0xFFFFAA00 : 0xFFFF5555;
                String text = percent.get() ? Math.round(ratio * 100f) + "%" : String.valueOf(left);
                ctx.drawTextWithShadow(mc.textRenderer, text, getX() + 24, rowY + 5, color);
            }
        }
    }
}
