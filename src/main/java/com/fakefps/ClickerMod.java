package com.fakefps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ClickerMod implements ClientModInitializer {
    public static ClickerConfig cfg;
    public static boolean enabled = false;
    private static boolean prevOn = false, prevOff = false, prevCombo = false;
    private static long lastClick = 0;

    @Override
    public void onInitializeClient() {
        cfg = ClickerConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(ClickerMod::tick);
    }

    private static boolean down(MinecraftClient c, int key) {
        return key >= 0 && InputUtil.isKeyPressed(c.getWindow().getHandle(), key);
    }

    private static void tick(MinecraftClient c) {
        if (c.player == null || c.world == null) return;

        if (c.currentScreen == null) {
            boolean combo = down(c, GLFW.GLFW_KEY_W) && down(c, GLFW.GLFW_KEY_X) && down(c, GLFW.GLFW_KEY_M);
            if (combo && !prevCombo) c.setScreen(new ClickerScreen());
            prevCombo = combo;

            boolean on = down(c, cfg.onKey);
            boolean off = down(c, cfg.offKey);
            if (on && !prevOn) {
                enabled = true;
                c.player.sendMessage(Text.literal("CrittPvP: ON"), true);
            }
            if (off && !prevOff) {
                enabled = false;
                c.player.sendMessage(Text.literal("CrittPvP: OFF"), true);
            }
            prevOn = on;
            prevOff = off;
        } else {
            prevCombo = true;
            prevOn = true;
            prevOff = true;
            return;
        }

        if (!enabled || c.interactionManager == null) return;

        aim(c);

        long now = System.currentTimeMillis();
        if (c.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity t
                && t != c.player
                && now - lastClick >= cfg.delay) {
            c.interactionManager.attackEntity(c.player, t);
            c.player.swingHand(Hand.MAIN_HAND);
            lastClick = now;
        }
    }

    private static void aim(MinecraftClient c) {
        PlayerEntity best = null;
        double bestDist = 36.0;
        for (PlayerEntity p : c.world.getPlayers()) {
            if (p == c.player || !p.isAlive() || p.isSpectator()) continue;
            double d = c.player.squaredDistanceTo(p);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        if (best == null) return;

        Vec3d eye = c.player.getEyePos();
        Vec3d to = best.getPos().add(0, best.getHeight() * 0.8, 0);
        double dx = to.x - eye.x;
        double dy = to.y - eye.y;
        double dz = to.z - eye.z;

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        float dYaw = MathHelper.wrapDegrees(yaw - c.player.getYaw());
        float dPitch = pitch - c.player.getPitch();
        if (Math.abs(dYaw) > 70) return;

        float f = cfg.aim / 1000.0f;
        c.player.setYaw(c.player.getYaw() + dYaw * f);
        c.player.setPitch(MathHelper.clamp(c.player.getPitch() + dPitch * f, -90f, 90f));
    }
  }
