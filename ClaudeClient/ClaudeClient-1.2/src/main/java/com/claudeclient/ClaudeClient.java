package com.claudeclient;

import com.claudeclient.gui.ModulesScreen;
import com.claudeclient.module.ClickTracker;
import com.claudeclient.module.ClientOptions;
import com.claudeclient.module.CombatTracker;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClaudeClient implements ClientModInitializer {
    public static final String NAME = "Claude Client";
    public static final String VERSION = "1.2.0";
    public static final String MC_VERSION = "1.21.1";
    public static final Logger LOGGER = LoggerFactory.getLogger("ClaudeClient");

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    private int tickCounter;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();
        CombatTracker.init();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudeclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.claudeclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudeclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.claudeclient"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                mc.setScreen(new ModulesScreen());
            }

            // Titre de la fenêtre : "Claude Client 1.21.1" (Minecraft le remet à zéro à chaque changement de monde)
            if (tickCounter++ % 40 == 0 && mc.getWindow() != null && ClientOptions.get().windowTitle.get()) {
                mc.getWindow().setTitle(NAME + " " + MC_VERSION);
            }

            CombatTracker.tick(mc);
            if (mc.player == null) return;
            for (Module m : ModuleManager.getAll()) {
                if (m.isEnabled()) m.onTick(mc);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            ClickTracker.update(mc);
            if (mc.player == null || mc.options.hudHidden) return;

            boolean hideModules = mc.options.debugEnabled && ClientOptions.get().hideInDebug.get();
            MatrixStack matrices = ctx.getMatrices();
            for (Module m : ModuleManager.getAll()) {
                if (!m.isEnabled()) continue;
                if (m.isHud()) {
                    if (hideModules) continue;
                    float s = (float) m.getScale();
                    matrices.push();
                    matrices.translate(m.getX(), m.getY(), 0);
                    matrices.scale(s, s, 1f);
                    matrices.translate(-m.getX(), -m.getY(), 0);
                    m.render(ctx, mc);
                    matrices.pop();
                } else {
                    m.renderAlways(ctx, mc);
                }
            }
        });

        // Bouton "Claude Client" sur l'écran titre et dans le menu pause
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (ClientOptions.get().menuButton.get() && (screen instanceof TitleScreen || screen instanceof GameMenuScreen)) {
                Screens.getButtons(screen).add(
                        ButtonWidget.builder(Text.literal("Claude Client"), b -> client.setScreen(new ModulesScreen()))
                                .dimensions(scaledWidth - 112, 6, 106, 20)
                                .build());
            }
        });

        LOGGER.info("{} {} chargé avec {} modules.", NAME, VERSION, ModuleManager.getAll().size());
    }
}
