package io.hamlook.aetheria.features.hoppity.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.repo.ATHRRepo;
import io.hamlook.aetheria.repo.RepoHandler;
import io.hamlook.aetheria.utils.data.SkyblockCalendar;
import io.hamlook.aetheria.utils.data.SkyblockData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public final class HoppityData {

    private static final Map<String, SkyblockData.Location> ISLANDS = new HashMap<>();

    static {
        ISLANDS.put("HUB", SkyblockData.Location.HUB);
        ISLANDS.put("NETHER", SkyblockData.Location.CRIMSON_ISLE);
        ISLANDS.put("SPIDERS_DEN", SkyblockData.Location.SPIDERS_DEN);
        ISLANDS.put("DUNGEON_HUB", SkyblockData.Location.DUNGEON_HUB);
        ISLANDS.put("DWARVEN_MINES", SkyblockData.Location.DWARVEN);
        ISLANDS.put("MINES", SkyblockData.Location.GOLD_MINE);
        ISLANDS.put("THE_END", SkyblockData.Location.THE_END);
        ISLANDS.put("THE_PARK", SkyblockData.Location.PARK);
        ISLANDS.put("FARMING_ISLANDS", SkyblockData.Location.BARN);
        ISLANDS.put("CRYSTAL_HOLLOWS", SkyblockData.Location.CRYSTAL_HOLLOWS);
    }

    private static final Map<String, Meal> DEFAULT_MEALS = new HashMap<>();

    static {
        DEFAULT_MEALS.put("BREAKFAST", new Meal(7, "Chocolate Breakfast Egg", "§6",
                "a49333d85b8a315d0336eb2df37d8a714ca24c51b8c6074f1b5b927deb516c24"));
        DEFAULT_MEALS.put("LUNCH", new Meal(21, "Chocolate Lunch Egg", "§9",
                "7ae6d2d31d8167bcaf95293b68a4acd872d66e751db5a34f2cbc6766a0356d0a"));
        DEFAULT_MEALS.put("DINNER", new Meal(14, "Chocolate Dinner Egg", "§a",
                "b2cd5df9d7f1fa8341fcce2f3c118e2f517e4d2d99df2c51d61d93ed7f83e13"));
    }

    private static final AtomicBoolean LISTENER_REGISTERED = new AtomicBoolean();
    private static volatile Data data = Data.EMPTY;

    private HoppityData() {
    }

    public static void init() {
        if (LISTENER_REGISTERED.compareAndSet(false, true)) {
            RepoHandler.addListener(ATHRRepo.KEY_HOPPITY, HoppityData::reload);
        }
        reload();
    }

    public static int count() {
        int total = 0;
        for (List<EggLocation> locations : data.byIsland.values()) {
            total += locations.size();
        }
        return total;
    }

    public static List<EggLocation> forIsland(SkyblockData.Location island) {
        return data.byIsland.getOrDefault(island, Collections.emptyList());
    }

    public static Meal meal(String name) {
        return data.meals.getOrDefault(name, DEFAULT_MEALS.get(name));
    }

    public static int eventStartMonth() {
        return data.eventStartMonth;
    }

    public static int eventStartDay() {
        return data.eventStartDay;
    }

    public static long eventDurationMs() {
        return data.eventDurationMs;
    }

    public static void reload() {
        String json = RepoHandler.getJson(ATHRRepo.KEY_HOPPITY);
        if (json == null || json.isEmpty()) return;

        try {
            Parsed parsed = parse(json);
            SkyblockCalendar.configure(parsed.epochMs, parsed.yearSeconds, parsed.monthSeconds,
                    parsed.daySeconds, parsed.hourSeconds);
            data = parsed.data;
            Aetheria.logger.info("Loaded " + count() + " Hoppity egg locations across "
                    + parsed.data.byIsland.size() + " islands and " + parsed.data.meals.size() + " meals.");
        } catch (Exception e) {
            Aetheria.logger.warning("hoppity.json failed to parse: " + e.getMessage());
            RepoHandler.invalidateBody(ATHRRepo.KEY_HOPPITY);
            RepoHandler.refresh(ATHRRepo.KEY_HOPPITY);
        }
    }

    private static Parsed parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject calendar = root.getAsJsonObject("calendar");
        JsonObject meals = root.getAsJsonObject("meals");
        JsonObject islands = root.getAsJsonObject("islands");
        if (calendar == null || meals == null || islands == null) {
            throw new IllegalStateException("missing calendar, meals or islands");
        }

        long epochMs = calendar.get("epochMs").getAsLong();
        long yearSeconds = calendar.get("yearSeconds").getAsLong();
        long monthSeconds = calendar.get("monthSeconds").getAsLong();
        long daySeconds = calendar.get("daySeconds").getAsLong();
        long hourSeconds = calendar.get("hourSeconds").getAsLong();
        int eventStartMonth = calendar.get("eventStartMonth").getAsInt();
        int eventStartDay = calendar.get("eventStartDay").getAsInt();
        long eventDurationMs = calendar.get("eventDurationMs").getAsLong();

        if (epochMs <= 0 || yearSeconds <= 0 || monthSeconds <= 0 || daySeconds <= 0 || hourSeconds <= 0) {
            throw new IllegalArgumentException("calendar values must be positive");
        }
        if (eventStartMonth < 0 || eventStartMonth > 11 || eventStartDay < 1 || eventStartDay > 31 || eventDurationMs <= 0) {
            throw new IllegalArgumentException("invalid event schedule");
        }

        Map<String, Meal> parsedMeals = new HashMap<>(DEFAULT_MEALS);
        for (Map.Entry<String, JsonElement> entry : meals.entrySet()) {
            JsonObject object = entry.getValue().getAsJsonObject();
            int hour = object.get("hour").getAsInt();
            String displayName = object.get("displayName").getAsString();
            String color = object.get("color").getAsString();
            String texture = object.get("texture").getAsString();
            if (hour < 0 || hour > 23 || displayName.isEmpty() || color.isEmpty() || texture.isEmpty()) {
                throw new IllegalArgumentException("invalid meal " + entry.getKey());
            }
            parsedMeals.put(entry.getKey(), new Meal(hour, displayName, color, texture));
        }

        Map<SkyblockData.Location, List<EggLocation>> byIsland = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : islands.entrySet()) {
            SkyblockData.Location island = ISLANDS.get(entry.getKey());
            if (island == null) {
                Aetheria.logger.warning("Unknown Hoppity island key: " + entry.getKey());
                continue;
            }

            List<EggLocation> locations = new ArrayList<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                JsonObject object = element.getAsJsonObject();
                EggLocation location = new EggLocation(
                        object.get("x").getAsInt(),
                        object.get("y").getAsInt(),
                        object.get("z").getAsInt(),
                        object.get("label").getAsString());
                locations.add(location);
            }
            byIsland.put(island, Collections.unmodifiableList(locations));
        }

        Data parsedData = new Data(byIsland, parsedMeals, eventStartMonth, eventStartDay, eventDurationMs);
        return new Parsed(parsedData, epochMs, yearSeconds, monthSeconds, daySeconds, hourSeconds);
    }

    public static final class Meal {
        public final int hour;
        public final String displayName;
        public final String color;
        public final String texture;

        Meal(int hour, String displayName, String color, String texture) {
            this.hour = hour;
            this.displayName = displayName;
            this.color = color;
            this.texture = texture;
        }
    }

    public static final class EggLocation {
        public final int x;
        public final int y;
        public final int z;
        public final String label;

        private EggLocation(int x, int y, int z, String label) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.label = label;
        }

        @Override
        public String toString() {
            return label + " (" + x + ", " + y + ", " + z + ")";
        }
    }

    private static final class Parsed {
        final Data data;
        final long epochMs;
        final long yearSeconds;
        final long monthSeconds;
        final long daySeconds;
        final long hourSeconds;

        Parsed(Data data, long epochMs, long yearSeconds, long monthSeconds, long daySeconds, long hourSeconds) {
            this.data = data;
            this.epochMs = epochMs;
            this.yearSeconds = yearSeconds;
            this.monthSeconds = monthSeconds;
            this.daySeconds = daySeconds;
            this.hourSeconds = hourSeconds;
        }
    }

    private static final class Data {
        static final Data EMPTY = new Data(Collections.emptyMap(), DEFAULT_MEALS, 0, 1, 111_600_000L);

        final Map<SkyblockData.Location, List<EggLocation>> byIsland;
        final Map<String, Meal> meals;
        final int eventStartMonth;
        final int eventStartDay;
        final long eventDurationMs;

        Data(Map<SkyblockData.Location, List<EggLocation>> byIsland, Map<String, Meal> meals,
             int eventStartMonth, int eventStartDay, long eventDurationMs) {
            this.byIsland = Collections.unmodifiableMap(byIsland);
            this.meals = Collections.unmodifiableMap(meals);
            this.eventStartMonth = eventStartMonth;
            this.eventStartDay = eventStartDay;
            this.eventDurationMs = eventDurationMs;
        }
    }
}
