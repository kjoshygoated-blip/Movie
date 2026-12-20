package com.kartik.frames;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.List;

public final class Recorder {
    public static boolean active;
    private static List<Sample> buffer;
    private static Replay target;

    public static void start(Frame frame, Replay replay) {
        Minecraft mc = Minecraft.getInstance();
        target = replay;
        buffer = new ArrayList<>();
        active = true;
        Playback.start(frame, replay, false); // play the other takes while recording
        if (replay.player && mc.player != null) SkinSpoof.bind(mc.player.getUUID(), replay.target);
    }

    public static void tick() {
        if (!active) return;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        Sample s = new Sample();
        s.x = p.getX(); s.y = p.getY(); s.z = p.getZ();
        s.yaw = p.getYRot(); s.pitch = p.getXRot();
        s.head = p.getYHeadRot(); s.body = p.yBodyRot;
        byte f = 0;
        if (p.isShiftKeyDown()) f |= 1;
        if (p.isSprinting()) f |= 2;
        if (p.swinging) f |= 4;
        s.flags = f;
        buffer.add(s);
    }

    public static int stop() {
        Minecraft mc = Minecraft.getInstance();
        active = false;
        Playback.stop();
        if (mc.player != null) SkinSpoof.unbind(mc.player.getUUID());
        int n = buffer == null ? 0 : buffer.size();
        if (target != null && buffer != null) target.samples = buffer;
        Storage.save();
        buffer = null;
        target = null;
        return n;
    }
}
