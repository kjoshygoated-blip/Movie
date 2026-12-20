package com.kartik.frames;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class Playback {
    private static class Actor { Entity e; Replay r; boolean done; }

    private static final List<Actor> actors = new ArrayList<>();
    private static int idx;
    private static boolean viewMode;
    public static boolean running;

    public static void start(Frame frame, Replay exclude, boolean view) {
        stop();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int n = 0;
        for (Replay r : frame.replays) {
            if (r == exclude || r.samples.isEmpty()) continue;
            Entity e = create(mc.level, r, n++);
            if (e == null) continue;
            Actor a = new Actor();
            a.e = e; a.r = r;
            actors.add(a);
        }
        idx = 0;
        viewMode = view;
        running = true;
    }

    private static Entity create(ClientLevel level, Replay r, int n) {
        Entity e;
        if (r.player) {
            e = new RemotePlayer(level, new GameProfile(UUID.randomUUID(), r.target));
            SkinSpoof.bind(e.getUUID(), r.target);
        } else {
            Optional<EntityType<?>> t = EntityType.byString(r.target);
            if (t.isEmpty()) return null;
            e = t.get().create(level, EntitySpawnReason.COMMAND);
            if (e == null) return null;
        }
        e.setId(-7000 - n);
        e.noPhysics = true;
        e.setNoGravity(true);
        if (e instanceof Mob m) m.setNoAi(true);
        Sample s = r.samples.get(0);
        e.snapTo(s.x, s.y, s.z, s.yaw, s.pitch);
        level.addEntity(e);
        return e;
    }

    public static void tick() {
        if (!running) return;
        boolean any = false;
        for (Actor a : actors) {
            if (a.done) continue;
            if (idx >= a.r.samples.size()) {
                kill(a);
                continue;
            }
            apply(a.e, a.r.samples.get(idx));
            any = true;
        }
        idx++;
        if (!any) {
            boolean wasView = viewMode;
            stop();
            if (wasView) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("Playback finished"), true);
            }
        }
    }

    private static void apply(Entity e, Sample s) {
        e.setPos(s.x, s.y, s.z);
        e.setYRot(s.yaw);
        e.setXRot(s.pitch);
        e.setShiftKeyDown((s.flags & 1) != 0);
        if (e instanceof LivingEntity le) {
            le.setYHeadRot(s.head);
            le.setYBodyRot(s.body);
            le.setSprinting((s.flags & 2) != 0);
            if ((s.flags & 4) != 0 && !le.swinging) le.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static void kill(Actor a) {
        a.done = true;
        SkinSpoof.unbind(a.e.getUUID());
        a.e.discard();
    }

    public static void stop() {
        for (Actor a : actors) if (!a.done) kill(a);
        actors.clear();
        running = false;
    }
}
