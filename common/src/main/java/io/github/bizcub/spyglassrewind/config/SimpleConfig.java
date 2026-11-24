package io.github.bizcub.spyglassrewind.config;

import io.github.bizcub.simpleConfigLib.autoconfig.ConfigHolder;
import io.github.bizcub.simpleConfigLib.autoconfig.ConfigSide;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.AutoConfig;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.EnumConfig;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.Slider;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.Tooltip;
import io.github.bizcub.spyglassrewind.SpyglassRewind;

@AutoConfig(name = SpyglassRewind.MOD_ID, fileName = SpyglassRewind.MOD_ID, side = ConfigSide.CLIENT, translate = true)
public final class SimpleConfig implements Config {
    public static ConfigHolder<SimpleConfig> getInstance() {
        return ConfigHolder.register(SimpleConfig.class);
    }

    @EnumConfig(translate = true)
    public Quality quality = Config.super.quality();

    @Slider(min = 0, max = MAX_RECORDING_SECONDS)
    @Tooltip
    public int recordingSeconds = Config.super.recordingSeconds();

    @EnumConfig(translate = true)
    public RewindControl rewindControl = Config.super.rewindControl();

    public boolean showReplayTime = Config.super.showReplayTime();

    @Override
    public Quality quality() {
        return quality;
    }

    @Override
    public int recordingSeconds() {
        return recordingSeconds;
    }

    @Override
    public RewindControl rewindControl() {
        return rewindControl;
    }

    @Override
    public boolean showReplayTime() {
        return showReplayTime;
    }
}
