package com.kartik.frames;

import java.util.ArrayList;
import java.util.List;

public class Replay {
    public String target;      // "minecraft:creeper" or a username
    public boolean player;     // true = username skin
    public List<Sample> samples = new ArrayList<>();

    public String label() {
        String t = player ? "Skin: " + target : target.replace("minecraft:", "");
        return t + (samples.isEmpty() ? "  (empty)" : "  (" + samples.size() + " ticks)");
    }
}
