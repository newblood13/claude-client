package com.claudeclient.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

/** Compte les clics des 1 dernière seconde (CPS). Mis à jour à chaque frame. */
public final class ClickTracker {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean wasLeft;
    private static boolean wasRight;

    private ClickTracker() {}

    public static void update(MinecraftClient mc) {
        long handle = mc.getWindow().getHandle();
        boolean left = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();

        if (mc.currentScreen == null) {
            if (left && !wasLeft) LEFT.addLast(now);
            if (right && !wasRight) RIGHT.addLast(now);
        }
        wasLeft = left;
        wasRight = right;
        prune(LEFT, now);
        prune(RIGHT, now);
    }

    public static int left() {
        prune(LEFT, System.currentTimeMillis());
        return LEFT.size();
    }

    public static int right() {
        prune(RIGHT, System.currentTimeMillis());
        return RIGHT.size();
    }

    public static boolean isLeftDown() { return wasLeft; }
    public static boolean isRightDown() { return wasRight; }

    private static void prune(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }
}
