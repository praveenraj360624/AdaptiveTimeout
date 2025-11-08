package com.example.adaptivetimeout.context;

public class TimeoutContext {

    private final long startTime = System.nanoTime();
    private final long maxMillis;
    private final long minThresholdMillis;

    public TimeoutContext(long maxMillis, long minThresholdMillis) {
        this.maxMillis = maxMillis;
        this.minThresholdMillis = minThresholdMillis;
    }

    public long remainingMillis() {
        long elapsed = (System.nanoTime() - startTime) / 1_000_000;
        return Math.max(0, maxMillis - elapsed);
    }

    public boolean expired() { return remainingMillis() <= 0; }

    public boolean cannotProceed() { return remainingMillis() < minThresholdMillis; }

    private static final ThreadLocal<TimeoutContext> CURRENT = new ThreadLocal<>();

    public static void start(long maxMillis, long minThresholdMillis) {
        CURRENT.set(new TimeoutContext(maxMillis, minThresholdMillis));
    }

    public static TimeoutContext current() { return CURRENT.get(); }

    public static void clear() { CURRENT.remove(); }
}