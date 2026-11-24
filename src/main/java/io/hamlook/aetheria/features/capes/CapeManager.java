package io.hamlook.aetheria.features.capes;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.network.NetworkGuard;
import io.hamlook.aetheria.repo.CapeAPI;
import io.hamlook.aetheria.utils.HttpClient;
import io.hamlook.aetheria.utils.ThreadUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import net.minecraft.entity.player.EntityPlayer;

import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public class CapeManager {

    public static final Map<String, Cape> capes = new ConcurrentHashMap<>();
    public static final Map<String, String> activeCapes = new ConcurrentHashMap<>();
    private static final AtomicBoolean isFetching = new AtomicBoolean(false);
    private static final Gson gson = new Gson();
    private static final HttpClient HTTP = new HttpClient();
    public static String CLIENT_SIDE_CAPE_ID = "";
    public static int capeCalls = 0;
    private static long lastFetched = 0L;
    private static long POLL_INTERVAL_MS = 900000;

    public static void equipCape(String playerName, Cape cape) {
        activeCapes.put(playerName, cape.id);
        lastFetched = System.currentTimeMillis();

        CLIENT_SIDE_CAPE_ID = cape.id;
        ThreadUtils.run(() -> {
            if (!pushCapeToAPI(playerName, cape.id)) {
                Aetheria.logger.info("[CapeManager] Failed to push cape for " + playerName);
            }
        });
    }

    public static void removeCape(String playerName) {
        activeCapes.put(playerName, "none");
        lastFetched = System.currentTimeMillis();
        EntityPlayer self = MinecraftCompat.getLocalPlayer();
        if (self != null && playerName != null
                && playerName.equalsIgnoreCase(self.getGameProfile().getName())) {
            CLIENT_SIDE_CAPE_ID = "";
        }
        ThreadUtils.run(() -> deleteCapeFromAPI(playerName));
    }

    public static void fetchCapeAsync(String playerName) {
        if (!ATHRConfig.feature.cosmetics.capes.capesEnabled) return;
        String existing = activeCapes.get(playerName);
        long now = System.currentTimeMillis();
        if (now - lastFetched < POLL_INTERVAL_MS) {
            return;
        }
        if (existing == null) activeCapes.put(playerName, "pending");
        if (isFetching.compareAndSet(false, true)) {
            ThreadUtils.run(() -> {
                try {
                    fetchIDFromAPI();
                } finally {
                    isFetching.set(false);
                }
            });
        }
    }


    public static void fetchIDFromAPI() {
        if (!NetworkGuard.apiAllowed()) return;
        try {
            String json = HTTP.fetch(CapeAPI.getAPIUrl("/cape"), null).body();
            Type type = new TypeToken<Map<String, String>>() {
            }.getType();
            Map<String, String> map = gson.fromJson(json, type);
            if (map == null) return;
            activeCapes.clear();
            map.forEach((key, value) -> {
                if (key != null && value != null) {
                    activeCapes.put(key, value);
                } else {
                    Aetheria.logger.warning("[CapeManager] Skipped a bad entry from API json. Key: " + key + ", Value: " + value);
                }
            });
            capeCalls++;
            lastFetched = System.currentTimeMillis();
        } catch (Exception e) {
            Aetheria.logger.log(Level.SEVERE, "[CapeManager] Failed to fetch capes", e);
        }
    }

    private static boolean pushCapeToAPI(String playerName, String capeId) {
        if (!NetworkGuard.apiAllowed()) return false;
        try {
            URL url = new URL(CapeAPI.getAPIUrl() + "/cape");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JsonObject body = new JsonObject();
            body.addProperty("player_name", playerName.toLowerCase());
            body.addProperty("cape_id", capeId);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(gson.toJson(body).getBytes(StandardCharsets.UTF_8));
            }
            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            Aetheria.logger.log(Level.SEVERE, "[CapeManager] Failed to push cape", e);
            return false;
        }
    }

    private static void deleteCapeFromAPI(String playerName) {
        if (!NetworkGuard.apiAllowed()) return;
        try {
            URL url = new URL(CapeAPI.getAPIUrl() + "/cape/" + URLEncoder.encode(playerName, "UTF-8"));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("x-mod-secret", CapeAPI.getModSecret());
            conn.getResponseCode();
        } catch (Exception e) {
            Aetheria.logger.log(Level.SEVERE, "[CapeManager] Failed to delete cape", e);
        }
    }

    public static String getCapeIdForPlayer(String pl) {
        String id = activeCapes.get(pl);
        if (id == null || id.equals("pending")) return null;
        if (id.equals("none")) {
            EntityPlayer self = MinecraftCompat.getLocalPlayer();
            if (self != null && pl.equals(self.getGameProfile().getName()) && !CLIENT_SIDE_CAPE_ID.isEmpty()) {
                return CLIENT_SIDE_CAPE_ID;
            }
            return null;
        }
        return id;
    }

    public static Cape getCapeForPlayer(String pl) {
        String capeID = activeCapes.get(pl);

        if (System.currentTimeMillis() - lastFetched > POLL_INTERVAL_MS) {
            fetchCapeAsync(pl);
        }
        if (capeID == null || capeID.equals("pending")) return null;
        if (capeID.equals("none")) {
            EntityPlayer self = MinecraftCompat.getLocalPlayer();
            if (self != null && pl.equals(self.getGameProfile().getName()) && !CLIENT_SIDE_CAPE_ID.isEmpty()) {
                return getCape(CLIENT_SIDE_CAPE_ID);
            }
            return null;
        }
        Cape cape = capes.get(capeID);
        return (cape != null && cape.isLoaded()) ? cape : null;
    }

    public static void initialise(boolean force) {
        if (!ATHRConfig.feature.cosmetics.capes.capesEnabled && !force) return;
        if (!NetworkGuard.githubAllowed()) return;
        POLL_INTERVAL_MS = ATHRConfig.feature.cosmetics.capes.reloadInterval * 60000L;
        capes.clear();

        ThreadUtils.run("CapeLoader-Init", CapeLoader::loadAllCapes);
    }

    public static void register(Cape cape) {
        capes.put(cape.id, cape);
    }

    public static Cape getCape(String id) {
        return capes.get(id);
    }

    public static void reload() {
        capes.clear();
        activeCapes.clear();
        lastFetched = 0L;
        initialise(true);
    }

}
