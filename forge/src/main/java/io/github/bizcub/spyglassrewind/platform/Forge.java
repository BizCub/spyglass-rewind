package io.github.bizcub.spyglassrewind.platform;

import io.github.bizcub.spyglassrewind.SpyglassRewind;
import io.github.bizcub.spyglassrewind.config.ConfigHelper;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.IExtensionPoint.DisplayTest;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(SpyglassRewind.MOD_ID)
public final class Forge {
    public Forge(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(DisplayTest.class, DisplayTest.IGNORE_ALL_VERSION);
        if (!FMLEnvironment.dist.isClient()) {
            return;
        }
        SpyglassRewind.init(ModList.isLoaded(ConfigHelper.SIMPLE_CONFIG_MOD_ID));
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(ConfigHelper::getScreen));
    }
}
