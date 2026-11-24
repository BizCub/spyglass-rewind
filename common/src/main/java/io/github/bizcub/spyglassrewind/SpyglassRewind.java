package io.github.bizcub.spyglassrewind;

import io.github.bizcub.spyglassrewind.config.Config;
import io.github.bizcub.spyglassrewind.config.SimpleConfig;

public final class SpyglassRewind {
    public static final String MOD_ID = "spyglass_rewind";

    private SpyglassRewind() {
    }

    public static void init(boolean hasSimpleConfig) {
        if (hasSimpleConfig) {
            Config.set(SimpleConfig.getInstance().get());
        }
    }
}
