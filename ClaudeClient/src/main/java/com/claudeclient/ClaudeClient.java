package com.claudeclient;

import com.claudeclient.gui.ModulesScreen;
import com.claudeclient.module.ClickTracker;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClaudeClient implements ClientModInitializer {
    public static final String NAME = "Claude Client";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("ClaudeClient");

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudeclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.claudeclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudeclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.claudeclient"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                mc.setScreen(new ModulesScreen());
            }
            if (mc.player == null) return;
            for (Module m : ModuleManager.getAll()) {
                if (m.isEnabled()) m.onTick(mc);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            ClickTracker.update(mc);
            if (mc.options.hudHidden || mc.player == null) return;
            for (Module m : ModuleManager.getAll()) {
                if (m.isHud() && m.isEnabled()) m.render(ctx, mc);
            }
        });

        LOGGER.info("{} {} chargé avec {} modules.", NAME, VERSION, ModuleManager.getAll().size());
    }
}
