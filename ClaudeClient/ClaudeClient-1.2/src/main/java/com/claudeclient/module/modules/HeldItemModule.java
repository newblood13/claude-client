package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.HudStyle;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class HeldItemModule extends Module {
    private final BoolSetting background = addBool("Fond", true);
    private final BoolSetting showName = addBool("Afficher le nom", true);
    private final BoolSetting showDurability = addBool("Afficher la durabilité", true);

    public HeldItemModule() {
        super("Objet en main", "Nom et durabilité de ton objet en main", Category.HUD, false, true, 130, 240);
    }

    private String label(MinecraftClient mc) {
        if (mc.player == null) return "";
        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        if (showName.get()) sb.append(stack.getName().getString());
        if (showDurability.get() && stack.isDamageable()) {
            if (sb.length() > 0) sb.append("  ");
            sb.append(stack.getMaxDamage() - stack.getDamage()).append('/').append(stack.getMaxDamage());
        }
        return sb.toString();
    }

    @Override
    public int getWidth(MinecraftClient mc) {
        String text = label(mc);
        return 26 + (text.isEmpty() ? 0 : mc.textRenderer.getWidth(text) + 4);
    }

    @Override
    public int getHeight(MinecraftClient mc) {
        return 20;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return;
        if (background.get()) HudStyle.box(ctx, getX(), getY(), getWidth(mc), getHeight(mc));
        ctx.drawItem(stack, getX() + 6, getY() + 2);
        String text = label(mc);
        if (!text.isEmpty()) {
            ctx.drawTextWithShadow(mc.textRenderer, text, getX() + 26, getY() + 6, HudStyle.TEXT);
        }
    }
}
