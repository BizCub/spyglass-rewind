package io.github.bizcub.spyglassrewind.platform;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.bizcub.spyglassrewind.SpyglassRewind;
import io.github.bizcub.spyglassrewind.config.ConfigHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class Fabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SpyglassRewind.init(FabricLoader.getInstance().isModLoaded(ConfigHelper.SIMPLE_CONFIG_MOD_ID));
    }

    public static final class ModMenu implements ModMenuApi {
        @Override
        public ConfigScreenFactory<?> getModConfigScreenFactory() {
            return ConfigHelper::getScreen;
        }
    }
}
