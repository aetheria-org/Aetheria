package io.hamlook.aetheria.features.mining.forge;

import io.hamlook.aetheria.core.GsonBuilder;
import io.hamlook.aetheria.core.ProfileManagedStorage;
import io.hamlook.aetheria.core.StorageManager;
import lombok.Getter;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ForgeStorage extends ProfileManagedStorage implements StorageManager.AutoSaveable {

    private static ForgeStorage instance;

    @Getter
    private ForgeData data = new ForgeData();

    private ForgeStorage() {
        super("forge_tracker.json");
    }

    public static ForgeStorage getInstance() {
        if (instance == null) instance = new ForgeStorage();
        return instance;
    }

    @Override
    public void load() {
        File f = resolveFile();
        if (f == null) return;
        ForgeData loaded = StorageManager.loadSafe(f, ForgeData.class, GsonBuilder.GSON);
        if (loaded != null && loaded.slots != null) data = loaded;
    }

    @Override
    public void save() {
        File f = resolveFile();
        if (f == null) return;
        StorageManager.saveAtomic(f, data, GsonBuilder.GSON);
    }

    @Override
    public void autoSave() {
        save();
    }

    public void clear() {
        data.slots.clear();
    }

    public ForgeSlot get(int slot) {
        return data.slots.get(key(slot));
    }

    public void put(int slot, ForgeSlot value) {
        data.slots.put(key(slot), value);
    }

    public void remove(int slot) {
        data.slots.remove(key(slot));
    }

    public Map<String, ForgeSlot> slots() {
        return data.slots;
    }

    private static String key(int slot) {
        return Integer.toString(slot);
    }

    public static class ForgeData {
        public Map<String, ForgeSlot> slots = new ConcurrentHashMap<>();
    }
}
