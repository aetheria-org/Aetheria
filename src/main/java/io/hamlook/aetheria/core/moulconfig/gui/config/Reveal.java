package io.hamlook.aetheria.core.moulconfig.gui.config;

import io.hamlook.aetheria.utils.LerpUtils;

final class Reveal {
    private static final long DURATION_MS = 160L;

    private final float from;
    private final float target;
    private final long startMs;

    Reveal(boolean open, long now) {
        from = target = open ? 1f : 0f;
        startMs = now - DURATION_MS;
    }

    private Reveal(float from, float target, long startMs) {
        this.from = from;
        this.target = target;
        this.startMs = startMs;
    }

    Reveal start(boolean open, long delayMs, long now) {
        return new Reveal(progress(now), open ? 1f : 0f, now + delayMs);
    }

    float progress(long now) {
        if (now < startMs) return from;
        long elapsed = now - startMs;
        if (elapsed >= DURATION_MS) return target;
        float t = LerpUtils.clampZeroOne(elapsed / (float) DURATION_MS);
        return from + (target - from) * LerpUtils.sigmoidZeroOne(t);
    }

}
