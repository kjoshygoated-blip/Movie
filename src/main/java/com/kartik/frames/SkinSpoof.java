package com.kartik.frames;

import com.google.gson.JsonParser;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.PlayerSkin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Client-side only: makes an entity render with another player's skin (visual only). */
public final class SkinSpoof {
    private static final Map<String, PlayerSkin> CACHE = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, String> BOUND = new ConcurrentHashMap<>();

    public static void bind(UUID entity, String username) {
        BOUND.put(entity, username);
        load(username);
    }

    public static void unbind(UUID entity) { BOUND.remove(entity); }

    public static PlayerSkin get(UUID entity) {
        String n = BOUND.get(entity);
        return n == null ? null : CACHE.get(n.toLowerCase());
    }

    public static void load(String name) {
        String key = name.toLowerCase();
        if (CACHE.containsKey(key) || !LOADING.add(key)) return;
        Thread t = new Thread(() -> {
            try {
                HttpClient c = HttpClient.newHttpClient();
                HttpResponse<String> r = c.send(HttpRequest.newBuilder(
                        URI.create("https://api.mojang.com/users/profiles/minecraft/" + name)).build(),
                        HttpResponse.BodyHandlers.ofString());
                if (r.statusCode() != 200) return;
                String id = JsonParser.parseString(r.body()).getAsJsonObject().get("id").getAsString();
                UUID uuid = UUID.fromString(id.replaceFirst(
                        "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)", "$1-$2-$3-$4-$5"));
                Minecraft mc = Minecraft.getInstance();
                ProfileResult res = mc.getMinecraftSessionService().fetchProfile(uuid, true);
                if (res == null) return;
                mc.execute(() -> mc.getSkinManager().getOrLoad(res.profile())
                        .thenAccept(o -> o.ifPresent(s -> CACHE.put(key, s))));
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                LOADING.remove(key);
            }
        }, "kartikframes-skin");
        t.setDaemon(true);
        t.start();
    }
}
