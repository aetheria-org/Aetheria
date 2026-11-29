package io.hamlook.aetheria.features.mining.forge;

import com.google.gson.annotations.Expose;

public class ForgeSlot {

    @Expose
    public int slot;

    @Expose
    public String name;

    @Expose
    public long endTimeMs;

    public ForgeSlot() {
    }

    public ForgeSlot(int slot, String name, long endTimeMs) {
        this.slot = slot;
        this.name = name;
        this.endTimeMs = endTimeMs;
    }

    public boolean isReady(long now) {
        return endTimeMs <= now;
    }
}
