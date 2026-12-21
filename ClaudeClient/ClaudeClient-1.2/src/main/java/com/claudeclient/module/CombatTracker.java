package com.claudeclient.module;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/** Garde en mémoire tes derniers coups : combo en cours et distance de ta dernière attaque. */
public final class CombatTracker {
    private static int combo;
    private static long lastHit;
    private static double reach = -1;
    private static long reachTime;

    private CombatTracker() {}

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && player == MinecraftClient.getInstance().player) {
                onAttack(player, entity);
            }
            return ActionResult.PASS;
        });
    }

    private static void onAttack(PlayerEntity player, Entity target) {
        Vec3d eye = player.getEyePos();
        Box b = target.getBoundingBox();
        double dx = Math.max(Math.max(b.minX - eye.x, 0.0), eye.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - eye.y, 0.0), eye.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - eye.z, 0.0), eye.z - b.maxZ);
        long now = System.currentTimeMillis();
        reach = Math.sqrt(dx * dx + dy * dy + dz * dz);
        reachTime = now;
        combo++;
        lastHit = now;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            combo = 0;
            return;
        }
        if (mc.player.hurtTime > 0) combo = 0;
        if (System.currentTimeMillis() - lastHit > 3000L) combo = 0;
    }

    public static int combo() {
        return combo;
    }

    public static String reachText() {
        if (reach < 0 || System.currentTimeMillis() - reachTime > 5000L) return "-";
        return String.format(Locale.ROOT, "%.2f", reach);
    }
}
