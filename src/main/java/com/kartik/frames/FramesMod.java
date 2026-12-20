package com.kartik.frames;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class FramesMod implements ClientModInitializer {
    private boolean altWas, ctrlWas, kWas;

    @Override
    public void onInitializeClient() {
        Storage.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static boolean down(Minecraft mc, int... keys) {
        long h = mc.getWindow().handle();
        for (int k : keys) if (GLFW.glfwGetKey(h, k) == GLFW.GLFW_PRESS) return true;
        return false;
    }

    private static void msg(Minecraft mc, String s) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(s), true);
    }

    private void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            if (Recorder.active) Recorder.stop();
            Playback.stop();
            return;
        }
        boolean alt = down(mc, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT);
        boolean ctrl = down(mc, GLFW.GLFW_KEY_LEFT_CONTROL);
        boolean k = down(mc, GLFW.GLFW_KEY_K);

        if (mc.screen == null) {
            if (k && !kWas) mc.setScreen(new com.kartik.frames.screen.FrameScreen());

            if (alt && !altWas) {
                if (Recorder.active) {
                    int n = Recorder.stop();
                    msg(mc, "Recording saved (" + n + " ticks)");
                } else {
                    Frame f = Storage.current();
                    Replay r = Storage.currentReplay();
                    if (f == null || r == null) msg(mc, "Press K, create a Frame, add a replay and select it first");
                    else { Recorder.start(f, r); msg(mc, "Recording... press Alt to stop"); }
                }
            }

            if (ctrl && !ctrlWas && !Recorder.active) {
                if (Playback.running) { Playback.stop(); msg(mc, "Playback stopped"); }
                else {
                    Frame f = Storage.current();
                    if (f == null) msg(mc, "No Frame selected (press K)");
                    else { Playback.start(f, null, true); msg(mc, "Playing Frame: " + f.name); }
                }
            }
        }
        altWas = alt; ctrlWas = ctrl; kWas = k;

        Recorder.tick();
        Playback.tick();
    }
}
