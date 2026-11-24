package io.github.bizcub.spyglassrewind.client;

final class ScopeHistory {
    private final long[] capturedAt;
    private final long interval;
    private final long duration;
    private int next;
    private int size;
    private int replayIndex = -1;
    private long nextCapture;

    ScopeHistory(int recordingSeconds, int framesPerSecond) {
        capturedAt = new long[recordingSeconds * framesPerSecond + 2];
        interval = 1_000_000_000L / framesPerSecond;
        duration = 1_000_000_000L * recordingSeconds;
    }

    int capacity() {
        return capturedAt.length;
    }

    boolean isReplaying() {
        return replayIndex >= 0;
    }

    boolean shouldCapture(long now) {
        return size == 0 || now - nextCapture >= 0;
    }

    int capture(long now) {
        discardStaleHistory(now);
        nextCapture = size == 0 ? now + interval : Math.max(nextCapture + interval, now + interval / 2);
        int slot = next;
        capturedAt[slot] = now;
        next = (next + 1) % capacity();
        size = Math.min(size + 1, capacity());
        while (size > 1 && now - capturedAt[slotAt(1)] >= duration) {
            size--;
        }
        return slot;
    }

    void scroll(int steps, long now) {
        if (!isReplaying()) {
            discardStaleHistory(now);
            if (steps < 0 && size > 0) {
                replayIndex = Math.max(0, size - 1 + steps);
            }
            return;
        }

        long requested = (long) replayIndex + steps;
        replayIndex = requested >= size ? -1 : (int) Math.max(0, requested);
    }

    int replaySlot() {
        return slotAt(replayIndex);
    }

    long replayAge() {
        return Math.min(duration, capturedAt[slotAt(size - 1)] - capturedAt[replaySlot()]);
    }

    void clear() {
        next = 0;
        size = 0;
        replayIndex = -1;
    }

    private void discardStaleHistory(long now) {
        if (size > 0 && now - capturedAt[slotAt(size - 1)] > duration) {
            clear();
        }
    }

    private int slotAt(int index) {
        return (next + capacity() - size + index) % capacity();
    }
}
