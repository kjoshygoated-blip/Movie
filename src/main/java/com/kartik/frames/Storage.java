package com.kartik.frames;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private static final Gson GSON = new GsonBuilder().create();
    public static List<Frame> frames = new ArrayList<>();
    public static int selFrame = -1, selReplay = -1;

    static class Data { List<Frame> frames = new ArrayList<>(); }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("kartikframes").resolve("frames.json");
    }

    public static Frame current() {
        return selFrame >= 0 && selFrame < frames.size() ? frames.get(selFrame) : null;
    }

    public static Replay currentReplay() {
        Frame f = current();
        return f != null && selReplay >= 0 && selReplay < f.replays.size() ? f.replays.get(selReplay) : null;
    }

    public static void load() {
        try {
            Path p = file();
            if (Files.exists(p)) {
                Data d = GSON.fromJson(Files.readString(p), Data.class);
                if (d != null && d.frames != null) frames = d.frames;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try {
            Path p = file();
            Files.createDirectories(p.getParent());
            Data d = new Data();
            d.frames = frames;
            Files.writeString(p, GSON.toJson(d));
        } catch (Exception e) { e.printStackTrace(); }
    }
}
