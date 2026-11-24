package io.github.bizcub.spyglassrewind.config;

import io.github.bizcub.simpleConfigLib.autoconfig.gui.ConfigScreens;
import io.github.bizcub.spyglassrewind.SpyglassRewind;
import net.minecraft.client.gui.screens.Screen;

public final class ConfigHelper {
    public static final String SIMPLE_CONFIG_MOD_ID = "simple_config_lib";

    private ConfigHelper() {
    }

    public static boolean isConfigLoaded() {
        return Config.isLoaded();
    }

    public static Screen getScreen(Screen parent) {
        return isConfigLoaded() ? ConfigScreens.open(SpyglassRewind.MOD_ID, parent) : parent;
    }
}
