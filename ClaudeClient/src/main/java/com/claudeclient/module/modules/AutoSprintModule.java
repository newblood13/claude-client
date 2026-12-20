package com.claudeclient.module.modules;

import com.claudeclient.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("AutoSprint", "Sprint automatique quand tu avances", false, false, 0, 0);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (mc.options.forwardKey.isPressed()
                && !mc.player.isSneaking()
                && !mc.player.horizontalCollision
                && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
    }
}
