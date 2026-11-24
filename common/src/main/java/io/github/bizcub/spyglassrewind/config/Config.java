package io.github.bizcub.spyglassrewind.config;

import com.google.gson.annotations.SerializedName;

public interface Config {
    int MAX_RECORDING_SECONDS = 10;

    static Config get() {
        return Holder.instance;
    }

    static void set(Config config) {
        if (config != null) {
            Holder.instance = config;
        }
    }

    static boolean isLoaded() {
        return Holder.instance != Holder.DEFAULT;
    }

    default Quality quality() {
        return Quality.NORMAL;
    }

    default int recordingSeconds() {
        return 4;
    }

    default int effectiveRecordingSeconds() {
        int seconds = recordingSeconds();
        return seconds == 0 ? quality().defaultSeconds : Math.clamp(seconds, 1, MAX_RECORDING_SECONDS);
    }

    default RewindControl rewindControl() {
        return RewindControl.WHEEL;
    }

    default boolean showReplayTime() {
        return true;
    }

    final class Holder {
        private static final Config DEFAULT = new Config() {};
        private static volatile Config instance = DEFAULT;

        private Holder() {
        }
    }

    enum Quality {
        @SerializedName("normal")
        NORMAL(384, 20, 4),
        @SerializedName("low")
        LOW(256, 10, 2);

        private final int frameSize;
        private final int framesPerSecond;
        private final int defaultSeconds;

        Quality(int frameSize, int framesPerSecond, int defaultSeconds) {
            this.frameSize = frameSize;
            this.framesPerSecond = framesPerSecond;
            this.defaultSeconds = defaultSeconds;
        }

        public int frameSize() {
            return frameSize;
        }

        public int framesPerSecond() {
            return framesPerSecond;
        }
    }

    enum RewindControl {
        @SerializedName("wheel")
        WHEEL,
        @SerializedName("shift_wheel")
        SHIFT_WHEEL
    }
}
