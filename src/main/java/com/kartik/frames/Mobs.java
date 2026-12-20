package com.kartik.frames;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public final class Mobs {
    public static EntityType<?> find(String text) {
        String want = text.contains(":") ? text : "minecraft:" + text;
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            if (BuiltInRegistries.ENTITY_TYPE.getKey(t).toString().equals(want)) return t;
        }
        return null;
    }

    public static String id(EntityType<?> t) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(t).toString();
    }
}
