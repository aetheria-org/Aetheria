package io.hamlook.aetheria.features.hoppity.data;

public final class ActiveEgg {

    public final HoppityEggType type;
    public final double x;
    public final double y;
    public final double z;

    public ActiveEgg(HoppityEggType type, double x, double y, double z) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
